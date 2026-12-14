import request from '@/config/axios'

/**
 * 接口异常日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ApiErrorLogVO {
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
   * 异常时间。
   *
   * @since 1.0.0
   */
  exceptionTime: Date
  /**
   * 异常名。
   *
   * @since 1.0.0
   */
  exceptionName: string
  /**
   * 异常导致的消息。
   *
   * @since 1.0.0
   */
  exceptionMessage: string
  /**
   * 异常导致的根消息。
   *
   * @since 1.0.0
   */
  exceptionRootCauseMessage: string
  /**
   * 异常调用堆栈。
   *
   * @since 1.0.0
   */
  exceptionStackTrace: string
  /**
   * 异常发生的类全名。
   *
   * @since 1.0.0
   */
  exceptionClassName: string
  /**
   * 异常发生的类文件。
   *
   * @since 1.0.0
   */
  exceptionFileName: string
  /**
   * 异常发生的方法名。
   *
   * @since 1.0.0
   */
  exceptionMethodName: string
  /**
   * 异常发生的方法所在行。
   *
   * @since 1.0.0
   */
  exceptionLineNumber: number
  /**
   * 处理用户编号。
   *
   * @since 1.0.0
   */
  processUserId: EntityId
  /**
   * 处理状态。
   *
   * @since 1.0.0
   */
  processStatus: number
  /**
   * 处理时间。
   *
   * @since 1.0.0
   */
  processTime: Date
  /**
   * 结果码。
   *
   * @since 1.0.0
   */
  resultCode: number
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
export const getApiErrorLogPage = (params: PageParam) => {
  return request.get({ url: '/infra/api-error-log/page', params })
}

/**
 * 更新 API 错误日志的处理状态。
 *
 * @param id - 目标记录编号
 * @param processStatus - 处理状态
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const updateApiErrorLogPage = (id: EntityId, processStatus: number) => {
  return request.put({
    url: '/infra/api-error-log/update-status?id=' + id + '&processStatus=' + processStatus
  })
}

/**
 * 导出API 访问日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportApiErrorLog = (params) => {
  return request.download({
    url: '/infra/api-error-log/export-excel',
    params
  })
}
