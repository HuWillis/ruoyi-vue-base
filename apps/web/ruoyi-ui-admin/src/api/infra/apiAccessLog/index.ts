import request from '@/config/axios'

/**
 * 接口访问日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ApiAccessLogVO {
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
   * 应用名。
   *
   * @since 1.0.0
   */
  applicationName: string
  /**
   * 请求方法名。
   *
   * @since 1.0.0
   */
  requestMethod: string
  /**
   * 请求参数。
   *
   * @since 1.0.0
   */
  requestParams: string
  /**
   * 响应结果。
   *
   * @since 1.0.0
   */
  responseBody: string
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
   * 操作模块。
   *
   * @since 1.0.0
   */
  operateModule: string
  /**
   * 操作名。
   *
   * @since 1.0.0
   */
  operateName: string
  /**
   * 操作分类。
   *
   * @since 1.0.0
   */
  operateType: number
  /**
   * 起始时间。
   *
   * @since 1.0.0
   */
  beginTime: Date
  /**
   * 结束时间。
   *
   * @since 1.0.0
   */
  endTime: Date
  /**
   * 执行时长。
   *
   * @since 1.0.0
   */
  duration: number
  /**
   * 结果码。
   *
   * @since 1.0.0
   */
  resultCode: number
  /**
   * 结果提示。
   *
   * @since 1.0.0
   */
  resultMsg: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询列表API 访问日志。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getApiAccessLogPage = (params: PageParam) => {
  return request.get({ url: '/infra/api-access-log/page', params })
}

/**
 * 导出API 访问日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportApiAccessLog = (params) => {
  return request.download({ url: '/infra/api-access-log/export-excel', params })
}
