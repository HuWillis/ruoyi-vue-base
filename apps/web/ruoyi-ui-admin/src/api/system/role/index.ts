import request from '@/config/axios'

/**
 * 角色数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface RoleVO {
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
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort: number
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
  /**
   * 数据范围。
   *
   * @since 1.0.0
   */
  dataScope: number
  /**
   * 数据范围(指定部门数组)
   *
   * @since 1.0.0
   */
  dataScopeDeptIds: EntityId[]
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询角色列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getRolePage = async (params: PageParam) => {
  return await request.get({ url: '/system/role/page', params })
}

/**
 * 查询角色（精简)列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleRoleList = async (): Promise<RoleVO[]> => {
  return await request.get({ url: '/system/role/simple-list' })
}

/**
 * 查询角色详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回角色详情
 * @since 1.0.0
 */
export const getRole = async (id: EntityId) => {
  return await request.get({ url: '/system/role/get?id=' + id })
}

/**
 * 新增角色。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createRole = async (data: RoleVO) => {
  return await request.post({ url: '/system/role/create', data })
}

/**
 * 修改角色。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateRole = async (data: RoleVO) => {
  return await request.put({ url: '/system/role/update', data })
}

/**
 * 删除角色。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteRole = async (id: EntityId) => {
  return await request.delete({ url: '/system/role/delete?id=' + id })
}

/**
 * 批量删除角色。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteRoleList = async (ids: EntityId[]) => {
  return await request.delete({ url: '/system/role/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出角色。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportRole = (params: any) => {
  return request.download({
    url: '/system/role/export-excel',
    params
  })
}
