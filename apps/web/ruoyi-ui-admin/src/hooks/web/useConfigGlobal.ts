import type { ConfigGlobalTypes } from '@/components/ConfigGlobal'

/**
 * 提供配置全局。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useConfigGlobal = () => {
  const configGlobal = inject('configGlobal', {}) as ConfigGlobalTypes

  return {
    configGlobal
  }
}
