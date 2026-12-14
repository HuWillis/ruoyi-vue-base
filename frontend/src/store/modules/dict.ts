import { defineStore } from 'pinia'
import { store } from '../index'
// @ts-ignore
import { DictDataVO } from '@/api/system/dict/types'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { getTenantId, getVisitTenantId } from '@/utils/auth'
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

/**
 * 将字典数据列表按 dictType 分组。
 *
 * @param dictDataList - 字典数据列表
 * @returns 创建的典数据列表按 dictType 分组
 * @since 1.0.0
 */
const buildDictMap = (dictDataList: DictDataVO[]) => {
  const dictDataMap = new Map<string, any>()
  for (const dictData of dictDataList) {
    // 获得 dictType 层级
    const enumValueObj = dictDataMap[dictData.dictType]
    if (!enumValueObj) {
      dictDataMap[dictData.dictType] = []
    }
    // 处理 dictValue 层级
    dictDataMap[dictData.dictType].push({
      value: dictData.value,
      label: dictData.label,
      colorType: dictData.colorType,
      cssClass: dictData.cssClass
    })
  }
  return dictDataMap
}

/**
 * 字典值类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictValueType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: any
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 当前颜色类型。
   *
   * @since 1.0.0
   */
  clorType?: string
  /**
   * 附加的样式类名。
   *
   * @since 1.0.0
   */
  cssClass?: string
}
/**
 * 字典类型类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictTypeType {
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /**
   * 字典值。
   *
   * @since 1.0.0
   */
  dictValue: DictValueType[]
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
  dictMap: Map<string, any>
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
    dictMap: new Map<string, any>(),
    isSetDict: false,
    scope: ''
  }),
  getters: {
    /**
     * 获取字典映射表。
     *
     * @returns 字典映射表
     * @since 1.0.0
     */
    getDictMap(): Recordable {
      return this.dictMap
    },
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
      const scope = dictScope()
      if (this.scope && this.scope !== scope) this.clearDict()
      const cached = wsCache.get(CACHE_KEY.DICT_CACHE)
      if (cached?.scope === scope && cached.data) {
        this.scope = scope
        this.dictMap = cached.data
        this.isSetDict = true
      } else {
        await this.loadDictMap(false)
      }
    },
    /**
     * 按类型获取字典选项。
     *
     * @param type - 类型标识
     * @returns 字典By类型
     * @since 1.0.0
     */
    getDictByType(type: string) {
      if (!this.isSetDict || this.scope !== dictScope()) {
        this.setDictMap()
      }
      return this.dictMap[type]
    },
    /**
     * 切换租户或退出时使旧请求失效，清除会话及内存中的字典。
     *
     * @since 1.0.0
     */
    clearDict() {
      ++dictLoadSeq
      wsCache.delete(CACHE_KEY.DICT_CACHE)
      this.dictMap = new Map<string, any>()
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
      const res: DictDataVO[] | undefined = await getSimpleDictDataList()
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
      wsCache.set(CACHE_KEY.DICT_CACHE, { scope, data: dictDataMap }, { exp: 60 }) // 60 秒 过期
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
