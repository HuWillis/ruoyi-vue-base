import type { RouteLocationRaw } from 'vue-router'
import qs from 'qs'

/**
 * 解析导航信息所需的路由元数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type RouteMetaLike = {
  /**
   * 地址中的锚点。
   *
   * @since 1.0.0
   */
  hash?: string
  /**
   * 内嵌页面地址。
   *
   * @since 1.0.0
   */
  iframeSrc?: string
  /**
   * 跳转地址。
   *
   * @since 1.0.0
   */
  link?: string
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params?: Record<string, any>
  /**
   * 查询参数。
   *
   * @since 1.0.0
   */
  query?: Record<string, any>
}

/**
 * 解析后的路由位置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ParsedRouteLocation {
  /**
   * 地址中的锚点。
   *
   * @since 1.0.0
   */
  hash?: string
  /**
   * 是否启用 iframe。
   *
   * @since 1.0.0
   */
  iframe?: boolean
  /**
   * 访问路径。
   *
   * @since 1.0.0
   */
  path: string
  /**
   * 查询参数。
   *
   * @since 1.0.0
   */
  query?: Record<string, any>
}

const ROUTE_IFRAME_QUERY_KEY = '_iframe'
const EXTERNAL_LINK_ROUTE_PREFIX = '/external-link'

/**
 * 解析查询字符串。
 *
 * @param queryString - 查询字符串
 * @returns 转换后的值
 * @since 1.0.0
 */
export const parseQueryString = (queryString = ''): Record<string, any> => {
  return qs.parse(queryString.replace(/^\?/, '')) as Record<string, any>
}

/**
 * 拆分路由路径。
 *
 * @param rawPath - raw路径
 * @returns 类型为 `ParsedRouteLocation` 的结果
 * @since 1.0.0
 */
export const splitRoutePath = (rawPath: string | null | undefined): ParsedRouteLocation => {
  if (!rawPath) {
    return { path: '' }
  }

  const hashIndex = rawPath.indexOf('#')
  const pathWithQuery = hashIndex === -1 ? rawPath : rawPath.slice(0, hashIndex)
  const hash = hashIndex === -1 ? undefined : rawPath.slice(hashIndex)
  const questionMarkIndex = pathWithQuery.indexOf('?')
  if (questionMarkIndex === -1) {
    return {
      ...(hash ? { hash } : {}),
      path: pathWithQuery
    }
  }

  const path = pathWithQuery.slice(0, questionMarkIndex)
  const query = parseQueryString(pathWithQuery.slice(questionMarkIndex + 1))
  return {
    ...(hash ? { hash } : {}),
    path,
    ...(Object.keys(query).length ? { query } : {})
  }
}

/**
 * 拆分路由地址和查询参数。
 *
 * @param rawPath - raw路径
 * @returns 解析后的路径与查询参数
 * @since 1.0.0
 */
export const parseRouteLocation = (rawPath: string | null | undefined): ParsedRouteLocation => {
  return splitRoutePath(rawPath)
}

/**
 * 解析外部链接中的路径和参数。
 *
 * @param rawPath - raw路径
 * @returns 转换后的值
 * @since 1.0.0
 */
export const parseExternalRouteLocation = (rawPath: string): ParsedRouteLocation => {
  try {
    const url = new URL(rawPath)
    if (!url.searchParams.has(ROUTE_IFRAME_QUERY_KEY)) {
      return { path: rawPath }
    }
    url.searchParams.delete(ROUTE_IFRAME_QUERY_KEY)
    return {
      iframe: true,
      path: url.toString()
    }
  } catch {
    return { path: rawPath }
  }
}

/**
 * 获取外部路由路径。
 *
 * @param id - 记录编号
 * @param name - 名称
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const getExternalRoutePath = (id: number | string | undefined, name: string): string => {
  return `${EXTERNAL_LINK_ROUTE_PREFIX}/${encodeURIComponent(String(id || name))}`
}

/**
 * 读取 DynamicPathParamNames 信息。
 *
 * @param path - 访问路径
 * @returns  DynamicPathParamNames 信息
 * @since 1.0.0
 */
export const getDynamicPathParamNames = (path: string): string[] => {
  const names: string[] = []
  path.replace(/:([A-Za-z0-9_]+)(?:\([^/]*\))?[?+*]?/g, (_matched, key) => {
    names.push(key)
    return _matched
  })
  return names
}

/**
 * 拆分动态路由的参数片段。
 *
 * @param path - 访问路径
 * @param query - 查询参数
 * @returns 拆分得到的动态参数
 * @since 1.0.0
 */
export const splitDynamicRouteParams = (
  path: string,
  query?: Record<string, any>
): {
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params?: Record<string, any>
  /**
   * 查询参数。
   *
   * @since 1.0.0
   */
  query?: Record<string, any>
} => {
  if (!query || !Object.keys(query).length) {
    return {}
  }
  const paramNames = getDynamicPathParamNames(path)
  if (!paramNames.length) {
    return { query }
  }
  const nextQuery = { ...query }
  const params: Record<string, any> = {}
  paramNames.forEach((name) => {
    const value = nextQuery[name]
    if (value === undefined || value === null || value === '') {
      return
    }
    params[name] = value
    delete nextQuery[name]
  })
  return {
    ...(Object.keys(params).length ? { params } : {}),
    ...(Object.keys(nextQuery).length ? { query: nextQuery } : {})
  }
}

/**
 * 判断是否符合 RepeatableParam 条件。
 *
 * @param matched - 匹配的路由记录
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isRepeatableParam = (matched: string): boolean =>
  matched.endsWith('*') || matched.endsWith('+')

/**
 * 编码路由参数。
 *
 * @param matched - 匹配的路由记录
 * @param value - 当前取值
 * @returns 处理后的文本
 * @since 1.0.0
 */
const encodeRouteParam = (matched: string, value: any): string => {
  if (Array.isArray(value)) {
    const encodedSegments = value.map((item) => encodeURIComponent(String(item)))
    return isRepeatableParam(matched)
      ? encodedSegments.join('/')
      : encodeURIComponent(value.map((item) => String(item)).join(','))
  }
  return encodeURIComponent(String(value))
}

/**
 * 替换动态路由中的参数占位符。
 *
 * @param path - 访问路径
 * @param params - 请求参数
 * @returns 代入参数后的路由地址
 * @since 1.0.0
 */
export const resolveDynamicPath = (path: string, params?: Record<string, any>): string => {
  if (!params) {
    return path
  }
  return path.replace(/:([A-Za-z0-9_]+)(?:\([^/]*\))?[?+*]?/g, (matched, key) => {
    const value = params[key]
    return value === undefined || value === null ? matched : encodeRouteParam(matched, value)
  })
}

/**
 * 生成路由跳转所需的位置对象。
 *
 * @param path - 访问路径
 * @param meta - 路由附加信息
 * @param routeName - 路由名称
 * @returns 可用于路由跳转的目标位置
 * @since 1.0.0
 */
export const createRouteLocation = (
  path: string,
  meta?: RouteMetaLike,
  routeName?: string
): RouteLocationRaw => {
  const hash = meta?.hash
  const params = meta?.params
  const query = meta?.query

  if (params && Object.keys(params).length > 0 && routeName) {
    return {
      ...(hash ? { hash } : {}),
      name: routeName,
      params,
      query
    }
  }

  return {
    ...(hash ? { hash } : {}),
    path: resolveDynamicPath(path, params),
    query
  }
}
