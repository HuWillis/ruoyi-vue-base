import { i18n } from '@/plugins/vueI18n'

/**
 * I18nGlobalTranslation 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type I18nGlobalTranslation = {
  (key: string): string
  (key: string, locale: string): string
  (key: string, locale: string, list: unknown[]): string
  (key: string, locale: string, named: Record<string, unknown>): string
  (key: string, list: unknown[]): string
  (key: string, named: Record<string, unknown>): string
}

/**
 * I18nTranslationRestParameters 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type I18nTranslationRestParameters = [string, any]

/**
 * 读取当前键名。
 *
 * @param namespace - 模块命名空间
 * @param key - 唯一键
 * @returns 当前键名
 * @since 1.0.0
 */
const getKey = (namespace: string | undefined, key: string) => {
  if (!namespace) {
    return key
  }
  if (key.startsWith(namespace)) {
    return key
  }
  return `${namespace}.${key}`
}

/**
 * 提供i18n。
 *
 * @param namespace - 模块命名空间
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useI18n = (
  namespace?: string
): {
  /**
   * 国际化翻译函数。
   *
   * @since 1.0.0
   */
  t: I18nGlobalTranslation
} => {
  const normalFn = {
    /**
     * 按当前语言解析翻译键。
     *
     * @param key - 唯一键
     * @returns 当前语言下的文案
     * @since 1.0.0
     */
    t: (key: string) => {
      return getKey(namespace, key)
    }
  }

  if (!i18n) {
    return normalFn
  }

  const { t, ...methods } = i18n.global

  const tFn: I18nGlobalTranslation = (key: string, ...arg: any[]) => {
    if (!key) return ''
    if (!key.includes('.') && !namespace) return key
    // 只放宽 t 的重载签名检查，不再整行 @ts-ignore
    return (t as any)(getKey(namespace, key), ...(arg as I18nTranslationRestParameters))
  }
  return {
    ...methods,
    t: tFn
  }
}

/**
 * 按当前语言解析翻译键。
 *
 * @param key - 唯一键
 * @returns 当前语言下的文案
 * @since 1.0.0
 */
export const t = (key: string) => key
