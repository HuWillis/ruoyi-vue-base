import request from '@/config/axios'

/**
 * 社交绑定，使用 code 授权码。
 *
 * @param type - 类型标识
 * @param code - 编码
 * @param state - 当前状态
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const socialBind = (type, code, state) => {
  return request.post({
    url: '/system/social-user/bind',
    data: {
      type,
      code,
      state
    }
  })
}

/**
 * 取消社交绑定。
 *
 * @param type - 类型标识
 * @param openid - 用户在当前微信应用内的标识
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const socialUnbind = (type, openid) => {
  return request.delete({
    url: '/system/social-user/unbind',
    data: {
      type,
      openid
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
export const socialAuthRedirect = (type, redirectUri) => {
  return request.get({
    url: '/system/auth/social-auth-redirect?type=' + type + '&redirectUri=' + redirectUri
  })
}
