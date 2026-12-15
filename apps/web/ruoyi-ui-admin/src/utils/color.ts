/**
 * 判断是否 十六进制颜色值.。
 * 输入形式可为 #fff000 #f00
 *
 * @param color - 显示颜色
 * @returns Boolean
 * @since 1.0.0
 */
export const isHexColor = (color: string) => {
  const reg = /^#([0-9a-fA-F]{3}|[0-9a-fA-f]{6})$/
  return reg.test(color)
}

/**
 * RGB 颜色值转换为 十六进制颜色值.。
 * r, g, 和 b 需要在 [0, 255] 范围内
 *
 * @param r - 红色通道值
 * @param g - 绿色通道值
 * @param b - 第二个比较值
 * @returns String          类似#ff00ff
 * @since 1.0.0
 */
export const rgbToHex = (r: number, g: number, b: number) => {
  // tslint:disable-next-line:no-bitwise
  const hex = ((r << 16) | (g << 8) | b).toString(16)
  return '#' + new Array(Math.abs(hex.length - 7)).join('0') + hex
}

/**
 * 将十六进制颜色转换为RGB分量。
 *
 * @param hex - 十六进制颜色值
 * @param opacity - 不透明度
 * @returns 红、绿、蓝三个颜色分量
 * @since 1.0.0
 */
export const hexToRGB = (hex: string, opacity?: number) => {
  let sHex = hex.toLowerCase()
  if (isHexColor(hex)) {
    if (sHex.length === 4) {
      let sColorNew = '#'
      for (let i = 1; i < 4; i += 1) {
        sColorNew += sHex.slice(i, i + 1).concat(sHex.slice(i, i + 1))
      }
      sHex = sColorNew
    }
    const sColorChange: number[] = []
    for (let i = 1; i < 7; i += 2) {
      sColorChange.push(parseInt('0x' + sHex.slice(i, i + 2)))
    }
    // 显式传入的透明度（含 0）均输出 RGBA
    return opacity !== undefined
      ? 'RGBA(' + sColorChange.join(',') + ',' + opacity + ')'
      : 'RGB(' + sColorChange.join(',') + ')'
  }
  return sHex
}

/**
 * 判断当前颜色是否为深色。
 *
 * @param color - 显示颜色
 * @returns 颜色属于深色时返回true
 * @since 1.0.0
 */
export const colorIsDark = (color: string) => {
  if (!isHexColor(color)) return
  const [r, g, b] = hexToRGB(color)
    .replace(/(?:\(|\)|rgb|RGB)*/g, '')
    .split(',')
    .map((item) => Number(item))
  return r * 0.299 + g * 0.578 + b * 0.114 < 192
}

/**
 * 按指定比例调暗颜色。
 *
 * @param color - 显示颜色
 * @param amount - 变化量
 * @returns 调暗后的颜色值
 * @since 1.0.0
 */
export const darken = (color: string, amount: number) => {
  color = color.indexOf('#') >= 0 ? color.substring(1, color.length) : color
  amount = Math.trunc((255 * amount) / 100)
  return `#${subtractLight(color.substring(0, 2), amount)}${subtractLight(
    color.substring(2, 4),
    amount
  )}${subtractLight(color.substring(4, 6), amount)}`
}

/**
 * 按指定比例调亮颜色。
 *
 * @param color - 显示颜色
 * @param amount - 变化量
 * @returns 调亮后的颜色值
 * @since 1.0.0
 */
export const lighten = (color: string, amount: number) => {
  color = color.indexOf('#') >= 0 ? color.substring(1, color.length) : color
  amount = Math.trunc((255 * amount) / 100)
  return `#${addLight(color.substring(0, 2), amount)}${addLight(
    color.substring(2, 4),
    amount
  )}${addLight(color.substring(4, 6), amount)}`
}

/* Suma el porcentaje indicado a un color (RR, GG o BB) hexadecimal para aclararlo */
/**
 * 增加颜色分量的亮度。
 *
 * @param color - 显示颜色
 * @param amount - 变化量
 * @returns {string} The processed part of the color
 * @since 1.0.0
 */
const addLight = (color: string, amount: number) => {
  const cc = parseInt(color, 16) + amount
  const c = cc > 255 ? 255 : cc
  return c.toString(16).length > 1 ? c.toString(16) : `0${c.toString(16)}`
}

/**
 * 计算颜色的相对亮度。
 *
 * @param r - 红色通道值
 * @param g - 绿色通道值
 * @param b - 第二个比较值
 * @returns 按输入顺序生成的结果列表
 * @since 1.0.0
 */
const luminanace = (r: number, g: number, b: number) => {
  const a = [r, g, b].map((v) => {
    v /= 255
    return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4)
  })
  return a[0] * 0.2126 + a[1] * 0.7152 + a[2] * 0.0722
}

/**
 * 计算两种颜色之间的对比度。
 *
 * @param rgb1 - 第一组颜色分量
 * @param rgb2 - 第二组颜色分量
 * @returns 计算两种颜色之间的对比度的结果
 * @since 1.0.0
 */
const contrast = (rgb1: string[], rgb2: number[]) => {
  return (
    (luminanace(~~rgb1[0], ~~rgb1[1], ~~rgb1[2]) + 0.05) /
    (luminanace(rgb2[0], rgb2[1], rgb2[2]) + 0.05)
  )
}

/**
 * 根据背景亮度选择清晰可读的文字颜色。
 *
 * @param hexColor - Last selected color by the user
 * @returns 根据背景亮度选择清晰可读的文字颜色的结果
 * @since 1.0.0
 */
export const calculateBestTextColor = (hexColor: string) => {
  // 按 HEX（#fff / #ffffff，兼容不带 #）解析出 R、G、B 数值再计算对比度
  const hex = hexColor.startsWith('#') ? hexColor : `#${hexColor}`
  const rgbColor = hexToRGB(hex)
    .replace(/(?:\(|\)|rgb|RGB)*/g, '')
    .split(',')
  const contrastWithBlack = contrast(rgbColor, [0, 0, 0])

  return contrastWithBlack >= 12 ? '#000000' : '#FFFFFF'
}

/**
 * 降低颜色分量的亮度。
 *
 * @param color - 显示颜色
 * @param amount - 变化量
 * @returns {string} The processed part of the color
 * @since 1.0.0
 */
const subtractLight = (color: string, amount: number) => {
  const cc = parseInt(color, 16) - amount
  const c = cc < 0 ? 0 : cc
  return c.toString(16).length > 1 ? c.toString(16) : `0${c.toString(16)}`
}

// 预设颜色
export const PREDEFINE_COLORS = [
  '#ff4500',
  '#ff8c00',
  '#ffd700',
  '#90ee90',
  '#00ced1',
  '#1e90ff',
  '#c71585',
  '#409EFF',
  '#909399',
  '#C0C4CC',
  '#b7390b',
  '#ff7800',
  '#fad400',
  '#5b8c5f',
  '#00babd',
  '#1f73c3',
  '#711f57'
]

/**
 * 按比例混合两种颜色。
 *
 * @param color1 - 颜色1
 * @param color2 - 颜色2
 * @param weight - 混合权重
 * @returns 按指定比例混合后的颜色值
 * @since 1.0.0
 */
export const mix = (color1: string, color2: string, weight: number = 0.5): string => {
  let color = '#'
  for (let i = 0; i <= 2; i++) {
    const c1 = parseInt(color1.substring(1 + i * 2, 3 + i * 2), 16)
    const c2 = parseInt(color2.substring(1 + i * 2, 3 + i * 2), 16)
    const c = Math.round(c1 * weight + c2 * (1 - weight))
    color += c.toString(16).padStart(2, '0')
  }
  return color
}

/**
 * 读取 CssColorVariable 信息。
 *
 * @description 获取css变量的颜色值
 * @example getCssColorVariable('--el-color-primary', 0.5)
 * @example getCssColorVariable('--el-color-primary')
 * @example getCssColorVariable()
 * @param colorVariable - css变量名
 * @param opacity - 透明度
 * @returns {string} 颜色值
 * @since 1.0.0
 */
export const getCssColorVariable = (
  colorVariable: string = '--el-color-primary',
  opacity?: number
) => {
  const colorValue = getComputedStyle(document.documentElement)
    .getPropertyValue(colorVariable)
    .trim()
  if (colorValue) {
    return opacity !== undefined ? hexToRGB(colorValue, opacity) : colorValue
  }
  return ''
}
