import request from '@/config/axios'

/**
 * 租户套餐数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TenantPackageVO {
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
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 备注信息。
   *
   * @since 1.0.0
   */
  remark: string
  /**
   * 创建人。
   *
   * @since 1.0.0
   */
  creator: string
  /**
   * 最后更新人。
   *
   * @since 1.0.0
   */
  updater: string
  /**
   * 最后更新时间。
   *
   * @since 1.0.0
   */
  updateTime: string
  /**
   * 菜单编号集合。
   *
   * @since 1.0.0
   */
  menuIds: EntityId[]
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询租户套餐列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTenantPackagePage = (params: PageParam) => {
  return request.get({ url: '/system/tenant-package/page', params })
}

/**
 * 获得租户。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回租户
 * @since 1.0.0
 */
export const getTenantPackage = (id: EntityId) => {
  return request.get({ url: '/system/tenant-package/get?id=' + id })
}

/**
 * 新增租户套餐。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createTenantPackage = (data: TenantPackageVO) => {
  return request.post({ url: '/system/tenant-package/create', data })
}

/**
 * 修改租户套餐。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateTenantPackage = (data: TenantPackageVO) => {
  return request.put({ url: '/system/tenant-package/update', data })
}

/**
 * 删除租户套餐。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteTenantPackage = (id: EntityId) => {
  return request.delete({ url: '/system/tenant-package/delete?id=' + id })
}

/**
 * 批量删除租户套餐。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteTenantPackageList = (ids: EntityId[]) => {
  return request.delete({
    url: '/system/tenant-package/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 获取租户套餐精简信息列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getTenantPackageList = () => {
  return request.get({ url: '/system/tenant-package/simple-list' })
}
