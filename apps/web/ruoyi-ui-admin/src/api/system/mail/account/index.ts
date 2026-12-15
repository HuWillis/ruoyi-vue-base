import request from '@/config/axios'

/**
 * 邮件账号数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MailAccountVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /**
   * 邮箱。
   *
   * @since 1.0.0
   */
  mail: string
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
   * 服务主机地址。
   *
   * @since 1.0.0
   */
  host: string
  /**
   * 服务监听端口。
   *
   * @since 1.0.0
   */
  port: number
  /**
   * 是否启用SSL加密连接。
   *
   * @since 1.0.0
   */
  sslEnable: boolean
  /**
   * 是否启用 starttlsEnable。
   *
   * @since 1.0.0
   */
  starttlsEnable: boolean
  /**
   * 超时时间。
   *
   * @since 1.0.0
   */
  timeout: number
}

/**
 * 查询邮箱账号列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getMailAccountPage = async (params: PageParam) => {
  return await request.get({ url: '/system/mail-account/page', params })
}

/**
 * 查询邮箱账号详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回邮箱账号详情
 * @since 1.0.0
 */
export const getMailAccount = async (id: EntityId) => {
  return await request.get({ url: '/system/mail-account/get?id=' + id })
}

/**
 * 新增邮箱账号。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createMailAccount = async (data: MailAccountVO) => {
  return await request.post({ url: '/system/mail-account/create', data })
}

/**
 * 修改邮箱账号。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateMailAccount = async (data: MailAccountVO) => {
  return await request.put({ url: '/system/mail-account/update', data })
}

/**
 * 删除邮箱账号。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteMailAccount = async (id: EntityId) => {
  return await request.delete({ url: '/system/mail-account/delete?id=' + id })
}

/**
 * 批量删除邮箱账号。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteMailAccountList = async (ids: EntityId[]) => {
  return await request.delete({
    url: '/system/mail-account/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 获得邮箱账号精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleMailAccountList = async () => {
  return request.get({ url: '/system/mail-account/simple-list' })
}
