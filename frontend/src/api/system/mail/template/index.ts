import request from '@/config/axios'

/**
 * 邮件模板数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MailTemplateVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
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
   * 账号编号。
   *
   * @since 1.0.0
   */
  accountId: EntityId
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title: string
  /**
   * 内容。
   *
   * @since 1.0.0
   */
  content: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
}

/**
 * 邮件发送请求参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MailSendReqVO {
  /**
   * 收件人邮箱列表。
   *
   * @since 1.0.0
   */
  toMails: string[]
  /**
   * 抄送邮箱列表。
   *
   * @since 1.0.0
   */
  ccMails?: string[]
  /**
   * 密送邮箱列表。
   *
   * @since 1.0.0
   */
  bccMails?: string[]
  /**
   * 模板编码。
   *
   * @since 1.0.0
   */
  templateCode: string
  /**
   * 模板参数。
   *
   * @since 1.0.0
   */
  templateParams: Map<String, Object>
}

/**
 * 邮件模板精简数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MailTemplateSimpleVO {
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
}

/**
 * 查询邮件模版精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleMailTemplateList = async () => {
  return await request.get({ url: '/system/mail-template/simple-list' })
}
/**
 * 查询邮件模版列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getMailTemplatePage = async (params: PageParam) => {
  return await request.get({ url: '/system/mail-template/page', params })
}

/**
 * 查询邮件模版详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回邮件模版详情
 * @since 1.0.0
 */
export const getMailTemplate = async (id: EntityId) => {
  return await request.get({ url: '/system/mail-template/get?id=' + id })
}

/**
 * 新增邮件模版。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createMailTemplate = async (data: MailTemplateVO) => {
  return await request.post({ url: '/system/mail-template/create', data })
}

/**
 * 修改邮件模版。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateMailTemplate = async (data: MailTemplateVO) => {
  return await request.put({ url: '/system/mail-template/update', data })
}

/**
 * 删除邮件模版。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteMailTemplate = async (id: EntityId) => {
  return await request.delete({ url: '/system/mail-template/delete?id=' + id })
}

/**
 * 批量删除邮件模版。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteMailTemplateList = async (ids: EntityId[]) => {
  return await request.delete({
    url: '/system/mail-template/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 发送邮件。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const sendMail = (data: MailSendReqVO) => {
  return request.post({ url: '/system/mail-template/send-mail', data })
}
