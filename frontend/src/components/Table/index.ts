import Table from './src/Table.vue'
import type { TableInstance } from 'element-plus'
import type { TableColumn, TableSetProps } from './src/types'
import TableSelectForm from './src/TableSelectForm.vue'

export type {
  ColumnFixed,
  Pagination,
  TableColumn,
  TableProps,
  TableSetProps,
  TableSetPropsType,
  TableSlotDefault
} from './src/types'

/**
 * TableExpose 的数据结构。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TableExpose {
  /**
   * 集合属性。
   *
   * @since 1.0.0
   */
  setProps: (props: Recordable) => void
  /**
   * 集合列。
   *
   * @since 1.0.0
   */
  setColumn: (columnProps: TableSetProps[], columnsChildren?: TableColumn[]) => void
  /**
   * 添加列。
   *
   * @since 1.0.0
   */
  addColumn: (column: TableColumn, index?: number) => void
  /**
   * 移除表格列。
   *
   * @since 1.0.0
   */
  delColumn: (field: string) => void
  /**
   * 已选数据项。
   *
   * @since 1.0.0
   */
  selections: Recordable[]
  /**
   * 表格组件实例引用。
   *
   * @since 1.0.0
   */
  elTableRef: TableInstance
}

export { Table, TableSelectForm }
