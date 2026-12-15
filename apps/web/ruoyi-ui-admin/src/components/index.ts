import type { App } from 'vue'
import { Icon } from './Icon'
import { Permission } from './Permission'

export { Icon, registerIcons } from './Icon'
export type { IconRegistry } from './Icon'

/**
 * 更新 upGlobCom 配置。
 *
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupGlobCom = (app: App<Element>): void => {
  app.component('Icon', Icon)
  app.component('Permission', Permission)
}
