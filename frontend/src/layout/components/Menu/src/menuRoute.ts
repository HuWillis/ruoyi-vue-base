import { isUrl } from '@/utils/is'
import { getRootPath } from '@/utils/layout'
import { resolveDynamicPath } from '@/utils/routeParams'
import { pathResolve } from '@/utils/routerHelper'

/**
 * 将菜单地址整理为可跳转的路径。
 *
 * @param targetPath - 目标路径
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const normalizeMenuTargetPath = (targetPath: string): string => {
  if (!targetPath || isUrl(targetPath)) {
    return targetPath
  }
  return targetPath.startsWith('/') ? targetPath : pathResolve('/', targetPath)
}

/**
 * 根据路径查找路由。
 *
 * @param routes - 路由配置列表
 * @param targetPath - 目标路径
 * @param parentPath - 父级路径
 * @param preferChild - 是否优先使用子节点
 * @returns 根据路径查找路由的结果
 * @since 1.0.0
 */
export const findRouteByPath = (
  routes: AppRouteRecordRaw[],
  targetPath: string,
  parentPath = '/',
  preferChild = true
):
  | {
      /**
       * 包含查询参数的完整路由路径。
       *
       * @since 1.0.0
       */
      fullPath: string
      /**
       * 路由信息。
       *
       * @since 1.0.0
       */
      route: AppRouteRecordRaw
    }
  | undefined => {
  for (const route of routes) {
    const fullPath = isUrl(route.path) ? route.path : pathResolve(parentPath, route.path)
    const resolvedFullPath = resolveDynamicPath(fullPath, route.meta?.params as Record<string, any>)
    if (fullPath === targetPath || resolvedFullPath === targetPath) {
      const child = preferChild
        ? findRouteByPath(route.children || [], targetPath, fullPath, preferChild)
        : undefined
      if (child) {
        return child
      }
      return { fullPath: resolvedFullPath, route }
    }
    const child = route.children?.length
      ? findRouteByPath(route.children, targetPath, fullPath, preferChild)
      : undefined
    if (child) {
      return child
    }
  }
}

/**
 * 获取根节点菜单路由。
 *
 * @param routes - 路由配置列表
 * @param targetPath - 目标路径
 * @returns 根节点菜单路由
 * @since 1.0.0
 */
export const getRootMenuRoute = (
  routes: AppRouteRecordRaw[],
  targetPath: string
):
  | {
      /**
       * 包含查询参数的完整路由路径。
       *
       * @since 1.0.0
       */
      fullPath: string
      /**
       * 路由信息。
       *
       * @since 1.0.0
       */
      route: AppRouteRecordRaw
    }
  | undefined => {
  const normalizedPath = normalizeMenuTargetPath(targetPath)
  for (const route of routes) {
    if (route.meta?.hidden) {
      continue
    }
    const fullPath = isUrl(route.path) ? route.path : pathResolve('/', route.path)
    const resolvedFullPath = resolveDynamicPath(fullPath, route.meta?.params as Record<string, any>)
    if (
      resolvedFullPath === normalizedPath ||
      (resolvedFullPath !== '/' && normalizedPath.startsWith(`${resolvedFullPath}/`)) ||
      findRouteByPath(route.children || [], normalizedPath, fullPath)
    ) {
      return { fullPath: resolvedFullPath, route }
    }
  }
}

/**
 * 获取根节点菜单活跃路径。
 *
 * @param routes - 路由配置列表
 * @param targetPath - 目标路径
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const getRootMenuActivePath = (routes: AppRouteRecordRaw[], targetPath: string): string => {
  return (
    getRootMenuRoute(routes, targetPath)?.fullPath ||
    getRootPath(normalizeMenuTargetPath(targetPath))
  )
}
