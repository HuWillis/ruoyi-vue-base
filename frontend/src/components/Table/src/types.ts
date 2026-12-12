import type { ComponentSize } from 'element-plus'
import type { CSSProperties, VNodeChild } from 'vue'

// 注意：本文件是 Table 类型的唯一定义处，外部请通过公共入口 @/components/Table 以 import type 导入

/**
 * 列固定方式：false 表示不固定。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ColumnFixed = false | 'left' | 'right'

/**
 * 表格列的展示和取值规则。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TableColumn {
  /**
   * 绑定的数据字段。
   *
   * @since 1.0.0
   */
  field: string
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label?: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: string
  /**
   * 是否隐藏。
   *
   * @since 1.0.0
   */
  hidden?: boolean
  /**
   * 下级节点列表。
   *
   * @since 1.0.0
   */
  children?: TableColumn[]
  /**
   * 供调用方处理 slots 事件的回调。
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
     * 表头内容。
     *
     * @since 1.0.0
     */
    header?: (...args: any[]) => VNodeChild
  }
  /**
   * 当前位置索引。
   *
   * @since 1.0.0
   */
  index?: number | ((index: number) => number)
  /**
   * 列键。
   *
   * @since 1.0.0
   */
  columnKey?: string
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
   * true 与 ElTableColumn 一致，等同于 left。
   *
   * @since 1.0.0
   */
  fixed?: boolean | 'left' | 'right'
  /**
   * 渲染顶部栏。
   *
   * @since 1.0.0
   */
  renderHeader?: (...args: any[]) => VNodeChild
  /**
   * 排序方法。
   *
   * @since 1.0.0
   */
  sortMethod?: (...args: any[]) => number
  /**
   * 排序依据。
   *
   * @since 1.0.0
   */
  sortBy?: string | string[] | ((...args: any[]) => string | string[])
  /**
   * 列可切换的排序方向。
   *
   * @since 1.0.0
   */
  sortOrders?: (string | null)[]
  /**
   * 是否启用 resizable。
   *
   * @since 1.0.0
   */
  resizable?: boolean
  /**
   * 显示值的格式化函数。
   *
   * @since 1.0.0
   */
  formatter?: (...args: any[]) => any
  /**
   * 字典类型：未配置 slots / formatter 时，使用 DictTag 渲染单元格，例如 DICT_TYPE.COMMON_STATUS。
   *
   * @since 1.0.0
   */
  dictType?: string
  /**
   * 字典值类型（兼容原 CrudSchema 的配置）：DictTag 按字符串比较字典值，表格渲染不依赖该值。
   *
   * @since 1.0.0
   */
  dictClass?: 'string' | 'number' | 'boolean'
  /**
   * 是否启用 showOverflowTooltip。
   *
   * @since 1.0.0
   */
  showOverflowTooltip?: boolean
  /**
   * 单元格内容对齐方式。
   *
   * @since 1.0.0
   */
  align?: 'left' | 'center' | 'right'
  /**
   * 表头对齐方式。
   *
   * @since 1.0.0
   */
  headerAlign?: 'left' | 'center' | 'right'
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
   * 供调用方处理 selectable 事件的回调。
   *
   * @since 1.0.0
   */
  selectable?: (...args: any[]) => boolean
  /**
   * 是否启用 reserveSelection。
   *
   * @since 1.0.0
   */
  reserveSelection?: boolean
  /**
   * 可选的列筛选项。
   *
   * @since 1.0.0
   */
  filters?: Array<{
    /**
     * 显示文本。
     *
     * @since 1.0.0
     */
    text: string
    /**
     * 当前取值。
     *
     * @since 1.0.0
     */
    value: string
  }>
  /**
   * 筛选浮层位置。
   *
   * @since 1.0.0
   */
  filterPlacement?: string
  /**
   * 过滤条件多个。
   *
   * @since 1.0.0
   */
  filterMultiple?: boolean
  /**
   * 过滤条件方法。
   *
   * @since 1.0.0
   */
  filterMethod?: (...args: any[]) => boolean
  /**
   * 已选中的筛选值。
   *
   * @since 1.0.0
   */
  filteredValue?: string[]
  [key: string]: any
}

/**
 * 表格默认插槽。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TableSlotDefault {
  /**
   * 当前数据行。
   *
   * @since 1.0.0
   */
  row: Recordable
  /**
   * 列配置。
   *
   * @since 1.0.0
   */
  column: TableColumn
  /**
   * 索引。
   *
   * @since 1.0.0
   */
  $index: number
  [key: string]: any
}

/**
 * Pagination 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface Pagination {
  /**
   * 是否启用 small。
   *
   * @since 1.0.0
   */
  small?: boolean
  /**
   * 是否启用 background。
   *
   * @since 1.0.0
   */
  background?: boolean
  /**
   * 每页显示的记录数。
   *
   * @since 1.0.0
   */
  pageSize?: number
  /**
   * 默认分页大小。
   *
   * @since 1.0.0
   */
  defaultPageSize?: number
  /**
   * 满足查询条件的记录总数。
   *
   * @since 1.0.0
   */
  total?: number
  /**
   * 分页数量。
   *
   * @since 1.0.0
   */
  pageCount?: number
  /**
   * 分页栏最多展示的页码数量。
   *
   * @since 1.0.0
   */
  pagerCount?: number
  /**
   * 当前分页。
   *
   * @since 1.0.0
   */
  currentPage?: number
  /**
   * 默认当前分页。
   *
   * @since 1.0.0
   */
  defaultCurrentPage?: number
  /**
   * 布局方式。
   *
   * @since 1.0.0
   */
  layout?: string
  /**
   * 可选的每页记录数。
   *
   * @since 1.0.0
   */
  pageSizes?: number[]
  /**
   * 浮层附加样式类。
   *
   * @since 1.0.0
   */
  popperClass?: string
  /**
   * 上一页按钮的文本。
   *
   * @since 1.0.0
   */
  prevText?: string
  /**
   * 下一个文字。
   *
   * @since 1.0.0
   */
  nextText?: string
  /**
   * 是否禁用交互。
   *
   * @since 1.0.0
   */
  disabled?: boolean
  /**
   * 是否启用 hideOnSinglePage。
   *
   * @since 1.0.0
   */
  hideOnSinglePage?: boolean
}

/**
 * 表格集合属性。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TableSetProps {
  /**
   * 绑定的数据字段。
   *
   * @since 1.0.0
   */
  field: string
  /**
   * 访问路径。
   *
   * @since 1.0.0
   */
  path: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: any
}

/**
 * 芋道原有名称。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TableSetPropsType = TableSetProps

/**
 * 列设置中用户确认的偏好（按顺序），只叠加在渲染列上，不写回源列。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ColumnPreference {
  /**
   * 唯一键。
   *
   * @since 1.0.0
   */
  key: string
  /**
   * 是否在菜单中隐藏。
   *
   * @since 1.0.0
   */
  hidden: boolean
  /**
   * 是否固定显示。
   *
   * @since 1.0.0
   */
  fixed: ColumnFixed
}

/**
 * 表格属性。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TableProps = {
  /**
   * 每页显示的记录数。
   *
   * @since 1.0.0
   */
  pageSize?: number
  /**
   * 当前分页。
   *
   * @since 1.0.0
   */
  currentPage?: number
  /**
   * 是否多选。
   *
   * @since 1.0.0
   */
  selection?: boolean
  /**
   * 是否展开行。
   *
   * @since 1.0.0
   */
  expand?: boolean
  /**
   * 是否展示表格的工具栏。
   *
   * @since 1.0.0
   */
  showAction?: boolean
  /**
   * 是否所有的超出隐藏，优先级低于schema中的showOverflowTooltip,。
   *
   * @since 1.0.0
   */
  showOverflowTooltip?: boolean
  /**
   * 表头。
   *
   * @since 1.0.0
   */
  columns?: TableColumn[]
  /**
   * 列设置“还原”使用的默认列。
   *
   * @since 1.0.0
   */
  defaultColumns?: TableColumn[]
  /**
   * 是否展示分页。
   *
   * @since 1.0.0
   */
  pagination?: Pagination | undefined
  /**
   * 仅对 type=selection 的列有效，类型为 Boolean，为 true 则会在数据更新之后保留之前选中的数据（需指定 row-key）
   *
   * @since 1.0.0
   */
  reserveSelection?: boolean
  /**
   * 加载状态。
   *
   * @since 1.0.0
   */
  loading?: boolean
  /**
   * 是否叠加索引。
   *
   * @since 1.0.0
   */
  reserveIndex?: boolean
  /**
   * 对齐方式。
   *
   * @since 1.0.0
   */
  align?: 'left' | 'center' | 'right'
  /**
   * 表头对齐方式。
   *
   * @since 1.0.0
   */
  headerAlign?: 'left' | 'center' | 'right'
  /**
   * 当前数据项。
   *
   * @since 1.0.0
   */
  data?: Recordable
  /**
   * 图片、视频自动预览字段数组。
   *
   * @since 1.0.0
   */
  imagePreview?: string[]
  /**
   * 视频预览配置。
   *
   * @since 1.0.0
   */
  videoPreview?: string[]
  /**
   * 尺寸。
   *
   * @since 1.0.0
   */
  size?: ComponentSize
  /**
   * 行键。
   *
   * @since 1.0.0
   */
  rowKey?: string | ((row: Recordable) => string | number)
  /**
   * 自定义内容（卡片模式）
   *
   * @since 1.0.0
   */
  customContent?: boolean
  /**
   * 卡片正文样式。
   *
   * @since 1.0.0
   */
  cardBodyStyle?: CSSProperties
  /**
   * 卡片正文样式类。
   *
   * @since 1.0.0
   */
  cardBodyClass?: string
  /**
   * 卡片容器样式。
   *
   * @since 1.0.0
   */
  cardWrapStyle?: CSSProperties
  /**
   * 卡片容器样式类。
   *
   * @since 1.0.0
   */
  cardWrapClass?: string
} & Recordable
