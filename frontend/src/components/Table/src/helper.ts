import type { ColumnFixed, TableColumn } from './types'

// 列设置中不参与显隐/排序/固定的特殊列（与上游 constants 一致，仅在 Table 内使用）
export const DEFAULT_FILTER_COLUMN = ['expand', 'selection']

// 列的稳定标识（列设置偏好与 ElTableColumn 的 VNode key 共用）：
/**
 * 优先显式 columnKey（区分同 field 的列），其次 field，再次 type，最后 label。
 *
 * @param column - 列配置
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const getColumnKey = (column: TableColumn): string =>
  column.columnKey || column.field || (column.type ? `__type_${column.type}` : column.label || '')

/**
 * 统一列固定值：true 与 ElTableColumn 一致视为 left，其余非 left/right 视为不固定。
 *
 * @param fixed - 是否固定显示
 * @returns 条件满足时返回 true，否则返回 false
 * @since 1.0.0
 */
export const normalizeColumnFixed = (fixed: unknown): ColumnFixed => {
  if (fixed === 'right') return 'right'
  if (fixed === 'left' || fixed === true) return 'left'
  return false
}

/**
 * 设置当前位置索引。
 *
 * @param reserveIndex - 需要保留的索引
 * @param index - 当前位置索引
 * @param size - 尺寸
 * @param current - 当前选中项
 * @since 1.0.0
 */
export const setIndex = (reserveIndex: boolean, index: number, size: number, current: number) => {
  const newIndex = index + 1
  if (reserveIndex) {
    return size * (current - 1) + newIndex
  } else {
    return newIndex
  }
}
