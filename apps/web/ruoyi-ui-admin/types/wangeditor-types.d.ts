import { SlateDescendant } from '@wangeditor-next/editor'

declare module 'slate' {
  /**
   * 编辑器扩展的数据类型。
   *
   * @author HuWillis
   * @since 1.0.0
   */
  interface CustomTypes {
    /**
     * 编辑器文本节点的内容与行内样式。
     *
     * @since 1.0.0
     */
    Text: {
      /**
       * 显示文本。
       *
       * @since 1.0.0
       */
      text: string
      /**
       * 文字是否加粗。
       *
       * @since 1.0.0
       */
      bold?: boolean
      /**
       * 文字是否倾斜。
       *
       * @since 1.0.0
       */
      italic?: boolean
      /**
       * 编码。
       *
       * @since 1.0.0
       */
      code?: boolean
      /**
       * 是否启用 through。
       *
       * @since 1.0.0
       */
      through?: boolean
      /**
       * 是否显示下划线。
       *
       * @since 1.0.0
       */
      underline?: boolean
      /**
       * 是否启用 sup。
       *
       * @since 1.0.0
       */
      sup?: boolean
      /**
       * 子表。
       *
       * @since 1.0.0
       */
      sub?: boolean
      /**
       * 显示颜色。
       *
       * @since 1.0.0
       */
      color?: string
      /**
       * 背景颜色。
       *
       * @since 1.0.0
       */
      bgColor?: string
      /**
       * 字体大小。
       *
       * @since 1.0.0
       */
      fontSize?: string
      /**
       * 字体名称。
       *
       * @since 1.0.0
       */
      fontFamily?: string
    }

    /**
     * 编辑器元素的节点类型。
     *
     * @since 1.0.0
     */
    Element: {
      /**
       * 类型标识。
       *
       * @since 1.0.0
       */
      type: string
      /**
       * 下级节点列表。
       *
       * @since 1.0.0
       */
      children: SlateDescendant[]
    }
  }
}
