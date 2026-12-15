import request from '@/config/axios'

/**
 * 配置数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ConfigVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId | undefined
  /**
   * 分类。
   *
   * @since 1.0.0
   */
  category: string
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 唯一键。
   *
   * @since 1.0.0
   */
  key: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
  /**
   * 是否可见。
   *
   * @since 1.0.0
   */
  visible: boolean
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
  createTime: Date
}

/**
 * 查询参数列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getConfigPage = (params: PageParam) => {
  return request.get({ url: '/infra/config/page', params })
}

/**
 * 查询参数详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回参数详情
 * @since 1.0.0
 */
export const getConfig = (id: EntityId) => {
  return request.get({ url: '/infra/config/get?id=' + id })
}

/**
 * 根据参数键名查询参数值。
 *
 * @param configKey - 配置键
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getConfigKey = (configKey: string) => {
  return request.get({ url: '/infra/config/get-value-by-key?key=' + configKey })
}

/**
 * 新增参数。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createConfig = (data: ConfigVO) => {
  return request.post({ url: '/infra/config/create', data })
}

/**
 * 修改参数。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateConfig = (data: ConfigVO) => {
  return request.put({ url: '/infra/config/update', data })
}

/**
 * 删除参数。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteConfig = (id: EntityId) => {
  return request.delete({ url: '/infra/config/delete?id=' + id })
}

/**
 * 批量删除参数。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteConfigList = (ids: EntityId[]) => {
  return request.delete({ url: '/infra/config/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出参数。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportConfig = (params) => {
  return request.download({ url: '/infra/config/export-excel', params })
}
