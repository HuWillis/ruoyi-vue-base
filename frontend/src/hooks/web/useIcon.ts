import { h } from 'vue'
import type { VNode } from 'vue'
import { Icon } from '@/components/Icon'
import type { IconTypes } from '@/components/Icon'

/**
 * 提供图标标识。
 *
 * @param props - 组件接收的属性
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useIcon = (props: IconTypes): VNode => {
  return h(Icon, props)
}
