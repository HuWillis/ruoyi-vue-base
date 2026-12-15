import request from '@/config/axios'
import { ProcessDefinitionVO } from '@/api/bpm/model'
import { NodeType, CandidateStrategy } from '@/components/SimpleProcessDesignerV2/src/consts'
/**
 * 流程任务。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type Task = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 办理人用户。
   *
   * @since 1.0.0
   */
  assigneeUser?: User
}

/**
 * 流程实例数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ProcessInstanceVO = {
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
   * 流程定义编号。
   *
   * @since 1.0.0
   */
  processDefinitionId: string
  /**
   * 分类。
   *
   * @since 1.0.0
   */
  category: string
  /**
   * 处理结果。
   *
   * @since 1.0.0
   */
  result: number
  /**
   * 任务。
   *
   * @since 1.0.0
   */
  tasks: Task[]
  /**
   * 表单字段集合。
   *
   * @since 1.0.0
   */
  fields: string[]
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
   * 业务标识。
   *
   * @since 1.0.0
   */
  businessKey: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
  /**
   * 结束时间。
   *
   * @since 1.0.0
   */
  endTime: string
  /**
   * 流程定义。
   *
   * @since 1.0.0
   */
  processDefinition?: ProcessDefinitionVO
}

/**
 * 用户信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type User = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 头像地址。
   *
   * @since 1.0.0
   */
  avatar: string
}

/**
 * 审批任务信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ApprovalTaskInfo = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 所有者用户。
   *
   * @since 1.0.0
   */
  ownerUser: User
  /**
   * 办理人用户。
   *
   * @since 1.0.0
   */
  assigneeUser: User
  /**
   * 修订后返回的目标节点。
   *
   * @since 1.0.0
   */
  revisionTargetNode?: string
  /**
   * 修订目标节点的名称。
   *
   * @since 1.0.0
   */
  revisionTargetNodeName?: string
  /**
   * 负责修订的用户。
   *
   * @since 1.0.0
   */
  revisionAssigneeUser?: User
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 原因。
   *
   * @since 1.0.0
   */
  reason: string
  /**
   * 附件。
   *
   * @since 1.0.0
   */
  attachments?: string[]
  /**
   * 签名图片地址。
   *
   * @since 1.0.0
   */
  signPicUrl: string
}

/**
 * 审批节点信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ApprovalNodeInfo = {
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
   * 流程节点类型。
   *
   * @since 1.0.0
   */
  nodeType: NodeType
  /**
   * 任务候选人计算策略。
   *
   * @since 1.0.0
   */
  candidateStrategy?: CandidateStrategy
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 开始时间。
   *
   * @since 1.0.0
   */
  startTime?: Date
  /**
   * 结束时间。
   *
   * @since 1.0.0
   */
  endTime?: Date
  /**
   * 流程实例编号。
   *
   * @since 1.0.0
   */
  processInstanceId?: string
  /**
   * 候选人用户。
   *
   * @since 1.0.0
   */
  candidateUsers?: User[]
  /**
   * 任务。
   *
   * @since 1.0.0
   */
  tasks: ApprovalTaskInfo[]
}

/**
 * 分页查询我发起的流程。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getProcessInstanceMyPage = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/my-page', params })
}

/**
 * 获取流程实例管理器分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getProcessInstanceManagerPage = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/manager-page', params })
}

/**
 * 创建流程实例。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createProcessInstance = async (data) => {
  return await request.post({ url: '/bpm/process-instance/create', data: data })
}

/**
 * 由发起人撤销流程实例。
 *
 * @param id - 目标记录编号
 * @param reason - 原因
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const cancelProcessInstanceByStartUser = async (id: number | string, reason: string) => {
  const data = {
    id: id,
    reason: reason
  }
  return await request.delete({ url: '/bpm/process-instance/cancel-by-start-user', data: data })
}

/**
 * 由管理员取消流程实例。
 *
 * @param id - 目标记录编号
 * @param reason - 原因
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const cancelProcessInstanceByAdmin = async (id: number | string, reason: string) => {
  const data = {
    id: id,
    reason: reason
  }
  return await request.delete({ url: '/bpm/process-instance/cancel-by-admin', data: data })
}

/**
 * 获取流程实例。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回流程实例
 * @since 1.0.0
 */
export const getProcessInstance = async (id: string) => {
  return await request.get({ url: '/bpm/process-instance/get?id=' + id })
}

/**
 * 获取流程实例抄送分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getProcessInstanceCopyPage = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/copy/page', params })
}

/**
 * 获取审批详情。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回审批详情
 * @since 1.0.0
 */
export const getApprovalDetail = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/get-approval-detail', params })
}

/**
 * 获取下一个执行的流程节点。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回下一个执行的流程节点
 * @since 1.0.0
 */
export const getNextApprovalNodes = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/get-next-approval-nodes', params })
}

/**
 * 获取表单字段权限。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回表单字段权限
 * @since 1.0.0
 */
export const getFormFieldsPermission = async (params: any) => {
  return await request.get({ url: '/bpm/process-instance/get-form-fields-permission', params })
}

/**
 * 获取流程实例的 BPMN 模型视图。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回流程实例的 BPMN 模型视图
 * @since 1.0.0
 */
export const getProcessInstanceBpmnModelView = async (id: string) => {
  return await request.get({ url: '/bpm/process-instance/get-bpmn-model-view?id=' + id })
}

/**
 * 获取流程实例打印数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回流程实例打印数据
 * @since 1.0.0
 */
export const getProcessInstancePrintData = async (id: string) => {
  return await request.get({ url: '/bpm/process-instance/get-print-data?processInstanceId=' + id })
}
