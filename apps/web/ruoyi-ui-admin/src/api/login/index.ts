import request from '@/config/axios'
import type { RegisterVO, TokenType, UserLoginVO } from './types'

/**
 * 扫码登录进度的可选状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum AuthQrcodeStatusEnum {
  /**
   * 等待用户扫码确认。
   *
   * @since 1.0.0
   */
  WAITING = 0,
  /**
   * 用户已确认登录。
   *
   * @since 1.0.0
   */
  CONFIRMED = 1
}

/**
 * 申请登录二维码后返回的凭证。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface AuthQrcodeCreateRespVO {
  /**
   * 二维码编号。
   *
   * @since 1.0.0
   */
  qrcodeId: string
  /**
   * 仅由创建二维码的页面保存的领取凭证。
   *
   * @since 1.0.0
   */
  secret: string
  /**
   * 二维码展示内容，不含领取凭证。
   *
   * @since 1.0.0
   */
  qrContent: string
  /**
   * 有效期，单位为秒。
   *
   * @since 1.0.0
   */
  expiresIn: number
}

/**
 * 扫码登录轮询结果。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface AuthQrcodePollRespVO {
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: AuthQrcodeStatusEnum
  /**
   * 确认登录后返回的令牌信息，等待扫码时为空。
   *
   * @since 1.0.0
   */
  login?: TokenType
}

/**
 * 短信验证码数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsCodeVO {
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
  /**
   * 使用场景。
   *
   * @since 1.0.0
   */
  scene: number
}

/**
 * 短信登录数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsLoginVO {
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
}

/**
 * 提交登录凭证并获取认证结果。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const login = (data: UserLoginVO) => {
  return request.post({
    url: '/system/auth/login',
    data,
    headers: {
      isEncrypt: false
    }
  })
}

/**
 * 沿用登录页已选择的租户，不携带旧登录态。
 *
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createQrcode = () => {
  return request.post<AuthQrcodeCreateRespVO>({
    url: '/system/auth/create-qrcode',
    headers: { isToken: false }
  })
}

/**
 * 向后端提交 pollQrcode 请求。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const pollQrcode = (data: {
  /**
   * 二维码编号。
   *
   * @since 1.0.0
   */
  qrcodeId: string
  /**
   * 仅由创建二维码的页面保存的领取凭证。
   *
   * @since 1.0.0
   */
  secret: string
}) => {
  return request.post<AuthQrcodePollRespVO>({
    url: '/system/auth/qrcode-login',
    data,
    headers: { isToken: false }
  })
}

/**
 * 注册。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const register = (data: RegisterVO) => {
  return request.post({ url: '/system/auth/register', data })
}

/**
 * 使用租户名，获得租户编号。
 *
 * @param name - 名称
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getTenantIdByName = (name: string) => {
  return request.get({ url: '/system/tenant/get-id-by-name?name=' + name })
}

/**
 * 使用租户域名，获得租户信息。
 *
 * @param website - 网站地址
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getTenantByWebsite = (website: string) => {
  return request.get({ url: '/system/tenant/get-by-website?website=' + website })
}

/**
 * 结束登录并返回登录页。
 *
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const loginOut = () => {
  return request.post({ url: '/system/auth/logout' })
}

/**
 * 获取当前用户信息。
 *
 * @returns 请求成功后返回当前用户信息
 * @since 1.0.0
 */
export const getInfo = () => {
  return request.get({
    url: '/system/auth/get-permission-info',
    headers: {
      isVisitTenant: false
    }
  })
}

/**
 * 获取登录验证码。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const sendSmsCode = (data: SmsCodeVO) => {
  return request.post({ url: '/system/auth/send-sms-code', data })
}

/**
 * 短信验证码登录。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const smsLogin = (data: SmsLoginVO) => {
  return request.post({ url: '/system/auth/sms-login', data })
}

/**
 * 社交快捷登录，使用 code 授权码。
 *
 * @param type - 类型标识
 * @param code - 编码
 * @param state - 当前状态
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export function socialLogin(type: string, code: string, state: string) {
  return request.post({
    url: '/system/auth/social-login',
    data: {
      type,
      code,
      state
    }
  })
}

/**
 * 社交授权的跳转。
 *
 * @param type - 类型标识
 * @param redirectUri - 授权后跳转地址
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const socialAuthRedirect = (type: number, redirectUri: string) => {
  return request.get({
    url: '/system/auth/social-auth-redirect?type=' + type + '&redirectUri=' + redirectUri
  })
}
/**
 * 获取验证图片以及 token。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回验证图片以及 token
 * @since 1.0.0
 */
export const getCode = (data: any) => {
  return request.postOriginal({ url: 'system/captcha/get', data })
}

/**
 * 滑动或者点选验证。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const reqCheck = (data: any) => {
  return request.postOriginal({ url: 'system/captcha/check', data })
}

/**
 * 通过短信重置密码。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const smsResetPassword = (data: any) => {
  return request.post({ url: '/system/auth/reset-password', data })
}
