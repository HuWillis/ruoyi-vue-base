import { defineStore } from 'pinia'
import { store } from '@/store'
import { cloneDeep } from 'lodash-es'
import remainingRouter from '@/router/modules/remaining'
import { flatMultiLevelRoutes, generateRoute } from '@/utils/routerHelper'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'

const { wsCache } = useCache()

/**
 * 权限状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface PermissionState {
  /**
   * 已注册的页面路由。
   *
   * @since 1.0.0
   */
  routers: AppRouteRecordRaw[]
  /**
   * 按访问权限追加的路由。
   *
   * @since 1.0.0
   */
  addRouters: AppRouteRecordRaw[]
  /**
   * 顶部菜单对应的路由。
   *
   * @since 1.0.0
   */
  menuTabRouters: AppRouteRecordRaw[]
  /**
   * 菜单根节点路径。
   *
   * @since 1.0.0
   */
  menuRootPath: string
}

export const usePermissionStore = defineStore('permission', {
  /**
   * 生成状态仓库的初始值。
   *
   * @returns 当前模块的初始状态
   * @since 1.0.0
   */
  state: (): PermissionState => ({
    routers: [],
    addRouters: [],
    menuTabRouters: [],
    menuRootPath: ''
  }),
  getters: {
    /**
     * 读取 Routers 信息。
     *
     * @returns  Routers 信息
     * @since 1.0.0
     */
    getRouters(): AppRouteRecordRaw[] {
      return this.routers
    },
    /**
     * 读取 AddRouters 信息。
     *
     * @returns  AddRouters 信息
     * @since 1.0.0
     */
    getAddRouters(): AppRouteRecordRaw[] {
      return flatMultiLevelRoutes(cloneDeep(this.addRouters))
    },
    /**
     * 读取 MenuTabRouters 信息。
     *
     * @returns  MenuTabRouters 信息
     * @since 1.0.0
     */
    getMenuTabRouters(): AppRouteRecordRaw[] {
      return this.menuTabRouters
    },
    /**
     * 获取菜单根节点路径。
     *
     * @returns 处理后的文本
     * @since 1.0.0
     */
    getMenuRootPath(): string {
      return this.menuRootPath
    }
  },
  actions: {
    /**
     * 生成失败（如菜单数据异常导致 generateRoute 抛错）时返回的 Promise 拒绝，且不修改 addRouters、routers。
     *
     * @since 1.0.0
     */
    async generateRoutes(): Promise<void> {
      // 获得菜单列表，它在登录的时候，setUserInfoAction 方法中已经进行获取
      let res: AppCustomRouteRecordRaw[] = []
      const roleRouters = wsCache.get(CACHE_KEY.ROLE_ROUTERS)
      if (roleRouters) {
        res = roleRouters as AppCustomRouteRecordRaw[]
      }
      const routerMap: AppRouteRecordRaw[] = generateRoute(res)
      // 动态路由，404一定要放到最后面
      // preschooler：vue-router@4以后已支持静态404路由，此处可不再追加
      const addRouters = routerMap.concat([
        {
          path: '/:path(.*)*',
          /**
           * 按需加载路由对应的页面组件。
           *
           * @returns 异步加载的页面组件
           * @since 1.0.0
           */
          component: () => import('@/views/Error/404.vue'),
          name: '404Page',
          meta: {
            hidden: true,
            breadcrumb: false
          }
        }
      ])
      // 渲染菜单的所有路由
      const routers = cloneDeep(remainingRouter).concat(routerMap)
      // 全部生成成功后再一起写入
      this.addRouters = addRouters
      this.routers = routers
    },
    /**
     * 更新 MenuTabRouters 配置。
     *
     * @param routers - 已注册的页面路由
     * @since 1.0.0
     */
    setMenuTabRouters(routers: AppRouteRecordRaw[]): void {
      this.menuTabRouters = routers
    },
    /**
     * 设置菜单根节点路径。
     *
     * @param path - 访问路径
     * @since 1.0.0
     */
    setMenuRootPath(path: string): void {
      this.menuRootPath = path
    }
  },
  persist: false
})

/**
 * 提供 PermissionStoreWithOut 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const usePermissionStoreWithOut = () => {
  return usePermissionStore(store)
}
