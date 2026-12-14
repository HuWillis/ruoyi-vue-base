import request from '@/config/axios'

/**
 * 操作日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type OperateLogVO = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 调用链标识。
   *
   * @since 1.0.0
   */
  traceId: string
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  userType: number
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId
  /**
   * 用户名。
   *
   * @since 1.0.0
   */
  userName: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: string
  /**
   * 操作名。
   *
   * @since 1.0.0
   */
  subType: string
  /**
   * 业务记录编号。
   *
   * @since 1.0.0
   */
  bizId: EntityId
  /**
   * 操作标识。
   *
   * @since 1.0.0
   */
  action: string
  /**
   * 拓展字段。
   *
   * @since 1.0.0
   */
  extra: string
  /**
   * 请求方法名。
   *
   * @since 1.0.0
   */
  requestMethod: string
  /**
   * 请求地址。
   *
   * @since 1.0.0
   */
  requestUrl: string
  /**
   * 用户IP地址。
   *
   * @since 1.0.0
   */
  userIp: string
  /**
   * 用户代理信息。
   *
   * @since 1.0.0
   */
  userAgent: string
  /**
   * 创建人。
   *
   * @since 1.0.0
   */
  creator: string
  /**
   * 创建人姓名。
   *
   * @since 1.0.0
   */
  creatorName: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询操作日志列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getOperateLogPage = (params: PageParam) => {
  return request.get({ url: '/system/operate-log/page', params })
}
/**
 * 导出操作日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportOperateLog = (params: any) => {
  return request.download({ url: '/system/operate-log/export-excel', params })
}
