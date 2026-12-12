// copy to vben-admin

const toString = Object.prototype.toString

/**
 * 判断输入是否属于指定类型。
 *
 * @param val - 输入值
 * @param type - 类型标识
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const is = (val: unknown, type: string) => {
  return toString.call(val) === `[object ${type}]`
}

/**
 * 判断是否符合 Def 条件。
 *
 * @typeParam T - 输入数据的类型
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isDef = <T = unknown>(val?: T): val is T => {
  return typeof val !== 'undefined'
}

/**
 * 判断值是否为undefined。
 *
 * @typeParam T - 输入数据的类型
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isUnDef = <T = unknown>(val?: T): val is T => {
  return !isDef(val)
}

/**
 * 判断是否为目标对象。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isObject = (val: any): val is Record<any, any> => {
  return val !== null && is(val, 'Object')
}

/**
 * 判断是否为空值。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isEmpty = (val: any): boolean => {
  if (val === null || val === undefined || typeof val === 'undefined') {
    return true
  }
  if (isArray(val) || isString(val)) {
    return val.length === 0
  }

  if (val instanceof Map || val instanceof Set) {
    return val.size === 0
  }

  if (isObject(val)) {
    return Object.keys(val).length === 0
  }

  return false
}

/**
 * 判断是否为目标日期。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isDate = (val: unknown): val is Date => {
  return is(val, 'Date')
}

/**
 * 判断是否为空值。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isNull = (val: unknown): val is null => {
  return val === null
}

/**
 * 判断输入是否为空或未定义。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isNullAndUnDef = (val: unknown): val is null | undefined => {
  return isUnDef(val) && isNull(val)
}

/**
 * 判断输入是否为空或未定义。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isNullOrUnDef = (val: unknown): val is null | undefined => {
  return isUnDef(val) || isNull(val)
}

/**
 * 判断是否为编号。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isNumber = (val: unknown): val is number => {
  return is(val, 'Number')
}

/**
 * 判断是否为当前尚未完成的异步任务。
 *
 * @typeParam T - 输入数据的类型
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isPromise = <T = any>(val: unknown): val is Promise<T> => {
  return is(val, 'Promise') && isObject(val) && isFunction(val.then) && isFunction(val.catch)
}

/**
 * 判断是否为字符串。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isString = (val: unknown): val is string => {
  return is(val, 'String')
}

/**
 * 判断是否为处理函数。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isFunction = (val: unknown): val is Function => {
  return typeof val === 'function'
}

/**
 * 判断是否符合 Boolean 条件。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isBoolean = (val: unknown): val is boolean => {
  return is(val, 'Boolean')
}

/**
 * 判断是否符合 RegExp 条件。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isRegExp = (val: unknown): val is RegExp => {
  return is(val, 'RegExp')
}

/**
 * 判断输入是否为数组。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isArray = (val: any): val is Array<any> => {
  return val && Array.isArray(val)
}

/**
 * 判断是否符合 Window 条件。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isWindow = (val: any): val is Window => {
  return typeof window !== 'undefined' && is(val, 'Window')
}

/**
 * 判断是否为目标元素。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isElement = (val: unknown): val is Element => {
  return isObject(val) && !!val.tagName
}

/**
 * 判断是否为映射表。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isMap = (val: unknown): val is Map<any, any> => {
  return is(val, 'Map')
}

export const isServer = typeof window === 'undefined'

export const isClient = !isServer

/**
 * 判断是否为访问地址。
 *
 * @param path - 访问路径
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isUrl = (path: string): boolean => {
  // 使用 URL 解析，兼容 query、hash 中的中文、空格、嵌套链接等
  // 只认 http、https 外链，避免 javascript:、mailto: 等协议进入 window.open 或 iframe
  try {
    const { protocol } = new URL(path)
    return protocol === 'http:' || protocol === 'https:'
  } catch {
    return false
  }
}

/**
 * 判断是否为深色。
 *
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isDark = (): boolean => {
  return window.matchMedia('(prefers-color-scheme: dark)').matches
}

/**
 * 是否是图片链接。
 *
 * @param path - 访问路径
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isImgPath = (path: string): boolean => {
  return /(https?:\/\/|data:image\/).*?\.(png|jpg|jpeg|gif|svg|webp|ico)/gi.test(path)
}

/**
 * 判断输入是否为空值。
 *
 * @param val - 输入值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isEmptyVal = (val: any): boolean => {
  return val === '' || val === null || val === undefined
}

/**
 * 校验服务器主机名或 IP，不包含协议、路径和端口。
 *
 * @param value - 当前取值
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export function isServerHost(value?: null | string): boolean {
  if (!value || value.length > 253) return false
  const ipv4 = /^(?:25[0-5]|2[0-4]\d|1\d{2}|[1-9]?\d)(?:\.(?:25[0-5]|2[0-4]\d|1\d{2}|[1-9]?\d)){3}$/
  if (value.includes(':')) {
    let address = value
    if (address.includes('.')) {
      const index = address.lastIndexOf(':')
      if (!ipv4.test(address.slice(index + 1))) return false
      address = `${address.slice(0, index + 1)}0:0`
    }
    const parts = address.split('::')
    if (
      parts.length > 2 ||
      !parts.every((part) => part === '' || /^[\da-f]{1,4}(?::[\da-f]{1,4})*$/i.test(part))
    )
      return false
    const count = parts.reduce((total, part) => total + (part ? part.split(':').length : 0), 0)
    return parts.length === 2 ? count < 8 : count === 8
  }
  if (/^\d+(?:\.\d+){3}$/.test(value)) return ipv4.test(value)
  return /^[a-z\d](?:[a-z\d-]{0,61}[a-z\d])?(?:\.[a-z\d](?:[a-z\d-]{0,61}[a-z\d])?)*\.?$/i.test(
    value
  )
}

/**
 * 判断字符串是否包含中文。
 *
 * @param str - 待处理的字符串
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const hasChinese = (str: string) => {
  return /[\u4e00-\u9fa5]/.test(str)
}
