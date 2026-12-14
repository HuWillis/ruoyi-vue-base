import request from '@/config/axios'

/**
 * 审批意见内容。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface CommentVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 任务编号。
   *
   * @since 1.0.0
   */
  taskId?: string
  /**
   * 任务信息。
   *
   * @since 1.0.0
   */
  task?: {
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
     * 任务节点标识。
     *
     * @since 1.0.0
     */
    taskDefinitionKey: string
  }
  /**
   * 流程实例编号。
   *
   * @since 1.0.0
   */
  processInstanceId: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: string
  /**
   * 提示内容。
   *
   * @since 1.0.0
   */
  message: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
  /**
   * 用户信息。
   *
   * @since 1.0.0
   */
  user?: {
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
    avatar?: string
    /**
     * 所属部门名称。
     *
     * @since 1.0.0
     */
    deptName?: string
  }
}

/**
 * 获得指定流程实例的评论列表。
 *
 * @param processInstanceId - 流程实例编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getCommentListByProcessInstanceId = async (processInstanceId: string) => {
  return await request.get({
    url: '/bpm/comment/list-by-process-instance-id?processInstanceId=' + processInstanceId
  })
}

/**
 * 创建流程评论。
 *
 * @param taskId - 任务编号
 * @param message - 提示内容
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createComment = async (taskId: string, message: string) => {
  return await request.post({ url: '/bpm/comment/create', data: { taskId, message } })
}
