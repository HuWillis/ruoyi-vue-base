import type { VNodeChild } from 'vue'

/**
 * DescriptionsSchema 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DescriptionsSchema {
  /**
   * 占多少分。
   *
   * @since 1.0.0
   */
  span?: number
  /**
   * 字段名。
   *
   * @since 1.0.0
   */
  field: string
  /**
   * 标签名称。
   *
   * @since 1.0.0
   */
  label?: string
  /**
   * 字段映射。
   *
   * @since 1.0.0
   */
  mappedField?: string
  /**
   * 显示宽度。
   *
   * @since 1.0.0
   */
  width?: string | number
  /**
   * 最小宽度。
   *
   * @since 1.0.0
   */
  minWidth?: string | number
  /**
   * 单元格内容对齐方式。
   *
   * @since 1.0.0
   */
  align?: 'left' | 'center' | 'right'
  /**
   * 表单标签对齐方式。
   *
   * @since 1.0.0
   */
  labelAlign?: 'left' | 'center' | 'right'
  /**
   * 类名。
   *
   * @since 1.0.0
   */
  className?: string
  /**
   * 标签类名。
   *
   * @since 1.0.0
   */
  labelClassName?: string
  /**
   * add by 星语：支持时间的格式化。
   *
   * @since 1.0.0
   */
  dateFormat?: string
  /**
   * add by 星语：支持 dict 字典数据。
   *
   * @since 1.0.0
   */
  dictType?: string
  /**
   * 渲染函数：default 参数为整条 data，label 参数为当前 schema 项；同名模板插槽优先。
   *
   * @since 1.0.0
   */
  slots?: {
    /**
     * 未指定时使用的默认值。
     *
     * @since 1.0.0
     */
    default?: (...args: any[]) => VNodeChild
    /**
     * 界面显示的标签。
     *
     * @since 1.0.0
     */
    label?: (...args: any[]) => VNodeChild
  }
}
