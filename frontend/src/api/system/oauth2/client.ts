import request from '@/config/axios'

/**
 * OAuth2客户端数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface OAuth2ClientVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 客户端标识。
   *
   * @since 1.0.0
   */
  clientId: string
  /**
   * 密钥。
   *
   * @since 1.0.0
   */
  secret: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 应用图标。
   *
   * @since 1.0.0
   */
  logo: string
  /**
   * 说明文字。
   *
   * @since 1.0.0
   */
  description: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 访问令牌的有效期。
   *
   * @since 1.0.0
   */
  accessTokenValiditySeconds: number
  /**
   * 刷新令牌的有效期。
   *
   * @since 1.0.0
   */
  refreshTokenValiditySeconds: number
  /**
   * 可重定向的 URI 地址。
   *
   * @since 1.0.0
   */
  redirectUris: string[]
  /**
   * 自动审批。
   *
   * @since 1.0.0
   */
  autoApprove: boolean
  /**
   * 客户端允许使用的授权方式。
   *
   * @since 1.0.0
   */
  authorizedGrantTypes: string[]
  /**
   * 授权范围列表。
   *
   * @since 1.0.0
   */
  scopes: string[]
  /**
   * 权限。
   *
   * @since 1.0.0
   */
  authorities: string[]
  /**
   * 资源。
   *
   * @since 1.0.0
   */
  resourceIds: string[]
  /**
   * 附加信息。
   *
   * @since 1.0.0
   */
  additionalInformation: string
  /**
   * 是否启用 AdditionalInformationJson 状态。
   *
   * @since 1.0.0
   */
  isAdditionalInformationJson: boolean
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询 OAuth2 客户端的列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getOAuth2ClientPage = (params: PageParam) => {
  return request.get({ url: '/system/oauth2-client/page', params })
}

/**
 * 查询 OAuth2 客户端的详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回 OAuth2 客户端的详情
 * @since 1.0.0
 */
export const getOAuth2Client = (id: EntityId) => {
  return request.get({ url: '/system/oauth2-client/get?id=' + id })
}

/**
 * 新增 OAuth2 客户端。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createOAuth2Client = (data: OAuth2ClientVO) => {
  return request.post({ url: '/system/oauth2-client/create', data })
}

/**
 * 修改 OAuth2 客户端。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateOAuth2Client = (data: OAuth2ClientVO) => {
  return request.put({ url: '/system/oauth2-client/update', data })
}

/**
 * 删除 OAuth2。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteOAuth2Client = (id: EntityId) => {
  return request.delete({ url: '/system/oauth2-client/delete?id=' + id })
}

/**
 * 批量删除 OAuth2 客户端。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteOAuth2ClientList = (ids: EntityId[]) => {
  return request.delete({
    url: '/system/oauth2-client/delete-list',
    params: { ids: ids.join(',') }
  })
}
