import request from '@/config/axios'

/**
 * 邮件日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MailLogVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  userType: number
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
   * 账号编号。
   *
   * @since 1.0.0
   */
  accountId: EntityId
  /**
   * 发送邮箱地址。
   *
   * @since 1.0.0
   */
  fromMail: string
  /**
   * 模板编号。
   *
   * @since 1.0.0
   */
  templateId: EntityId
  /**
   * 模板编码。
   *
   * @since 1.0.0
   */
  templateCode: string
  /**
   * 模版发送人名称。
   *
   * @since 1.0.0
   */
  templateNickname: string
  /**
   * 模板标题。
   *
   * @since 1.0.0
   */
  templateTitle: string
  /**
   * 模板内容。
   *
   * @since 1.0.0
   */
  templateContent: string
  /**
   * 模板参数。
   *
   * @since 1.0.0
   */
  templateParams: string
  /**
   * 发送状态。
   *
   * @since 1.0.0
   */
  sendStatus: number
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
  /**
   * 发送时间。
   *
   * @since 1.0.0
   */
  sendTime: Date
  /**
   * 发送返回的消息 ID。
   *
   * @since 1.0.0
   */
  sendMessageId: string
  /**
   * 发送异常。
   *
   * @since 1.0.0
   */
  sendException: string
}

/**
 * 查询邮件日志列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getMailLogPage = async (params: PageParam) => {
  return await request.get({ url: '/system/mail-log/page', params })
}

/**
 * 查询邮件日志详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回邮件日志详情
 * @since 1.0.0
 */
export const getMailLog = async (id: EntityId) => {
  return await request.get({ url: '/system/mail-log/get?id=' + id })
}
