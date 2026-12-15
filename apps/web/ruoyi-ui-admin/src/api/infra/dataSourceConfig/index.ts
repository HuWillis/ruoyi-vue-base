import request from '@/config/axios'

/**
 * 数据源配置数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DataSourceConfigVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId | undefined
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url: string
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime?: Date
}

/**
 * 新增数据源配置。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createDataSourceConfig = (data: DataSourceConfigVO) => {
  return request.post({ url: '/infra/data-source-config/create', data })
}

/**
 * 修改数据源配置。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateDataSourceConfig = (data: DataSourceConfigVO) => {
  return request.put({ url: '/infra/data-source-config/update', data })
}

/**
 * 删除数据源配置。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteDataSourceConfig = (id: EntityId) => {
  return request.delete({ url: '/infra/data-source-config/delete?id=' + id })
}

/**
 * 批量删除数据源配置。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteDataSourceConfigList = (ids: EntityId[]) => {
  return request.delete({
    url: '/infra/data-source-config/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 查询数据源配置详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回数据源配置详情
 * @since 1.0.0
 */
export const getDataSourceConfig = (id: EntityId) => {
  return request.get({ url: '/infra/data-source-config/get?id=' + id })
}

/**
 * 查询数据源配置列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getDataSourceConfigList = () => {
  return request.get({ url: '/infra/data-source-config/list' })
}
