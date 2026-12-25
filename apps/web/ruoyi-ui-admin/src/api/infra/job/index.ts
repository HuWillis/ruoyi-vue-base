import request from '@/config/axios'

/**
 * 定时任务数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface JobVO {
  /**
   * 调度范围，1 为平台，2 为逐租户，3 为所属租户。
   *
   * @since 1.0.0
   */
  jobType: number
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
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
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
   * 重试次数。
   *
   * @since 1.0.0
   */
  retryCount: number
  /**
   * 重试间隔。
   *
   * @since 1.0.0
   */
  retryInterval: number
  /**
   * 监控超时时间。
   *
   * @since 1.0.0
   */
  monitorTimeout: number
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 任务列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getJobPage = (params: PageParam) => {
  return request.get({ url: '/infra/job/page', params })
}

/**
 * 任务详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getJob = (id: EntityId) => {
  return request.get({ url: '/infra/job/get?id=' + id })
}

/**
 * 新增任务。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createJob = (data: JobVO) => {
  return request.post({ url: '/infra/job/create', data })
}

/**
 * 修改定时任务调度。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateJob = (data: JobVO) => {
  return request.put({ url: '/infra/job/update', data })
}

/**
 * 删除定时任务调度。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteJob = (id: EntityId) => {
  return request.delete({ url: '/infra/job/delete?id=' + id })
}

/**
 * 批量删除当前租户的定时任务及其调度。
 *
 * @param ids - 任务编号，忽略未命中的编号，重复编号只处理一次
 * @returns 服务端处理成功时返回 true，包括未命中任何任务的情况
 * @throws 调度移除失败时请求被拒绝，重试前需核对调度状态
 * @since 1.0.0
 */
export const deleteJobList = (ids: EntityId[]) => {
  return request.delete<boolean>({ url: '/infra/job/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出定时任务调度。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportJob = (params) => {
  return request.download({ url: '/infra/job/export-excel', params })
}

/**
 * 任务状态修改。
 *
 * @param id - 目标记录编号
 * @param status - 当前状态
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateJobStatus = (id: EntityId, status: number) => {
  const params = {
    id,
    status
  }
  return request.put({ url: '/infra/job/update-status', params })
}

/**
 * 定时任务立即执行一次。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const runJob = (id: EntityId) => {
  return request.put({ url: '/infra/job/trigger?id=' + id })
}

/**
 * 获得定时任务的下 n 次执行时间。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回定时任务的下 n 次执行时间
 * @since 1.0.0
 */
export const getJobNextTimes = (id: EntityId) => {
  return request.get({ url: '/infra/job/get_next_times?id=' + id })
}

/**
 * 同步定时任务到 Quartz。
 *
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const syncJob = () => {
  return request.post({ url: '/infra/job/sync' })
}

/**
 * 获取普通租户允许执行的处理器。
 *
 * @returns 已登记的处理器名称
 * @since 1.0.0
 */
export const getTenantHandlers = (): Promise<string[]> =>
  request.get({ url: '/infra/job/tenant-handlers' })
