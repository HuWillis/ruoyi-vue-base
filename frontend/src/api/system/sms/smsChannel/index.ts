import request from '@/config/axios'

/**
 * 短信渠道数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsChannelVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 签名内容。
   *
   * @since 1.0.0
   */
  signature: string
  /**
   * 备注信息。
   *
   * @since 1.0.0
   */
  remark: string
  /**
   * 短信 API 的账号。
   *
   * @since 1.0.0
   */
  apiKey: string
  /**
   * 短信 API 的密钥。
   *
   * @since 1.0.0
   */
  apiSecret: string
  /**
   * 短信发送回调 URL。
   *
   * @since 1.0.0
   */
  callbackUrl: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询短信渠道列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getSmsChannelPage = (params: PageParam) => {
  return request.get({ url: '/system/sms-channel/page', params })
}

/**
 * 获得短信渠道精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export function getSimpleSmsChannelList() {
  return request.get({ url: '/system/sms-channel/simple-list' })
}

/**
 * 查询短信渠道详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回短信渠道详情
 * @since 1.0.0
 */
export const getSmsChannel = (id: EntityId) => {
  return request.get({ url: '/system/sms-channel/get?id=' + id })
}

/**
 * 新增短信渠道。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createSmsChannel = (data: SmsChannelVO) => {
  return request.post({ url: '/system/sms-channel/create', data })
}

/**
 * 修改短信渠道。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateSmsChannel = (data: SmsChannelVO) => {
  return request.put({ url: '/system/sms-channel/update', data })
}

/**
 * 删除短信渠道。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteSmsChannel = (id: EntityId) => {
  return request.delete({ url: '/system/sms-channel/delete?id=' + id })
}

/**
 * 批量删除短信渠道。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteSmsChannelList = (ids: EntityId[]) => {
  return request.delete({ url: '/system/sms-channel/delete-list', params: { ids: ids.join(',') } })
}
