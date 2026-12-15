import type { App } from 'vue'
import { hasRole } from './permission/hasRole'
import { hasPermi } from './permission/hasPermi'

/**
 * 导出指令：v-xxx。
 *
 * @methods hasRole 用户权限，用法: v-hasRole
 * @methods hasPermi 按钮权限，用法: v-hasPermi
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupAuth = (app: App<Element>) => {
  hasRole(app)
  hasPermi(app)
}

/**
 * 导出指令：v-mountedFocus。
 *
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupMountedFocus = (app: App<Element>) => {
  app.directive('mountedFocus', {
    /**
     * 在元素挂载后绑定指令行为。
     *
     * @param el - 目标页面元素
     * @since 1.0.0
     */
    mounted(el) {
      el.focus()
    }
  })
}
