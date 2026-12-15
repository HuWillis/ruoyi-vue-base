import request from '@/config/axios'

/**
 * 短信模板数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsTemplateVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: number
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 内容。
   *
   * @since 1.0.0
   */
  content: string
  /**
   * 备注信息。
   *
   * @since 1.0.0
   */
  remark: string
  /**
   * 短信 API 的模板编号。
   *
   * @since 1.0.0
   */
  apiTemplateId: string
  /**
   * 渠道编号。
   *
   * @since 1.0.0
   */
  channelId?: EntityId
  /**
   * 短信渠道编码。
   *
   * @since 1.0.0
   */
  channelCode?: string
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params?: string[]
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime?: Date
}

/**
 * 发送短信请求参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SendSmsReqVO {
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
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
 * 短信模板精简数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SmsTemplateSimpleVO {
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
 * 查询短信模板精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleSmsTemplateList = () => {
  return request.get({ url: '/system/sms-template/simple-list' })
}
/**
 * 查询短信模板列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getSmsTemplatePage = (params: PageParam) => {
  return request.get({ url: '/system/sms-template/page', params })
}

/**
 * 查询短信模板详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回短信模板详情
 * @since 1.0.0
 */
export const getSmsTemplate = (id: EntityId) => {
  return request.get({ url: '/system/sms-template/get?id=' + id })
}

/**
 * 新增短信模板。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createSmsTemplate = (data: SmsTemplateVO) => {
  return request.post({ url: '/system/sms-template/create', data })
}

/**
 * 修改短信模板。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateSmsTemplate = (data: SmsTemplateVO) => {
  return request.put({ url: '/system/sms-template/update', data })
}

/**
 * 删除短信模板。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteSmsTemplate = (id: EntityId) => {
  return request.delete({ url: '/system/sms-template/delete?id=' + id })
}

/**
 * 批量删除短信模板。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteSmsTemplateList = (ids: EntityId[]) => {
  return request.delete({ url: '/system/sms-template/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出短信模板。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportSmsTemplate = (params) => {
  return request.download({
    url: '/system/sms-template/export-excel',
    params
  })
}

/**
 * 发送短信。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const sendSms = (data: SendSmsReqVO) => {
  return request.post({ url: '/system/sms-template/send-sms', data })
}
