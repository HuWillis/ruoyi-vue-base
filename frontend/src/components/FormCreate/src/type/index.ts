/**
 * 左侧拖拽按钮。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MenuItem {
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon: string
}

/**
 * 左侧拖拽按钮分类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface Menu {
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 记录列表。
   *
   * @since 1.0.0
   */
  list: MenuItem[]
}

/**
 * 通用下拉组件 Props 类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ApiSelectProps {
  /**
   * 组件名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 选项标签。
   *
   * @since 1.0.0
   */
  labelField?: string
  /**
   * 选项的值。
   *
   * @since 1.0.0
   */
  valueField?: string
  /**
   * url 接口。
   *
   * @since 1.0.0
   */
  url?: string
  /**
   * 是否字典选择器。
   *
   * @since 1.0.0
   */
  isDict?: boolean
}

/**
 * 选择组件规则配置类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SelectRuleOption {
  /**
   * label 名称。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 组件名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 组件图标。
   *
   * @since 1.0.0
   */
  icon: string
  /**
   * 组件规则。
   *
   * @since 1.0.0
   */
  props?: any[]
  /**
   * 事件配置。
   *
   * @since 1.0.0
   */
  event?: any[]
}
