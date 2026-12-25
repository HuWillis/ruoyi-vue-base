import request from '@/config/axios'

/**
 * 部门数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DeptVO {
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
   * 上级节点编号。
   *
   * @since 1.0.0
   */
  parentId: EntityId
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort: number
  /**
   * 负责人用户编号。
   *
   * @since 1.0.0
   */
  leaderUserId: EntityId
  /**
   * 联系电话。
   *
   * @since 1.0.0
   */
  phone: string
  /**
   * 电子邮箱。
   *
   * @since 1.0.0
   */
  email: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
  /**
   * 下级节点列表。
   *
   * @since 1.0.0
   */
  children?: DeptVO[]
}

/**
 * 部门保存字段。新增时由服务端分配编号，修改时另传原编号。
 *
 * @since 1.0.0
 */
export type DeptSaveVO = Pick<DeptVO, 'name' | 'status' | 'sort'> &
  Partial<Pick<DeptVO, 'parentId' | 'leaderUserId' | 'phone' | 'email'>>

/**
 * 查询部门（精简)列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleDeptList = (): Promise<DeptVO[]> => {
  return request.get({ url: '/system/dept/simple-list' })
}

/**
 * 查询部门列表。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getDeptList = (params: any) => {
  return request.get({ url: '/system/dept/list', params })
}

/**
 * 查询部门分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getDeptPage = async (params: PageParam) => {
  return await request.get({ url: '/system/dept/list', params })
}

/**
 * 查询部门详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回部门详情，记录不存在时返回 null
 * @since 1.0.0
 */
export const getDept = (id: EntityId) => {
  return request.get<DeptVO | null>({ url: '/system/dept/get?id=' + id })
}

/**
 * 新增部门。
 *
 * @param data - 待保存的部门信息
 * @returns 创建成功后返回新部门编号
 * @since 1.0.0
 */
export const createDept = (data: DeptSaveVO) => {
  return request.post<EntityId>({ url: '/system/dept/create', data })
}

/**
 * 修改部门。
 *
 * @param data - 原部门编号及修改后的信息
 * @returns 保存成功时返回 true
 * @since 1.0.0
 */
export const updateDept = (data: DeptSaveVO & { id: EntityId }) => {
  return request.put<boolean>({ url: '/system/dept/update', data })
}

/**
 * 删除部门。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteDept = async (id: EntityId) => {
  return await request.delete({ url: '/system/dept/delete?id=' + id })
}

/**
 * 批量删除部门。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteDeptList = async (ids: EntityId[]) => {
  return await request.delete({ url: '/system/dept/delete-list', params: { ids: ids.join(',') } })
}
