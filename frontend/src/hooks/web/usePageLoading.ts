import { useAppStoreWithOut } from '@/store/modules/app'

/**
 * 提供分页加载状态。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const usePageLoading = () => {
  // 每次操作时获取 store，避免持有已 $dispose 的旧实例
  const loadStart = () => {
    const appStore = useAppStoreWithOut()

    appStore.setPageLoading(true)
  }

  const loadDone = () => {
    const appStore = useAppStoreWithOut()

    appStore.setPageLoading(false)
  }

  return {
    loadStart,
    loadDone
  }
}
