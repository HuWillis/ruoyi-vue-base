import request from '@/config/axios'

/**
 * 任务日志数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface JobLogVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 任务编号。
   *
   * @since 1.0.0
   */
  jobId: EntityId
  /**
   * 处理器的名字。
   *
   * @since 1.0.0
   */
  handlerName: string
  /**
   * 处理器的参数。
   *
   * @since 1.0.0
   */
  handlerParam: string
  /**
   * Cron表达式。
   *
   * @since 1.0.0
   */
  cronExpression: string
  /**
   * 第几次执行。
   *
   * @since 1.0.0
   */
  executeIndex: string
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
  duration: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
  /**
   * 处理结果。
   *
   * @since 1.0.0
   */
  result: string
}

/**
 * 任务日志列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getJobLogPage = (params: PageParam) => {
  return request.get({ url: '/infra/job-log/page', params })
}

/**
 * 任务日志详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getJobLog = (id: EntityId) => {
  return request.get({ url: '/infra/job-log/get?id=' + id })
}

/**
 * 导出定时任务日志。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportJobLog = (params) => {
  return request.download({
    url: '/infra/job-log/export-excel',
    params
  })
}
