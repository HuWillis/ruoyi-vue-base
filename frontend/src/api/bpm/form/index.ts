import request from '@/config/axios'

/**
 * 表单数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type FormVO = {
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
   * 配置选项。
   *
   * @since 1.0.0
   */
  conf: string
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
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: string
}

/**
 * 创建工作流的表单定义。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createForm = async (data: FormVO) => {
  return await request.post({
    url: '/bpm/form/create',
    data: data
  })
}

/**
 * 更新工作流的表单定义。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateForm = async (data: FormVO) => {
  return await request.put({
    url: '/bpm/form/update',
    data: data
  })
}

/**
 * 删除工作流的表单定义。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteForm = async (id: EntityId) => {
  return await request.delete({
    url: '/bpm/form/delete?id=' + id
  })
}

/**
 * 获得工作流的表单定义。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回工作流的表单定义
 * @since 1.0.0
 */
export const getForm = async (id: EntityId) => {
  return await request.get({
    url: '/bpm/form/get?id=' + id
  })
}

/**
 * 获得工作流的表单定义分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getFormPage = async (params) => {
  return await request.get({
    url: '/bpm/form/page',
    params
  })
}

/**
 * 获得动态表单的精简列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getFormSimpleList = async () => {
  return await request.get({
    url: '/bpm/form/simple-list'
  })
}
