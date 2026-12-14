import type { App } from 'vue'
import type { RouteRecordRaw } from 'vue-router'
import { createRouter, createWebHistory } from 'vue-router'
import remainingRouter from './modules/remaining'
import { withBootstrapFailureGuard } from './bootstrapTarget'
import { restoreSocialRoute } from '@/utils/social'

// 使用 createWebHashHistory 时，需要先还原第三方登录回调的目标路由，详见 buildSocialRedirectUri() 说明
restoreSocialRoute()

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_BASE_PATH), // createWebHashHistory URL带#，createWebHistory URL不带#
  strict: true,
  // 首次加载失败时跳转登录页的守卫，见 bootstrapTarget.ts
  routes: withBootstrapFailureGuard(remainingRouter as RouteRecordRaw[]),
  /**
   * 确定页面切换后恢复的滚动位置。
   *
   * @returns 路由切换后的滚动位置
   * @since 1.0.0
   */
  scrollBehavior: () => {
    // 新开标签时、返回标签时，滚动条回到顶部，否则会保留上次标签的滚动位置。
    const scrollbarWrap = document.querySelector('.v-layout-content-scrollbar .el-scrollbar__wrap')
    if (scrollbarWrap) {
      // scrollbarWrap.scrollTo({ left: 0, top: 0, behavior: 'auto' })
      scrollbarWrap.scrollTop = 0
    }
    return { left: 0, top: 0 }
  }
})

// 处理动态导入失败（如重新构建后 chunk 哈希变化），自动跳转到目标页面
router.onError((error, to) => {
  // 守卫可能抛出字符串等非 Error 值，先确认 message 为字符串，避免本处理器抛错而中断后续 onError 处理器
  const message = error?.message
  if (typeof message !== 'string') return
  if (
    message.includes('Failed to fetch dynamically imported module') ||
    message.includes('Importing a module script failed')
  ) {
    // 版本切换后最多自动恢复一次，资源持续不可用时保留错误，防止刷新循环。
    const key = 'route-import-retry'
    try {
      if (sessionStorage.getItem(key) === to.fullPath) return
      sessionStorage.setItem(key, to.fullPath)
      window.location.assign(router.resolve(to.fullPath).href)
    } catch {
      // 浏览器禁用会话存储时无法限制重试次数，留给用户手动刷新。
    }
  }
})

router.afterEach((to, _from, failure) => {
  if (failure) return
  try {
    if (sessionStorage.getItem('route-import-retry') === to.fullPath) {
      sessionStorage.removeItem('route-import-retry')
    }
  } catch {
    // 会话存储被禁用时不影响正常导航。
  }
})

// 创建路由实例时注册的全部静态路由（登录、SSO、第三方登录、分享页、业务详情页等）的路由名，重置时保留
const staticRouteNames = new Set(router.getRoutes().map((route) => route.name))

/**
 * 是否为初始静态路由名：动态路由不能与之同名，否则 addRoute 会覆盖、删除静态路由。
 *
 * @param name - 名称
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
export const isStaticRouteName = (name: string | symbol): boolean => staticRouteNames.has(name)

/**
 * 重置为初始静态路由表：只移除之后动态注册的路由。
 *
 * @since 1.0.0
 */
export const resetRouter = (): void => {
  router.getRoutes().forEach((route) => {
    const { name } = route
    if (name && !staticRouteNames.has(name)) {
      router.hasRoute(name) && router.removeRoute(name)
    }
  })
}

/**
 * 更新 upRouter 配置。
 *
 * @param app - Vue应用实例
 * @since 1.0.0
 */
export const setupRouter = (app: App<Element>) => {
  app.use(router)
}

export default router
