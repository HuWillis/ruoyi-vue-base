/**
 * 配置浏览器本地存储的方式，可直接存储对象数组。
 */

import WebStorageCache from 'web-storage-cache'

/**
 * 缓存类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type CacheType = 'localStorage' | 'sessionStorage'

export const CACHE_KEY = {
  // 用户相关
  ROLE_ROUTERS: 'roleRouters',
  USER: 'user',
  VisitTenantId: 'visitTenantId',
  // 系统设置
  IS_DARK: 'isDark',
  LANG: 'lang',
  THEME: 'theme',
  // 主题中用户显式自定义过的部分（primary / menu / header），与 THEME 一起写入
  THEME_CUSTOM_PARTS: 'themeCustomParts',
  LAYOUT: 'layout',
  CURRENT_SIZE: 'currentSize',
  FIXED_MENU: 'fixedMenu',
  // 侧栏折叠状态（仅桌面端写入）
  COLLAPSE: 'collapse',
  DICT_CACHE: 'dictCache',
  // 登录表单
  LoginForm: 'loginForm',
  TenantId: 'tenantId'
}

/**
 * 提供缓存实例。
 *
 * @param type - 类型标识
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export const useCache = (type: CacheType = 'localStorage') => {
  const wsCache: WebStorageCache = new WebStorageCache({
    storage: type
  })

  return {
    wsCache
  }
}

/**
 * 删除用户缓存。
 *
 * @since 1.0.0
 */
export const deleteUserCache = () => {
  const { wsCache } = useCache()
  wsCache.delete(CACHE_KEY.USER)
  wsCache.delete(CACHE_KEY.ROLE_ROUTERS)
  wsCache.delete(CACHE_KEY.VisitTenantId)
  // 注意，不要清理 LoginForm 登录表单
}
