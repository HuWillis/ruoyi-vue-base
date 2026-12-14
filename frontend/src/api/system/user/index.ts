import request from '@/config/axios'

/**
 * 用户资料与组织信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface UserVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 所属部门编号。
   *
   * @since 1.0.0
   */
  deptId: EntityId
  /**
   * 所属部门名称。
   *
   * @since 1.0.0
   */
  deptName?: string
  /**
   * 岗位编号列表。
   *
   * @since 1.0.0
   */
  postIds: string[]
  /**
   * 电子邮箱。
   *
   * @since 1.0.0
   */
  email: string
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
  /**
   * 性别。
   *
   * @since 1.0.0
   */
  sex: number
  /**
   * 头像地址。
   *
   * @since 1.0.0
   */
  avatar: string
  /**
   * 最近一次登录IP地址。
   *
   * @since 1.0.0
   */
  loginIp: string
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
   * 最近一次登录时间。
   *
   * @since 1.0.0
   */
  loginDate: Date
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询用户精简资料列表。
 *
 * @returns 用户选择器需要的精简资料列表
 * @since 1.0.0
 */
export const getSimpleUserList = (): Promise<UserVO[]> => {
  return request.get({ url: '/system/user/simple-list' })
}

/**
 * 按编号查询用户的精简资料。
 *
 * @param id - 目标记录编号
 * @returns 指定用户的精简资料
 * @since 1.0.0
 */
export const getSimpleUser = (id: number | string) => {
  return request.get<UserVO>({ url: '/system/user/get-simple', params: { id } })
}

/**
 * 按昵称模糊查询用户精简资料。
 *
 * @param nickname - 用户昵称
 * @returns 昵称符合条件的用户精简资料列表
 * @since 1.0.0
 */
export const getSimpleUserListByNickname = (nickname: string) => {
  return request.get<UserVO[]>({
    url: '/system/user/list-by-nickname',
    params: { nickname }
  })
}

/**
 * 分页查询后台用户。
 *
 * @param params - 查询条件和分页参数
 * @returns 当前页用户列表和记录总数
 * @since 1.0.0
 */
export const getUserPage = (params: PageParam) => {
  return request.get({ url: '/system/user/page', params })
}

/**
 * 按编号集合批量获取用户资料。
 *
 * @param ids - 编号集合
 * @returns 编号匹配的用户列表
 * @since 1.0.0
 */
export const getUserList = (ids: EntityId[]) => {
  return request.get({ url: '/system/user/list', params: { ids: ids.join(',') } })
}

/**
 * 按编号获取用户详情。
 *
 * @param id - 目标记录编号
 * @returns 指定用户的详情
 * @since 1.0.0
 */
export const getUser = (id: EntityId) => {
  return request.get({ url: '/system/user/get?id=' + id })
}

/**
 * 新增用户。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createUser = (data: UserVO) => {
  return request.post({ url: '/system/user/create', data })
}

/**
 * 修改用户。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateUser = (data: UserVO) => {
  return request.put({ url: '/system/user/update', data })
}

/**
 * 删除用户。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteUser = (id: EntityId) => {
  return request.delete({ url: '/system/user/delete?id=' + id })
}

/**
 * 批量删除用户。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteUserList = (ids: EntityId[]) => {
  return request.delete({ url: '/system/user/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出用户。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportUser = (params: any) => {
  return request.download({ url: '/system/user/export-excel', params })
}

/**
 * 下载用户导入模板。
 *
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const importUserTemplate = () => {
  return request.download({ url: '/system/user/get-import-template' })
}

/**
 * 用户密码重置。
 *
 * @param id - 目标记录编号
 * @param password - 用户密码
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const resetUserPassword = (id: EntityId, password: string) => {
  const data = {
    id,
    password
  }
  return request.put({ url: '/system/user/update-password', data: data })
}

/**
 * 用户状态修改。
 *
 * @param id - 目标记录编号
 * @param status - 当前状态
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateUserStatus = (id: EntityId, status: number) => {
  const data = {
    id,
    status
  }
  return request.put({ url: '/system/user/update-status', data: data })
}
