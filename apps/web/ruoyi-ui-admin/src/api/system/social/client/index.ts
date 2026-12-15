import request from '@/config/axios'

/**
 * 第三方应用数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SocialClientVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 社交类型。
   *
   * @since 1.0.0
   */
  socialType: number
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
   * 客户端密钥。
   *
   * @since 1.0.0
   */
  clientSecret: string
  /**
   * 应用代理编号。
   *
   * @since 1.0.0
   */
  agentId: string
  /**
   * publicKey 公钥。
   *
   * @since 1.0.0
   */
  publicKey: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
}

/**
 * 查询社交客户端列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getSocialClientPage = async (params) => {
  return await request.get({ url: `/system/social-client/page`, params })
}

/**
 * 查询社交客户端详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回社交客户端详情
 * @since 1.0.0
 */
export const getSocialClient = async (id: EntityId) => {
  return await request.get({ url: `/system/social-client/get?id=` + id })
}

/**
 * 新增社交客户端。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createSocialClient = async (data: SocialClientVO) => {
  return await request.post({ url: `/system/social-client/create`, data })
}

/**
 * 修改社交客户端。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateSocialClient = async (data: SocialClientVO) => {
  return await request.put({ url: `/system/social-client/update`, data })
}

/**
 * 删除社交客户端。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteSocialClient = async (id: EntityId) => {
  return await request.delete({ url: `/system/social-client/delete?id=` + id })
}
