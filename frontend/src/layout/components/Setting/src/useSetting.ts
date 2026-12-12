import { ref } from 'vue'

const drawerVisible = ref(false)

/**
 * 提供 Setting 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useSetting = () => {
  const openSetting = () => {
    drawerVisible.value = true
  }

  return {
    drawerVisible,
    openSetting
  }
}
