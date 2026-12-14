import request from '@/config/axios'

/**
 * 公告数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NoticeVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId | undefined
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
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
  /**
   * 备注信息。
   *
   * @since 1.0.0
   */
  remark: string
  /**
   * 创建人。
   *
   * @since 1.0.0
   */
  creator: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询公告列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getNoticePage = (params: PageParam) => {
  return request.get({ url: '/system/notice/page', params })
}

/**
 * 查询公告详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回公告详情
 * @since 1.0.0
 */
export const getNotice = (id: EntityId) => {
  return request.get({ url: '/system/notice/get?id=' + id })
}

/**
 * 新增公告。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createNotice = (data: NoticeVO) => {
  return request.post({ url: '/system/notice/create', data })
}

/**
 * 修改公告。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateNotice = (data: NoticeVO) => {
  return request.put({ url: '/system/notice/update', data })
}

/**
 * 删除公告。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteNotice = (id: EntityId) => {
  return request.delete({ url: '/system/notice/delete?id=' + id })
}

/**
 * 批量删除公告。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteNoticeList = (ids: EntityId[]) => {
  return request.delete({ url: '/system/notice/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 推送公告，transport 为推送方式：WEBSOCKET、SSE。
 *
 * @param id - 目标记录编号
 * @param transport - 消息传输方式
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const pushNotice = (id: EntityId, transport: 'WEBSOCKET' | 'SSE' = 'WEBSOCKET') => {
  return request.post({ url: '/system/notice/push?id=' + id + '&transport=' + transport })
}
