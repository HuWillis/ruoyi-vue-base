import ContextMenu from './src/ContextMenu.vue'
import type { ElDropdown } from 'element-plus'
import type { RouteLocationNormalizedLoaded } from 'vue-router'

export type { ContextMenuSchema, contextMenuSchema } from './src/types'

/**
 * ContextMenuExpose 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ContextMenuExpose {
  /**
   * 下拉菜单实例引用。
   *
   * @since 1.0.0
   */
  elDropdownMenuRef: ComponentRef<typeof ElDropdown>
  /**
   * 标签页内容。
   *
   * @since 1.0.0
   */
  tagItem: RouteLocationNormalizedLoaded
}

export { ContextMenu }
