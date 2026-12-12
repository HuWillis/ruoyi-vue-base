/**
 * 旧版布局设置的兼容取值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type LegacyLayoutType = 'classic' | 'topLeft' | 'top' | 'cutMenu'

/**
 * Vben布局的可选类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type VbenLayoutType =
  | 'header-mixed-nav'
  | 'header-nav'
  | 'header-sidebar-nav'
  | 'mixed-nav'
  | 'sidebar-mixed-nav'
  | 'sidebar-nav'

/**
 * 界面布局类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type LayoutType = LegacyLayoutType | VbenLayoutType

/**
 * 页面布局的渲染方式。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type LayoutRenderMode = LegacyLayoutType
