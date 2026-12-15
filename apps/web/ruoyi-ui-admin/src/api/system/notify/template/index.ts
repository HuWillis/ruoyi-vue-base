import request from '@/config/axios'

/**
 * 站内信模板数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NotifyTemplateVO {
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
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 内容。
   *
   * @since 1.0.0
   */
  content: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: number
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  params: string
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
}

/**
 * 站内信发送请求参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NotifySendReqVO {
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId | null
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
 * 站内信模板精简数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NotifyTemplateSimpleVO {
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
 * 查询站内信模板精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleNotifyTemplateList = async () => {
  return await request.get({ url: '/system/notify-template/simple-list' })
}

/**
 * 查询站内信模板列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getNotifyTemplatePage = async (params: PageParam) => {
  return await request.get({ url: '/system/notify-template/page', params })
}

/**
 * 查询站内信模板详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回站内信模板详情
 * @since 1.0.0
 */
export const getNotifyTemplate = async (id: EntityId) => {
  return await request.get({ url: '/system/notify-template/get?id=' + id })
}

/**
 * 新增站内信模板。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createNotifyTemplate = async (data: NotifyTemplateVO) => {
  return await request.post({ url: '/system/notify-template/create', data })
}

/**
 * 修改站内信模板。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateNotifyTemplate = async (data: NotifyTemplateVO) => {
  return await request.put({ url: '/system/notify-template/update', data })
}

/**
 * 删除站内信模板。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteNotifyTemplate = async (id: EntityId) => {
  return await request.delete({ url: '/system/notify-template/delete?id=' + id })
}

/**
 * 批量删除站内信模板。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteNotifyTemplateList = async (ids: EntityId[]) => {
  return await request.delete({
    url: '/system/notify-template/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 发送站内信。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const sendNotify = (data: NotifySendReqVO) => {
  return request.post({ url: '/system/notify-template/send-notify', data })
}
