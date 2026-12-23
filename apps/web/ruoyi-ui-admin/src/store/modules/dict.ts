import { defineStore } from 'pinia'
import { shallowRef } from 'vue'
import { store } from '../index'
import type { StringDictDataType } from '@/utils/dict'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { getAccessToken, getTenantId, getVisitTenantId } from '@/utils/auth'
import { getSimpleDictDataList } from '@/api/system/dict/dict.data'

const { wsCache } = useCache('sessionStorage')
// 初次加载、强制刷新和切换租户共用序号，只接受最近一次请求。
let dictLoadSeq = 0
// 只合并同一租户的在途请求，强制刷新始终覆盖旧请求。
const pendingLoad = shallowRef<{ scope: string; force: boolean; promise: Promise<void> }>()

/**
 * 以实际访问的租户区分字典，平台代访和本租户使用各自的标签。
 *
 * @returns 当前请求对应的租户标识
 * @since 1.0.0
 */
const dictScope = () => String(getVisitTenantId() || getTenantId() || 'single')

// 只跨标签页传递变更标识，每个标签页仍使用自己的登录凭证读取数据。
const revisionKey = (scope: string) => CACHE_KEY.DICT_CACHE + ':revision:' + scope

// null 表示尚无变更记录，undefined 表示无法核实版本，此时只用接口结果。
const readRevision = (scope: string) => {
  try {
    return localStorage.getItem(revisionKey(scope))
  } catch {
    console.warn('[dict] 浏览器存储不可读，跳过会话缓存')
    return undefined
  }
}

/** 选项和历史回显共用同一批记录，保留后端返回的排序。 */
interface DictGroup {
  all: StringDictDataType[]
  enabled: StringDictDataType[]
  byValue: Map<string, StringDictDataType>
}

/** 只在加载或刷新字典时构造索引。 */
const buildDictMap = (rows: StringDictDataType[]) => {
  const groups = new Map<string, DictGroup>()
  for (const row of rows) {
    let group = groups.get(row.dictType)
    if (!group) {
      group = { all: [], enabled: [], byValue: new Map() }
      groups.set(row.dictType, group)
    }
    group.all.push(row)
    if (row.status !== 1) group.enabled.push(row)
    group.byValue.set(String(row.value), row)
  }
  return groups
}

/**
 * 字典状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictState {
  /**
   * 字典映射表。
   *
   * @since 1.0.0
   */
  dictMap: Map<string, DictGroup>
  /**
   * 是否已初始化字典缓存。
   *
   * @since 1.0.0
   */
  isSetDict: boolean
  /**
   * 当前内存字典的租户标识。
   *
   * @since 1.0.0
   */
  scope: string
}

export const useDictStore = defineStore('dict', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: (): DictState => ({
    dictMap: new Map<string, DictGroup>(),
    isSetDict: false,
    scope: ''
  }),
  actions: {
    /**
     * 每次导航直接核对当前租户。浏览器存储变化不会使 Pinia 计算属性自动失效。
     *
     * @since 1.0.0
     */
    async setDictMap() {
      // 登出会先清空字典。旧页面卸载前的响应式读取不能再发起受保护的请求。
      if (!getAccessToken()) return
      const scope = dictScope()
      if (this.isSetDict && this.scope === scope) return
      if (this.scope && this.scope !== scope) this.clearDict()
      if (pendingLoad.value?.scope === scope)
        return pendingLoad.value.force ? undefined : pendingLoad.value.promise
      const cached = wsCache.get(CACHE_KEY.DICT_CACHE)
      const revision = readRevision(scope)
      if (
        cached?.scope === scope &&
        Array.isArray(cached.rows) &&
        revision !== undefined &&
        cached.revision === revision
      ) {
        this.scope = scope
        this.dictMap = buildDictMap(cached.rows)
        this.isSetDict = true
      } else {
        await this.loadDictMap(false)
      }
    },
    /**
     * 打印等一次性生成内容的调用方要等当前租户的刷新完成，避免把临时编码写入成品。
     *
     * @returns 当前租户选项已就绪时返回 true，加载失败或请求被替换时返回 false
     * @since 1.0.0
     */
    async waitForDict(): Promise<boolean> {
      const scope = dictScope()
      try {
        await (pendingLoad.value?.scope === scope ? pendingLoad.value.promise : this.setDictMap())
      } catch {
        // 强制刷新失败由保存页面提示，打印页面保留重试入口。
        return false
      }
      return scope === dictScope() && this.isDictReady()
    },
    /**
     * 只有当前租户的选项已加载且没有刷新请求时，才可根据缺失编码清理历史值。
     *
     * @returns 当前选项是否可用于判断失效编码
     * @since 1.0.0
     */
    isDictReady(): boolean {
      const scope = dictScope()
      return (
        !!getAccessToken() &&
        this.scope === scope &&
        this.isSetDict &&
        pendingLoad.value?.scope !== scope
      )
    },
    /**
     * 按类型获取字典选项。
     *
     * @param type - 类型标识
     * @param includeDisabled - 是否包含历史项
     * @returns 按服务端排序的选项
     * @since 1.0.0
     */
    getDictByType(type: string, includeDisabled = false) {
      if (!this.isSetDict || this.scope !== dictScope()) {
        this.setDictMap()
      }
      const group = this.dictMap.get(type)
      return includeDisabled ? group?.all : group?.enabled
    },
    /** 按原始编码回显，即使该选项已经停用。 */
    getDictItem(type: string, value: unknown) {
      if (!this.isSetDict || this.scope !== dictScope()) this.setDictMap()
      return this.dictMap.get(type)?.byValue.get(String(value))
    },
    /**
     * 切换租户或退出时使旧请求失效，清除会话及内存中的字典。
     *
     * @since 1.0.0
     */
    clearDict() {
      ++dictLoadSeq
      pendingLoad.value = undefined
      wsCache.delete(CACHE_KEY.DICT_CACHE)
      this.dictMap = new Map<string, DictGroup>()
      this.scope = ''
      this.isSetDict = false
    },
    /**
     * 重置字典。
     *
     * @since 1.0.0
     */
    async resetDict() {
      // 仅在本页写入成功后发送。刷新请求失败也要让其他标签页及时失效。
      try {
        localStorage.setItem(revisionKey(dictScope()), String(Date.now()) + '-' + Math.random())
      } catch {
        console.warn('[dict] 浏览器存储不可写，仅刷新当前页面')
      }
      wsCache.delete(CACHE_KEY.DICT_CACHE)
      // 强制刷新时，返回空列表同样覆盖，清除旧的字典数据
      await this.loadDictMap(true)
    },
    /**
     * 同一租户其他标签页已写入，直接重新读取并覆盖在途请求，避免互相广播。
     *
     * @param key - 浏览器存储变化的键
     * @returns 非当前租户的通知直接忽略，否则等当前刷新完成
     * @throws 刷新失败时清空旧缓存并向监听方报告
     * @since 1.0.0
     */
    async onDictStorageChange(key: string) {
      if (key !== revisionKey(dictScope()) || !getAccessToken()) return
      wsCache.delete(CACHE_KEY.DICT_CACHE)
      await this.loadDictMap(true)
    },
    /**
     * 加载历史与可选项。旧请求不能覆盖新租户、刷新结果或退出后的状态。
     *
     * @param force - 强制刷新时接受空数组，失败时向保存页面报告
     * @returns 最新请求完成后更新索引，普通预加载失败时允许后续读取重试
     * @since 1.0.0
     */
    loadDictMap(force: boolean): Promise<void> {
      if (!getAccessToken()) return Promise.resolve()
      const scope = dictScope()
      const revision = readRevision(scope)
      const seq = ++dictLoadSeq
      const promise = getSimpleDictDataList(true)
        .then((rows) => {
          if (seq !== dictLoadSeq || scope !== dictScope() || !getAccessToken()) return
          if (!force && !rows?.length) return
          this.scope = scope
          this.dictMap = buildDictMap(rows)
          this.isSetDict = true
          if (revision !== undefined) {
            wsCache.set(CACHE_KEY.DICT_CACHE, { scope, rows, revision }, { exp: 60 })
          }
        })
        .catch((error) => {
          if (seq !== dictLoadSeq || scope !== dictScope()) return
          if (force) {
            // 保存已成功，旧选项可能已经停用。下一次读取或导航发起重试。
            this.clearDict()
            throw error
          }
          console.error('[dict] 加载字典失败，下次读取时将重试')
        })
        .finally(() => {
          if (seq === dictLoadSeq) pendingLoad.value = undefined
        })
      // 强刷由发起保存的页面处理失败，渲染期间的读取继续使用原有数据。
      pendingLoad.value = { scope, force, promise }
      return promise
    }
  }
})

/**
 * 提供 DictStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useDictStoreWithOut = () => {
  return useDictStore(store)
}
