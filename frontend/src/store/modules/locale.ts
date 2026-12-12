import { defineStore } from 'pinia'
import { store } from '../index'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import type { LocaleDropdownType } from '@/layout/components/LocaleDropdown'
import { DEFAULT_LOCALE, isLocale, localeOptions, localeRegistry } from '@/config/locale'

const { wsCache } = useCache()

// 默认语言，也是 i18n 缺失文案时的回退语言；这里再导出以兼容既有导入
export { DEFAULT_LOCALE }

/**
 * Element Plus 语言对象取自语言注册表；不支持的语言返回 undefined。
 *
 * @param lang - 语言标识
 * @returns Element Plus 语言对象取自语言注册表；不支持的语言返回 undefined
 * @since 1.0.0
 */
const getElementLocale = (lang: unknown) =>
  isLocale(lang) ? localeRegistry[lang].elementLocale : undefined

/**
 * 缓存的语言不在支持列表内（如旧版本或同域其它应用写入的值）时回退到默认语言。
 *
 * @returns 缓存的语言不在支持列表内（如旧版本或同域其它应用写入的值）时回退到默认语言
 * @since 1.0.0
 */
const getCachedLocale = (): LocaleType => {
  const lang = wsCache.get(CACHE_KEY.LANG)
  return isLocale(lang) ? lang : DEFAULT_LOCALE
}

/**
 * LocaleState 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface LocaleState {
  /**
   * 当前使用的语言。
   *
   * @since 1.0.0
   */
  currentLocale: LocaleDropdownType
  /**
   * 语言标识与配置的映射。
   *
   * @since 1.0.0
   */
  localeMap: LocaleDropdownType[]
}

export const useLocaleStore = defineStore('locales', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: (): LocaleState => {
    const lang = getCachedLocale()
    return {
      currentLocale: {
        lang,
        elLocale: getElementLocale(lang)
      },
      // 多语言：名称与顺序取自语言注册表
      localeMap: localeOptions.map(({ value, label }) => ({ lang: value, name: label }))
    }
  },
  getters: {
    /**
     * 读取 CurrentLocale 信息。
     *
     * @returns  CurrentLocale 信息
     * @since 1.0.0
     */
    getCurrentLocale(): LocaleDropdownType {
      return this.currentLocale
    },
    /**
     * 读取 LocaleMap 信息。
     *
     * @returns  LocaleMap 信息
     * @since 1.0.0
     */
    getLocaleMap(): LocaleDropdownType[] {
      return this.localeMap
    }
  },
  actions: {
    /**
     * 更新 CurrentLocale 配置。
     *
     * @param localeMap - 语言标识与配置的映射
     * @since 1.0.0
     */
    setCurrentLocale(localeMap: LocaleDropdownType) {
      // this.locale = Object.assign(this.locale, localeMap)
      this.currentLocale.lang = localeMap?.lang
      this.currentLocale.elLocale = getElementLocale(localeMap?.lang)
      wsCache.set(CACHE_KEY.LANG, localeMap?.lang)
    }
  }
})

/**
 * 提供 LocaleStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useLocaleStoreWithOut = () => {
  return useLocaleStore(store)
}
