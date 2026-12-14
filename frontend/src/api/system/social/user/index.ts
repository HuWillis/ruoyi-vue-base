import request from '@/config/axios'

/**
 * 第三方用户数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SocialUserVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
  /**
   * 用户在当前微信应用内的标识。
   *
   * @since 1.0.0
   */
  openid: string
  /**
   * 登录令牌。
   *
   * @since 1.0.0
   */
  token: string
  /**
   * 第三方登录返回的原始令牌信息。
   *
   * @since 1.0.0
   */
  rawTokenInfo: string
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 头像地址。
   *
   * @since 1.0.0
   */
  avatar: string
  /**
   * 第三方登录返回的原始用户资料。
   *
   * @since 1.0.0
   */
  rawUserInfo: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  state: string
}

/**
 * 查询社交用户列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getSocialUserPage = async (params: any) => {
  return await request.get({ url: `/system/social-user/page`, params })
}

/**
 * 查询社交用户详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回社交用户详情
 * @since 1.0.0
 */
export const getSocialUser = async (id: EntityId) => {
  return await request.get({ url: `/system/social-user/get?id=` + id })
}

/**
 * 获得绑定社交用户列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getBindSocialUserList = async () => {
  return await request.get({ url: '/system/social-user/get-bind-list' })
}
