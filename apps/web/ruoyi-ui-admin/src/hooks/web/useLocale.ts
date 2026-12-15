import { i18n } from '@/plugins/vueI18n'
import { useLocaleStoreWithOut } from '@/store/modules/locale'

/**
 * 更新 I18nLanguage 配置。
 *
 * @param locale - 当前语言标识
 * @since 1.0.0
 */
const setI18nLanguage = (locale: LocaleType) => {
  const localeStore = useLocaleStoreWithOut()

  // i18n 固定为组合式实例（legacy: false），直接设置 locale
  i18n.global.locale.value = locale
  localeStore.setCurrentLocale({
    lang: locale
  })
  document.documentElement.lang = locale
}

/**
 * 提供当前语言标识。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useLocale = () => {
  // Switching the language will change the locale of useI18n
  // And submit to configuration modification
  // 语言包已在 setupI18n 中静态注册，切换时同步生效，无需网络加载
  const changeLocale = (locale: LocaleType) => {
    if (locale === useLocaleStoreWithOut().getCurrentLocale.lang) return
    setI18nLanguage(locale)
  }

  return {
    changeLocale
  }
}
