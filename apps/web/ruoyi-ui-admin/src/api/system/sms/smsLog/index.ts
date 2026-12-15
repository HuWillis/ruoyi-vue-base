import request from '@/config/axios'

/**
 * 短信日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsLogVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId | null
  /**
   * 渠道编号。
   *
   * @since 1.0.0
   */
  channelId: EntityId | null
  /**
   * 短信渠道编码。
   *
   * @since 1.0.0
   */
  channelCode: string
  /**
   * 模板编号。
   *
   * @since 1.0.0
   */
  templateId: EntityId | null
  /**
   * 模板编码。
   *
   * @since 1.0.0
   */
  templateCode: string
  /**
   * 模板类型。
   *
   * @since 1.0.0
   */
  templateType: number | null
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
  templateParams: Map<string, object> | null
  /**
   * 短信 API 的模板编号。
   *
   * @since 1.0.0
   */
  apiTemplateId: string
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId | null
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  userType: number | null
  /**
   * 发送状态。
   *
   * @since 1.0.0
   */
  sendStatus: number | null
  /**
   * 发送时间。
   *
   * @since 1.0.0
   */
  sendTime: Date | null
  /**
   * 短信 API 发送结果的编码。
   *
   * @since 1.0.0
   */
  apiSendCode: string
  /**
   * 短信 API 发送失败的提示。
   *
   * @since 1.0.0
   */
  apiSendMsg: string
  /**
   * 接口请求编号。
   *
   * @since 1.0.0
   */
  apiRequestId: string
  /**
   * 短信 API 发送返回的序号。
   *
   * @since 1.0.0
   */
  apiSerialNo: string
  /**
   * 接收状态。
   *
   * @since 1.0.0
   */
  receiveStatus: number | null
  /**
   * 接收时间。
   *
   * @since 1.0.0
   */
  receiveTime: Date | null
  /**
   * 接口接收编码。
   *
   * @since 1.0.0
   */
  apiReceiveCode: string
  /**
   * 供应商接口返回的消息。
   *
   * @since 1.0.0
   */
  apiReceiveMsg: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date | null
}

/**
 * 查询短信日志列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getSmsLogPage = (params: PageParam) => {
  return request.get({ url: '/system/sms-log/page', params })
}

/**
 * 导出短信日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportSmsLog = (params) => {
  return request.download({ url: '/system/sms-log/export-excel', params })
}
