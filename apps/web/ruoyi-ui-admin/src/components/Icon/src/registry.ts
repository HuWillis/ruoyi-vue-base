import { addIcon, type IconifyIcon } from '@iconify/vue'

/**
 * IconRegistry 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type IconRegistry = Readonly<Record<string, IconifyIcon>>

/**
 * 注册界面使用的图标。
 *
 * @param icons - 可用的图标集合
 * @since 1.0.0
 */
export const registerIcons = (icons: IconRegistry) => {
  Object.entries(icons).forEach(([name, data]) => addIcon(name, data))
}
