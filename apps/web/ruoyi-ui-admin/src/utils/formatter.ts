import { floatToFixed2 } from '@/utils'

// 格式化金额【分转元】
/**
 * 将以分为单位的金额格式化为元。
 *
 * @param _ - 回调签名中未使用的参数
 * @param __ - 回调签名中未使用的参数
 * @param cellValue - 当前单元格的值
 * @param ___ - 回调签名中未使用的参数
 * @returns 以元为单位的金额文本
 * @since 1.0.0
 */
// @ts-ignore
export const fenToYuanFormat = (_, __, cellValue: any, ___) => {
  return `￥${floatToFixed2(cellValue)}`
}
