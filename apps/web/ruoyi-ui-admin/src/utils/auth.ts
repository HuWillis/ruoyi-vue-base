import { useCache, CACHE_KEY } from '@/hooks/web/useCache'
import { TokenType } from '@/api/login/types'

const { wsCache } = useCache()

const AccessTokenKey = 'ACCESS_TOKEN'
const RefreshTokenKey = 'REFRESH_TOKEN'

/**
 * 读取访问令牌。
 *
 * @returns token
 * @since 1.0.0
 */
export const getAccessToken = () => {
  // 此处与TokenKey相同，此写法解决初始化时Cookies中不存在TokenKey报错
  const accessToken = wsCache.get(AccessTokenKey)
  return accessToken ? accessToken : wsCache.get('ACCESS_TOKEN')
}

/**
 * 刷新访问令牌。
 *
 * @returns 刷新访问令牌
 * @since 1.0.0
 */
export const getRefreshToken = () => {
  return wsCache.get(RefreshTokenKey)
}

/**
 * 保存认证令牌。
 *
 * @param token - 登录令牌
 * @since 1.0.0
 */
export const setToken = (token: TokenType) => {
  wsCache.set(RefreshTokenKey, token.refreshToken)
  wsCache.set(AccessTokenKey, token.accessToken)
}

/**
 * 清理本地认证令牌。
 *
 * @since 1.0.0
 */
export const removeToken = () => {
  wsCache.delete(AccessTokenKey)
  wsCache.delete(RefreshTokenKey)
}

/**
 * 格式化token（jwt格式）
 *
 * @param token - 登录令牌
 * @returns 处理后的文本
 * @since 1.0.0
 */
export const formatToken = (token: string): string => {
  return 'Bearer ' + token
}
// ========== 账号相关 ==========

/**
 * 获取当前登录用户编号。
 *
 * @returns 当前登录用户编号
 * @since 1.0.0
 */
export const getCurrentUserId = (): EntityId => {
  const user = wsCache.get(CACHE_KEY.USER)?.user
  return user?.id || 0
}

/**
 * 记住我：只缓存租户名、账号，不缓存密码。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type LoginFormType = {
  /**
   * 租户名称。
   *
   * @since 1.0.0
   */
  tenantName: string
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 是否启用 rememberMe。
   *
   * @since 1.0.0
   */
  rememberMe: boolean
}

const LOGIN_FORM_EXPIRE_SECONDS = 30 * 24 * 60 * 60

/**
 * 白名单挑选可缓存的字段，忽略 password、captchaVerification 等其它字段。
 *
 * @param loginForm - 登录表单
 * @returns 类型为 `LoginFormType` 的结果
 * @since 1.0.0
 */
const pickLoginForm = (loginForm: Partial<LoginFormType>): LoginFormType => {
  return {
    tenantName: loginForm.tenantName ?? '',
    username: loginForm.username ?? '',
    rememberMe: !!loginForm.rememberMe
  }
}

/**
 * 获得登录表单缓存的剩余有效秒数；无法解析时，按完整有效期处理。
 *
 * @returns 登录表单缓存的剩余有效秒数；无法解析时，按完整有效期处理
 * @since 1.0.0
 */
const getLoginFormExpireSeconds = (): number => {
  try {
    const expireTime = JSON.parse(localStorage.getItem(CACHE_KEY.LoginForm) || '{}').e
    if (typeof expireTime === 'number') {
      return Math.floor((expireTime - Date.now()) / 1000)
    }
  } catch {}
  return LOGIN_FORM_EXPIRE_SECONDS
}

/**
 * 获取登录表单。
 *
 * @returns 登录表单
 * @since 1.0.0
 */
export const getLoginForm = (): LoginFormType | undefined => {
  const cache = wsCache.get(CACHE_KEY.LoginForm)
  if (!cache || typeof cache !== 'object') {
    return undefined
  }
  const loginForm = pickLoginForm(cache)
  // 兼容旧缓存：旧版本会缓存可还原的加密密码，这里丢弃后按原有效期重写
  if (Object.keys(cache).some((key) => !(key in loginForm))) {
    const expireSeconds = getLoginFormExpireSeconds()
    if (expireSeconds > 0) {
      wsCache.set(CACHE_KEY.LoginForm, loginForm, { exp: expireSeconds })
    } else {
      wsCache.delete(CACHE_KEY.LoginForm)
    }
  }
  return loginForm
}

/**
 * 设置登录表单。
 *
 * @param loginForm - 登录表单
 * @since 1.0.0
 */
export const setLoginForm = (loginForm: LoginFormType) => {
  wsCache.set(CACHE_KEY.LoginForm, pickLoginForm(loginForm), { exp: LOGIN_FORM_EXPIRE_SECONDS })
}

/**
 * 移除登录表单。
 *
 * @since 1.0.0
 */
export const removeLoginForm = () => {
  wsCache.delete(CACHE_KEY.LoginForm)
}

// ========== 租户相关 ==========

/**
 * 读取当前租户编号。
 *
 * @returns 当前租户编号
 * @since 1.0.0
 */
export const getTenantId = () => {
  return import.meta.env.VITE_APP_TENANT_ENABLE === 'true'
    ? wsCache.get(CACHE_KEY.TenantId)
    : undefined
}

/**
 * 设置租户编号。
 *
 * @param tenantId - 租户编号
 * @since 1.0.0
 */
export const setTenantId = (tenantId: EntityId) => {
  wsCache.set(CACHE_KEY.TenantId, tenantId)
}

/**
 * 获取访问租户编号。
 *
 * @returns 访问租户编号
 * @since 1.0.0
 */
export const getVisitTenantId = () => {
  return import.meta.env.VITE_APP_TENANT_ENABLE === 'true'
    ? wsCache.get(CACHE_KEY.VisitTenantId)
    : undefined
}

/**
 * 设置访问租户编号。
 *
 * @param visitTenantId - 访问的租户编号，清空时移除代访身份
 * @since 1.0.0
 */
export const setVisitTenantId = (visitTenantId?: EntityId) => {
  if (visitTenantId == null) {
    wsCache.delete(CACHE_KEY.VisitTenantId)
  } else {
    wsCache.set(CACHE_KEY.VisitTenantId, visitTenantId)
  }
}

/**
 * 同一次读取的登录租户与代访租户。字典管理页保留 scope，发送及重试时校验草稿归属。
 *
 * @returns 请求使用的两个租户编号及仅供本地比较的标识
 * @since 1.0.0
 */
export const getTenantContext = () => {
  const tenantId = getTenantId()
  const visitTenantId = getVisitTenantId()
  return { tenantId, visitTenantId, scope: [tenantId, visitTenantId].join('/') }
}
