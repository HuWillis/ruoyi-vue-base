import { defineStore } from 'pinia'
import { store } from '../index'
import type { StringDictDataType } from '@/utils/dict'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { getAccessToken, getTenantId, getVisitTenantId } from '@/utils/auth'
import { getSimpleDictDataList } from '@/api/system/dict/dict.data'

const { wsCache } = useCache('sessionStorage')
// 初次加载、强制刷新和切换租户共用序号，只接受最近一次请求。
let dictLoadSeq = 0

/**
 * 以实际访问的租户区分字典，平台代访和本租户使用各自的标签。
 *
 * @returns 当前请求对应的租户标识
 * @since 1.0.0
 */
const dictScope = () => String(getVisitTenantId() || getTenantId() || 'single')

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
  getters: {
    /**
     * 获取是否已初始化字典缓存。
     *
     * @returns 满足条件时返回 true，否则返回 false
     * @since 1.0.0
     */
    getIsSetDict(): boolean {
      return this.isSetDict && this.scope === dictScope()
    }
  },
  actions: {
    /**
     * 设置字典映射表。
     *
     * @since 1.0.0
     */
    async setDictMap() {
      // 登出会先清空字典。旧页面卸载前的响应式读取不能再发起受保护的请求。
      if (!getAccessToken()) return
      const scope = dictScope()
      if (this.scope && this.scope !== scope) this.clearDict()
      const cached = wsCache.get(CACHE_KEY.DICT_CACHE)
      if (cached?.scope === scope && Array.isArray(cached.rows)) {
        this.scope = scope
        this.dictMap = buildDictMap(cached.rows)
        this.isSetDict = true
      } else {
        await this.loadDictMap(false)
      }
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
      if (!this.getIsSetDict) this.setDictMap()
      return this.dictMap.get(type)?.byValue.get(String(value))
    },
    /**
     * 切换租户或退出时使旧请求失效，清除会话及内存中的字典。
     *
     * @since 1.0.0
     */
    clearDict() {
      ++dictLoadSeq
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
      wsCache.delete(CACHE_KEY.DICT_CACHE)
      // 强制刷新时，返回空列表同样覆盖，清除旧的字典数据
      await this.loadDictMap(true)
    },
    /**
     * 请求字典数据并写入；请求失败或已有更新的请求时不写入，保留原有数据。
     *
     * @param allowEmpty - 是否接受空值
     * @since 1.0.0
     */
    async loadDictMap(allowEmpty: boolean) {
      const scope = dictScope()
      const seq = ++dictLoadSeq
      const res = await getSimpleDictDataList(true)
      if (seq !== dictLoadSeq || scope !== dictScope()) {
        return
      }
      if (!allowEmpty && (!res || res.length === 0)) {
        return
      }
      const dictDataMap = buildDictMap(res || [])
      this.scope = scope
      this.dictMap = dictDataMap
      this.isSetDict = true
      wsCache.set(CACHE_KEY.DICT_CACHE, { scope, rows: res || [] }, { exp: 60 }) // 60 秒 过期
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
