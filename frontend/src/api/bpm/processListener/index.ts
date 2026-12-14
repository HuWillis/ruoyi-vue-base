import request from '@/config/axios'

/**
 * BPM 流程监听器 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ProcessListenerVO {
  /**
   * 编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 监听器名字。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 监听器类型。
   *
   * @since 1.0.0
   */
  type: string
  /**
   * 监听器状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 监听事件。
   *
   * @since 1.0.0
   */
  event: string
  /**
   * 监听器值类型。
   *
   * @since 1.0.0
   */
  valueType: string
  /**
   * 监听器值。
   *
   * @since 1.0.0
   */
  value: string
}

// BPM 流程监听器 API
export const ProcessListenerApi = {
  /**
   * 查询流程监听器分页。
   *
   * @param params - 查询条件和分页参数
   * @returns 请求成功后返回当前页的记录和总数
   * @since 1.0.0
   */
  getProcessListenerPage: async (params: any) => {
    return await request.get({ url: `/bpm/process-listener/page`, params })
  },

  /**
   * 查询流程监听器详情。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回符合条件的记录列表
   * @since 1.0.0
   */
  getProcessListener: async (id: EntityId) => {
    return await request.get({ url: `/bpm/process-listener/get?id=` + id })
  },

  /**
   * 新增流程监听器。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回符合条件的记录列表
   * @since 1.0.0
   */
  createProcessListener: async (data: ProcessListenerVO) => {
    return await request.post({ url: `/bpm/process-listener/create`, data })
  },

  /**
   * 修改流程监听器。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回符合条件的记录列表
   * @since 1.0.0
   */
  updateProcessListener: async (data: ProcessListenerVO) => {
    return await request.put({ url: `/bpm/process-listener/update`, data })
  },

  /**
   * 删除流程监听器。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回符合条件的记录列表
   * @since 1.0.0
   */
  deleteProcessListener: async (id: EntityId) => {
    return await request.delete({ url: `/bpm/process-listener/delete?id=` + id })
  }
}
