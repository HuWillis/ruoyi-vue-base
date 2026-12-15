import request from '@/config/axios'
import qs from 'qs'

/**
 * 站内信消息数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NotifyMessageVO {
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
   * 模板内容。
   *
   * @since 1.0.0
   */
  templateContent: string
  /**
   * 模板类型。
   *
   * @since 1.0.0
   */
  templateType: number
  /**
   * 模板参数。
   *
   * @since 1.0.0
   */
  templateParams: string
  /**
   * 是否已读。
   *
   * @since 1.0.0
   */
  readStatus: boolean
  /**
   * 阅读时间。
   *
   * @since 1.0.0
   */
  readTime: Date
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询站内信消息列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getNotifyMessagePage = async (params: PageParam) => {
  return await request.get({ url: '/system/notify-message/page', params })
}

/**
 * 获得我的站内信分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getMyNotifyMessagePage = async (params: PageParam) => {
  return await request.get({ url: '/system/notify-message/my-page', params })
}

/**
 * 批量标记已读。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateNotifyMessageRead = async (ids) => {
  return await request.put({
    url: '/system/notify-message/update-read?' + qs.stringify({ ids: ids }, { indices: false })
  })
}

/**
 * 标记所有站内信为已读。
 *
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateAllNotifyMessageRead = async () => {
  return await request.put({ url: '/system/notify-message/update-all-read' })
}

/**
 * 获取当前用户的最新站内信列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getUnreadNotifyMessageList = async () => {
  return await request.get({ url: '/system/notify-message/get-unread-list' })
}

/**
 * 获得当前用户的未读站内信数量。
 *
 * @returns 请求成功后返回当前用户的未读站内信数量
 * @since 1.0.0
 */
export const getUnreadNotifyMessageCount = async () => {
  return await request.get({ url: '/system/notify-message/get-unread-count' })
}
