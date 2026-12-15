import type { RouteMeta } from 'vue-router'
import { isUrl } from '@/utils/is'
import { cloneDeep } from 'lodash-es'
import { findPath } from '@/utils/tree'

/**
 * 标签页映射表类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TabMapTypes = {
  [key: string]: string[]
}

export const tabPathMap = reactive<TabMapTypes>({})

/**
 * 读取 AllParentPath 信息。
 *
 * @typeParam T - 输入数据的类型
 * @param treeData - 树数据
 * @param path - 访问路径
 * @returns  AllParentPath 信息
 * @since 1.0.0
 */
export const getAllParentPath = <T = Recordable>(treeData: T[], path: string) => {
  const menuList = findPath(treeData, (n) => n.path === path) as AppRouteRecordRaw[]
  return (menuList || []).map((item) => item.path)
}

/**
 * 初始化标签页映射表。
 *
 * @param routes - 路由配置列表
 * @since 1.0.0
 */
export const initTabMap = (routes: AppRouteRecordRaw[]) => {
  for (const v of routes) {
    const meta = (v.meta ?? {}) as RouteMeta
    if (!meta?.hidden) {
      tabPathMap[v.path] = []
    }
  }
}

/**
 * 筛选菜单路径。
 *
 * @param routes - 路由配置列表
 * @param allRoutes - 完整路由列表
 * @returns 类型为 `AppRouteRecordRaw[]` 的结果
 * @since 1.0.0
 */
export const filterMenusPath = (
  routes: AppRouteRecordRaw[],
  allRoutes: AppRouteRecordRaw[]
): AppRouteRecordRaw[] => {
  const res: AppRouteRecordRaw[] = []
  for (const v of routes) {
    let data: Nullable<AppRouteRecordRaw> = null
    const meta = (v.meta ?? {}) as RouteMeta
    if (!meta.hidden || meta.canTo) {
      const allParentPath = getAllParentPath<AppRouteRecordRaw>(allRoutes, v.path)

      const fullPath = isUrl(v.path) ? v.path : allParentPath.join('/')

      data = cloneDeep(v)
      data.path = fullPath
      if (v.children && data) {
        data.children = filterMenusPath(v.children, allRoutes)
      }

      if (data) {
        res.push(data)
      }

      if (allParentPath.length && Reflect.has(tabPathMap, allParentPath[0])) {
        tabPathMap[allParentPath[0]].push(fullPath)
      }
    }
  }

  return res
}
