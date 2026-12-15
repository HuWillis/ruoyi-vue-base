import request from '@/config/axios'

/**
 * 任务状态枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum TaskStatusEnum {
  /**
   * 跳过。
   *
   * @since 1.0.0
   */
  SKIP = -2,
  /**
   * 未开始。
   *
   * @since 1.0.0
   */
  NOT_START = -1,

  /**
   * 待审批。
   *
   * @since 1.0.0
   */
  WAIT = 0,
  /**
   * 审批中。
   *
   * @since 1.0.0
   */
  RUNNING = 1,
  /**
   * 审批通过。
   *
   * @since 1.0.0
   */
  APPROVE = 2,

  /**
   * 审批不通过。
   *
   * @since 1.0.0
   */
  REJECT = 3,

  /**
   * 已取消。
   *
   * @since 1.0.0
   */
  CANCEL = 4,
  /**
   * 已退回。
   *
   * @since 1.0.0
   */
  RETURN = 5,
  /**
   * 审批通过中。
   *
   * @since 1.0.0
   */
  APPROVING = 7,
  /**
   * 已退回，等待修改：修改人重新提交后，由审批人继续审批。
   *
   * @since 1.0.0
   */
  WAIT_REVISION = 8
}

/**
 * 退回修改后，重新提交的请求。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface TaskResubmitReqVO {
  /**
   * 任务编号。
   *
   * @since 1.0.0
   */
  taskId: string
  /**
   * 退回修改的批次编号，来自审批详情。
   *
   * @since 1.0.0
   */
  revisionId: string
  /**
   * 修改的表单变量，只能包含退回目标节点可编辑的字段。
   *
   * @since 1.0.0
   */
  variables: Record<string, any>
}

/**
 * 向后端提交 getTaskTodoPage 请求。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTaskTodoPage = async (params: any) => {
  return await request.get({ url: '/bpm/task/todo-page', params })
}

/**
 * 获取退回修改中的任务分页（待我修改）
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTaskRevisionPage = async (params: PageParam) => {
  return await request.get({ url: '/bpm/task/revision-page', params })
}

/**
 * 退回修改后，重新提交。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const resubmitTask = async (data: TaskResubmitReqVO) => {
  return await request.put({ url: '/bpm/task/resubmit', data })
}

/**
 * 向后端提交 getTaskDonePage 请求。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTaskDonePage = async (params: any) => {
  return await request.get({ url: '/bpm/task/done-page', params })
}

/**
 * 获取任务管理器分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getTaskManagerPage = async (params: any) => {
  return await request.get({ url: '/bpm/task/manager-page', params })
}

/**
 * 提交任务审批结果。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const approveTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/approve', data })
}

/**
 * 拒绝任务信息。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const rejectTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/reject', data })
}

/**
 * 按流程实例编号查询任务列表。
 *
 * @param processInstanceId - 流程实例编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getTaskListByProcessInstanceId = async (processInstanceId: string) => {
  return await request.get({
    url: '/bpm/task/list-by-process-instance-id?processInstanceId=' + processInstanceId
  })
}

/**
 * 获取所有可退回的节点。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getTaskListByReturn = async (id: string) => {
  return await request.get({ url: '/bpm/task/list-by-return', params: { id } })
}

/**
 * 退回。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const returnTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/return', data })
}

/**
 * 委派。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const delegateTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/delegate', data })
}

/**
 * 转派。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const transferTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/transfer', data })
}

/**
 * 加签。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const signCreateTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/create-sign', data })
}

/**
 * 减签。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const signDeleteTask = async (data: any) => {
  return await request.delete({ url: '/bpm/task/delete-sign', data })
}

/**
 * 抄送。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const copyTask = async (data: any) => {
  return await request.put({ url: '/bpm/task/copy', data })
}

/**
 * 撤回。
 *
 * @param taskId - 任务编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const withdrawTask = async (taskId: string) => {
  return await request.put({ url: '/bpm/task/withdraw', params: { taskId } })
}

/**
 * 获取我的待办任务。
 *
 * @param processInstanceId - 流程实例编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const myTodoTask = async (processInstanceId: string) => {
  return await request.get({ url: '/bpm/task/my-todo?processInstanceId=' + processInstanceId })
}

/**
 * 获取减签任务列表。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getChildrenTaskList = async (id: string) => {
  return await request.get({ url: '/bpm/task/list-by-parent-task-id?parentTaskId=' + id })
}
