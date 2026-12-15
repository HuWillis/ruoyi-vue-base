import request from '@/config/axios'

/**
 * BPM 流程表达式 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ProcessExpressionVO {
  /**
   * 编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 表达式名字。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 表达式状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 表达式。
   *
   * @since 1.0.0
   */
  expression: string
}

// BPM 流程表达式 API
export const ProcessExpressionApi = {
  /**
   * 查询BPM 流程表达式分页。
   *
   * @param params - 查询条件和分页参数
   * @returns 请求成功后返回当前页的记录和总数
   * @since 1.0.0
   */
  getProcessExpressionPage: async (params: any) => {
    return await request.get({ url: `/bpm/process-expression/page`, params })
  },

  /**
   * 查询BPM 流程表达式详情。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回BPM 流程表达式详情
   * @since 1.0.0
   */
  getProcessExpression: async (id: EntityId) => {
    return await request.get({ url: `/bpm/process-expression/get?id=` + id })
  },

  /**
   * 新增BPM 流程表达式。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回接口响应数据
   * @since 1.0.0
   */
  createProcessExpression: async (data: ProcessExpressionVO) => {
    return await request.post({ url: `/bpm/process-expression/create`, data })
  },

  /**
   * 修改BPM 流程表达式。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回操作结果
   * @since 1.0.0
   */
  updateProcessExpression: async (data: ProcessExpressionVO) => {
    return await request.put({ url: `/bpm/process-expression/update`, data })
  },

  /**
   * 删除BPM 流程表达式。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回操作结果
   * @since 1.0.0
   */
  deleteProcessExpression: async (id: EntityId) => {
    return await request.delete({ url: `/bpm/process-expression/delete?id=` + id })
  },

  /**
   * 导出BPM 流程表达式 Excel。
   *
   * @param params - 接口查询参数
   * @returns 可供浏览器保存的文件内容
   * @since 1.0.0
   */
  exportProcessExpression: async (params) => {
    return await request.download({ url: `/bpm/process-expression/export-excel`, params })
  }
}
