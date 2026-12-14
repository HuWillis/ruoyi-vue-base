import request from '@/config/axios'

/**
 * 用户组数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type UserGroupVO = {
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
   * 说明文字。
   *
   * @since 1.0.0
   */
  description: string
  /**
   * 用户编号集合。
   *
   * @since 1.0.0
   */
  userIds: EntityId[]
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
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
}

/**
 * 创建用户组。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createUserGroup = async (data: UserGroupVO) => {
  return await request.post({
    url: '/bpm/user-group/create',
    data: data
  })
}

/**
 * 更新用户组。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateUserGroup = async (data: UserGroupVO) => {
  return await request.put({
    url: '/bpm/user-group/update',
    data: data
  })
}

/**
 * 删除用户组。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteUserGroup = async (id: EntityId) => {
  return await request.delete({ url: '/bpm/user-group/delete?id=' + id })
}

/**
 * 获得用户组。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回用户组
 * @since 1.0.0
 */
export const getUserGroup = async (id: EntityId) => {
  return await request.get({ url: '/bpm/user-group/get?id=' + id })
}

/**
 * 获得用户组分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getUserGroupPage = async (params) => {
  return await request.get({ url: '/bpm/user-group/page', params })
}

/**
 * 获取用户组精简信息列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getUserGroupSimpleList = async (): Promise<UserGroupVO[]> => {
  return await request.get({ url: '/bpm/user-group/simple-list' })
}
