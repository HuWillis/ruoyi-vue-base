import request from '@/config/axios'

/**
 * 获取流程定义。
 *
 * @param id - 目标记录编号
 * @param key - 唯一键
 * @returns 请求成功后返回流程定义
 * @since 1.0.0
 */
export const getProcessDefinition = async (id?: string, key?: string) => {
  return await request.get({
    url: '/bpm/process-definition/get',
    params: { id, key }
  })
}

/**
 * 获取流程定义分页。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getProcessDefinitionPage = async (params) => {
  return await request.get({
    url: '/bpm/process-definition/page',
    params
  })
}

/**
 * 获取流程定义列表。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getProcessDefinitionList = async (params) => {
  return await request.get({
    url: '/bpm/process-definition/list',
    params
  })
}

/**
 * 获取精简流程定义列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleProcessDefinitionList = async () => {
  return await request.get({
    url: '/bpm/process-definition/simple-list'
  })
}
