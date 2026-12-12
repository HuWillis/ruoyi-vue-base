/**
 * command 调用时传入当前菜单项；不需要参数的处理函数同样可用。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ContextMenuSchema {
  /**
   * 是否禁用交互。
   *
   * @since 1.0.0
   */
  disabled?: boolean
  /**
   * 是否启用 divided。
   *
   * @since 1.0.0
   */
  divided?: boolean
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon?: string
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 操作命令。
   *
   * @since 1.0.0
   */
  command?: (item: ContextMenuSchema) => void
}

/**
 * 芋道原有的小写名称，保留为兼容别名。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type contextMenuSchema = ContextMenuSchema
