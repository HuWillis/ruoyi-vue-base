/**
 * 数据字典工具类
 */
import { useDictStoreWithOut } from '@/store/modules/dict'
import type { ElementPlusInfoType } from '@/types/elementPlus'

const dictStore = useDictStoreWithOut()

/**
 * 获取 dictType 对应的数据字典数组。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictDataType {
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /** 1 表示仅供历史回显。 */
  status?: number
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string | number | boolean
  /**
   * 颜色类型。
   *
   * @since 1.0.0
   */
  colorType: ElementPlusInfoType | ''
  /**
   * 附加的样式类名。
   *
   * @since 1.0.0
   */
  cssClass: string
}

/**
 * 值为数字的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NumberDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: number
}

/**
 * 值为字符串的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface StringDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string
}

/**
 * 值为布尔值的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface BooleanDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: boolean
}

/**
 * 默认只返回可选项，历史筛选显式包含停用项。
 *
 * @since 1.0.0
 */
export const getDictOptions = (dictType: string, includeDisabled = false): StringDictDataType[] =>
  dictStore.getDictByType(dictType, includeDisabled) ?? []

/**
 * 补齐已选但已从选项移除的编码。保留原类型供控件匹配，禁止重新选入。
 *
 * @param rows - 当前控件可展示的选项
 * @param selected - 表单当前值
 * @returns 附带历史值的选项，不修改缓存
 * @since 1.0.0
 */
export const withSelectedDictValues = (rows: DictDataType[], selected: unknown): DictDataType[] => {
  const result = [...rows]
  const keys = new Set(rows.map((item) => String(item.value)))
  for (const value of Array.isArray(selected) ? selected : [selected]) {
    if (typeof value !== 'string' && typeof value !== 'boolean' && typeof value !== 'number')
      continue
    const code = String(value)
    if (!code.trim() || keys.has(code)) continue
    keys.add(code)
    result.push({
      value,
      label: code,
      status: 1,
      dictType: rows[0]?.dictType ?? '',
      colorType: '',
      cssClass: ''
    })
  }
  return result
}

/**
 * 将可无损往返的编码转为整数，保留顺序，排除前导零、非整数和超出安全范围的编码。
 *
 * @param rows - 原始字典选项
 * @returns 可以安全提交的整数选项
 * @since 1.0.0
 */
export const toIntDictOptions = (rows: DictDataType[]): NumberDictDataType[] =>
  rows.flatMap((row) => {
    const value = Number(row.value)
    return Number.isSafeInteger(value) && String(value) === String(row.value)
      ? [{ ...row, value }]
      : []
  })

// 生成表单受 Java 字段范围约束，动态流程的 int 仍遵循 JavaScript 安全整数契约。
const integerMax = { Byte: 127, Short: 32767, Integer: 2147483647 }

/**
 * 按目标整型范围返回可无损提交的选项，省略类型时沿用安全整数范围。
 *
 * @param dictType - 字典类型
 * @param includeDisabled - 是否保留历史项
 * @param javaType - 生成字段声明的整数类型
 * @returns 保留原排序且满足目标整数范围的选项
 * @since 1.0.0
 */
export const getIntDictOptions = (
  dictType: string,
  includeDisabled = false,
  javaType?: keyof typeof integerMax
): NumberDictDataType[] => {
  const rows = toIntDictOptions(getDictOptions(dictType, includeDisabled))
  if (!javaType) return rows
  const max = integerMax[javaType]
  return rows.filter(({ value }) => value >= -max - 1 && value <= max)
}

/** 保留字符串编码的前导零。 */
export const getStrDictOptions = (
  dictType: string,
  includeDisabled = false
): StringDictDataType[] =>
  getDictOptions(dictType, includeDisabled).map((row) => ({ ...row, value: String(row.value) }))

/**
 * Long 编码按十进制文本比较边界，避免前导零和大整数被 Number 合并。
 *
 * @param dictType - 字典类型
 * @param includeDisabled - 是否包含停用项
 * @returns 可无损转换为 Java Long 的字符串选项
 * @since 1.0.0
 */
export const getLongDictOptions = (
  dictType: string,
  includeDisabled = false
): StringDictDataType[] =>
  getStrDictOptions(dictType, includeDisabled).filter(({ value }) => {
    if (!/^(0|-?[1-9]\d{0,18})$/.test(value)) return false
    const negative = value.startsWith('-')
    const digits = negative ? value.slice(1) : value
    return (
      digits.length < 19 || digits <= (negative ? '9223372036854775808' : '9223372036854775807')
    )
  })

/**
 * 仅接受小写 true 和 false，其他编码没有隐含的布尔语义。
 *
 * @param rows - 原始字典选项
 * @returns 可无损往返的布尔选项
 * @since 1.0.0
 */
export const toBoolDictOptions = (rows: DictDataType[]): BooleanDictDataType[] =>
  rows.flatMap((row) => {
    const code = String(row.value)
    return code === 'true' || code === 'false' ? [{ ...row, value: code === 'true' }] : []
  })

/** 布尔字典的接口编码为 true 和 false。 */
export const getBoolDictOptions = (
  dictType: string,
  includeDisabled = false
): BooleanDictDataType[] => toBoolDictOptions(getDictOptions(dictType, includeDisabled))

/** 回显不受可选状态限制。 */
export const getDictObj = (dictType: string, value: unknown): DictDataType | undefined =>
  value == null ? undefined : dictStore.getDictItem(dictType, value)

/** 未登记的历史值保留原始编码，与 Excel 导出一致。 */
export const getDictLabel = (dictType: string, value: unknown): string =>
  getDictObj(dictType, value)?.label ?? String(value ?? '')

export { DICT_TYPE } from '@/dict'
