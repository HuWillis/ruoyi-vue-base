/**
 * Language 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface Language {
  /**
   * 目标页面元素。
   *
   * @since 1.0.0
   */
  el: Recordable
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
}

/**
 * LocaleDropdownType 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface LocaleDropdownType {
  /**
   * 语言标识。
   *
   * @since 1.0.0
   */
  lang: LocaleType
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name?: string
  /**
   * 组件库的语言配置。
   *
   * @since 1.0.0
   */
  elLocale?: Language
}
