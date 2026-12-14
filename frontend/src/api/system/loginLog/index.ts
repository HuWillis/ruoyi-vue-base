import request from '@/config/axios'

/**
 * 登录日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface LoginLogVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 日志类型。
   *
   * @since 1.0.0
   */
  logType: number
  /**
   * 调用链标识。
   *
   * @since 1.0.0
   */
  traceId: number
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
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 处理结果。
   *
   * @since 1.0.0
   */
  result: number
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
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
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询登录日志列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getLoginLogPage = (params: PageParam) => {
  return request.get({ url: '/system/login-log/page', params })
}

/**
 * 导出登录日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportLoginLog = (params) => {
  return request.download({ url: '/system/login-log/export-excel', params })
}
