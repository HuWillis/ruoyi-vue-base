import request from '@/config/axios'

/**
 * 字典类型数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictTypeVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /** 标准项的分类由后端枚举声明决定。 */
  category?: 'SYSTEM' | 'BUSINESS' | 'DYNAMIC'
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: string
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
  createTime?: Date
}

/**
 * 查询字典（精简)列表。
 *
 * @param expectedTenantScope - 管理页面绑定的租户标识
 * @returns 包含类型状态与分类的精简列表
 * @since 1.0.0
 */
export const getSimpleDictTypeList = (expectedTenantScope?: string): Promise<DictTypeVO[]> => {
  return request.get({ expectedTenantScope, url: '/system/dict-type/simple-list' })
}

/**
 * 查询字典列表。
 *
 * @param params - 查询条件和分页参数
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getDictTypePage = (params: PageParam, expectedTenantScope: string) => {
  return request.get({ expectedTenantScope, url: '/system/dict-type/page', params })
}

/**
 * 查询字典详情。
 *
 * @param id - 目标记录编号
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回字典详情
 * @since 1.0.0
 */
export const getDictType = (id: EntityId, expectedTenantScope: string) => {
  return request.get({ expectedTenantScope, url: '/system/dict-type/get?id=' + id })
}

/**
 * 新增字典。
 *
 * @param data - 提交给接口的数据
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createDictType = (data: DictTypeVO, expectedTenantScope: string) => {
  return request.post({ expectedTenantScope, url: '/system/dict-type/create', data })
}

/**
 * 修改字典。
 *
 * @param data - 提交给接口的数据
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateDictType = (data: DictTypeVO, expectedTenantScope: string) => {
  return request.put({ expectedTenantScope, url: '/system/dict-type/update', data })
}

/**
 * 删除字典。
 *
 * @param id - 目标记录编号
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteDictType = (id: EntityId, expectedTenantScope: string) => {
  return request.delete({ expectedTenantScope, url: '/system/dict-type/delete?id=' + id })
}

/**
 * 批量删除字典类型。
 *
 * @param ids - 编号集合
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteDictTypeList = (ids: EntityId[], expectedTenantScope: string) => {
  return request.delete({
    expectedTenantScope,
    url: '/system/dict-type/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 导出字典。
 *
 * @param params - 接口查询参数
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportDictType = (params, expectedTenantScope: string) => {
  return request.download({ expectedTenantScope, url: '/system/dict-type/export-excel', params })
}
