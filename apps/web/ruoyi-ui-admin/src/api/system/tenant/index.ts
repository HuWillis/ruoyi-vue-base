import request from '@/config/axios'

/**
 * 租户资料、套餐和账号限制。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TenantVO {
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
   * 联系人姓名。
   *
   * @since 1.0.0
   */
  contactName: string
  /**
   * 联系人手机号码。
   *
   * @since 1.0.0
   */
  contactMobile: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 访问域名。
   *
   * @since 1.0.0
   */
  domain: string
  /**
   * 租户套餐编号。
   *
   * @since 1.0.0
   */
  packageId: EntityId
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password: string
  /**
   * 到期时间。
   *
   * @since 1.0.0
   */
  expireTime: Date
  /**
   * 可用账号数量。
   *
   * @since 1.0.0
   */
  accountCount: number
  /**
   * 租户绑定的网站地址列表。
   *
   * @since 1.0.0
   */
  websites: string[]
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 管理端租户分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TenantPageReqVO extends PageParam {
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name?: string
  /**
   * 联系人姓名。
   *
   * @since 1.0.0
   */
  contactName?: string
  /**
   * 联系人手机号码。
   *
   * @since 1.0.0
   */
  contactMobile?: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status?: number
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime?: Date[]
}

/**
 * 租户导出请求参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TenantExportReqVO {
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name?: string
  /**
   * 联系人姓名。
   *
   * @since 1.0.0
   */
  contactName?: string
  /**
   * 联系人手机号码。
   *
   * @since 1.0.0
   */
  contactMobile?: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status?: number
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime?: Date[]
}

/**
 * 分页查询租户。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTenantPage = (params: TenantPageReqVO) => {
  return request.get({ url: '/system/tenant/page', params })
}

/**
 * 按编号查询租户资料。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getTenant = (id: EntityId) => {
  return request.get({ url: '/system/tenant/get?id=' + id })
}

/**
 * 查询租户列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getTenantList = () => {
  return request.get({ url: '/system/tenant/simple-list' })
}

/**
 * 新增租户。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createTenant = (data: TenantVO) => {
  return request.post({ url: '/system/tenant/create', data })
}

/**
 * 修改租户。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateTenant = (data: TenantVO) => {
  return request.put({ url: '/system/tenant/update', data })
}

/**
 * 删除租户。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteTenant = (id: EntityId) => {
  return request.delete({ url: '/system/tenant/delete?id=' + id })
}

/**
 * 整批校验后删除普通租户，重复编号只处理一次。
 *
 * @param ids - 待删除的租户编号
 * @returns 全部删除成功时返回 true
 * @throws 租户不存在或包含系统租户时请求被拒绝，整批保留
 * @since 1.0.0
 */
export const deleteTenantList = (ids: EntityId[]) => {
  return request.delete<boolean>({
    url: '/system/tenant/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 导出租户。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportTenant = (params: TenantExportReqVO) => {
  return request.download({ url: '/system/tenant/export-excel', params })
}

/**
 * 查询当前访问上下文的平台管理身份，实际操作权限由服务端独立校验。
 *
 * @returns 当前是否为系统租户
 * @since 1.0.0
 */
export const isPlatformTenant = (): Promise<boolean> =>
  request.get({ url: '/system/tenant/is-platform' })
