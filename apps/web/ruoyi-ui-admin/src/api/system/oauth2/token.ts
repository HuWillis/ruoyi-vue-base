import request from '@/config/axios'

/**
 * OAuth2令牌数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface OAuth2TokenVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 访问令牌。
   *
   * @since 1.0.0
   */
  accessToken: string
  /**
   * 刷新令牌。
   *
   * @since 1.0.0
   */
  refreshToken: string
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  userType: number
  /**
   * 客户端标识。
   *
   * @since 1.0.0
   */
  clientId: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
  /**
   * 过期时间。
   *
   * @since 1.0.0
   */
  expiresTime: Date
}

/**
 * 查询 token列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getAccessTokenPage = (params: PageParam) => {
  return request.get({ url: '/system/oauth2-token/page', params })
}

/**
 * 删除 token。
 *
 * @param accessToken - 访问令牌
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteAccessToken = (accessToken: string) => {
  return request.delete({ url: '/system/oauth2-token/delete?accessToken=' + accessToken })
}
