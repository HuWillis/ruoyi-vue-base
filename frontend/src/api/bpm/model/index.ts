import request from '@/config/axios'

/**
 * 流程定义数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ProcessDefinitionVO = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 版本号。
   *
   * @since 1.0.0
   */
  version: number
  /**
   * 流程定义部署时间。
   *
   * @since 1.0.0
   */
  deploymentTIme: string
  /**
   * 流程定义的挂起状态。
   *
   * @since 1.0.0
   */
  suspensionState: number
  /**
   * 表单类型。
   *
   * @since 1.0.0
   */
  formType?: number
  /**
   * 表单自定义创建路径。
   *
   * @since 1.0.0
   */
  formCustomCreatePath?: string
}

/**
 * 模型数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ModelVO = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 表单名字。
   *
   * @since 1.0.0
   */
  formName: string
  /**
   * 唯一键。
   *
   * @since 1.0.0
   */
  key: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 说明文字。
   *
   * @since 1.0.0
   */
  description: string
  /**
   * 分类。
   *
   * @since 1.0.0
   */
  category: string
  /**
   * 表单类型。
   *
   * @since 1.0.0
   */
  formType: number
  /**
   * 表单编号。
   *
   * @since 1.0.0
   */
  formId: EntityId
  /**
   * 表单自定义创建路径。
   *
   * @since 1.0.0
   */
  formCustomCreatePath: string
  /**
   * 表单自定义视图路径。
   *
   * @since 1.0.0
   */
  formCustomViewPath: string
  /**
   * 流程定义。
   *
   * @since 1.0.0
   */
  processDefinition: ProcessDefinitionVO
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
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
  /**
   * BPMN流程定义文本。
   *
   * @since 1.0.0
   */
  bpmnXml: string
}

/**
 * 获取模型列表。
 *
 * @param name - 名称
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getModelList = async (name: string | undefined) => {
  return await request.get({ url: '/bpm/model/list', params: { name } })
}

/**
 * 获取绑定的表单数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回绑定的表单数据
 * @since 1.0.0
 */
export const getModel = async (id: string) => {
  return await request.get({ url: '/bpm/model/get?id=' + id })
}

/**
 * 更新绑定的表单数据。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateModel = async (data: ModelVO) => {
  return await request.put({ url: '/bpm/model/update', data: data })
}

/**
 * 批量修改流程分类的排序。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateModelSortBatch = async (ids: EntityId[]) => {
  return await request.put({
    url: `/bpm/model/update-sort-batch`,
    params: {
      ids: ids.join(',')
    }
  })
}

/**
 * 更新模型BPMN。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateModelBpmn = async (data: ModelVO) => {
  return await request.put({ url: '/bpm/model/update-bpmn', data: data })
}

/**
 * 任务状态修改。
 *
 * @param id - 目标记录编号
 * @param state - 当前状态
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateModelState = async (id: EntityId, state: number) => {
  const data = {
    id: id,
    state: state
  }
  return await request.put({ url: '/bpm/model/update-state', data: data })
}

/**
 * 创建绑定的表单数据。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createModel = async (data: ModelVO) => {
  return await request.post({ url: '/bpm/model/create', data: data })
}

/**
 * 导入绑定的表单数据。
 *
 * @param file - 文件对象
 * @param key - 唯一键
 * @param name - 名称
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const importModel = async (file: File, key?: string, name?: string) => {
  const data = new FormData()
  data.append('file', file)
  if (key) {
    data.append('key', key)
  }
  if (name) {
    data.append('name', name)
  }
  return await request.post({
    url: '/bpm/model/import',
    data,
    headersType: 'multipart/form-data'
  })
}

/**
 * 导出绑定的表单数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回导出文件内容
 * @since 1.0.0
 */
export const exportModel = async (id: EntityId) => {
  return await request.get({ url: '/bpm/model/export?id=' + id })
}

/**
 * 删除绑定的表单数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteModel = async (id: EntityId) => {
  return await request.delete({ url: '/bpm/model/delete?id=' + id })
}

/**
 * 向后端提交 deployModel 请求。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const deployModel = async (id: EntityId) => {
  return await request.post({ url: '/bpm/model/deploy?id=' + id })
}

/**
 * 清理绑定的表单数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const cleanModel = async (id: EntityId) => {
  return await request.delete({ url: '/bpm/model/clean?id=' + id })
}
