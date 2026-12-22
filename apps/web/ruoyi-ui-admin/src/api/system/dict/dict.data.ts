import request from '@/config/axios'
import type { StringDictDataType } from '@/utils/dict'

/**
 * 字典数据数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictDataVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /** 标准项允许编辑展示，未注册的历史编码只读。 */
  standard?: boolean
  /** 标准项的展示版本，保存或恢复时原样传回，旧服务可以不返回。 */
  displayVersion?: string
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort?: number
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 颜色类型。
   *
   * @since 1.0.0
   */
  colorType: string
  /**
   * 附加的样式类名。
   *
   * @since 1.0.0
   */
  cssClass: string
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
 * 查询字典数据（精简)列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleDictDataList = (includeDisabled = false): Promise<StringDictDataType[]> => {
  return request.get({ url: '/system/dict-data/simple-list', params: { includeDisabled } })
}

/**
 * 查询字典数据列表。
 *
 * @param params - 查询条件和分页参数
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getDictDataPage = (params: PageParam, expectedTenantScope: string) => {
  return request.get({ expectedTenantScope, url: '/system/dict-data/page', params })
}

/**
 * 查询字典数据详情。
 *
 * @param id - 目标记录编号
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回字典数据详情
 * @since 1.0.0
 */
export const getDictData = (id: EntityId, expectedTenantScope: string) => {
  return request.get({ expectedTenantScope, url: '/system/dict-data/get?id=' + id })
}

/**
 * 按类型单独读取选项和历史项，不写入全局字典缓存。
 *
 * @param dictType - 字典类型
 * @param isVisitTenant - 默认使用代访租户，个人资料传 false 使用登录租户
 * @returns 当前类型的完整选项
 * @since 1.0.0
 */
export const getDictDataByType = (dictType: string, isVisitTenant = true) =>
  request.get<StringDictDataType[]>({
    url: '/system/dict-data/simple-list',
    params: { dictType, includeDisabled: true },
    headers: { isVisitTenant }
  })

/**
 * 新增字典数据。
 *
 * @param data - 提交给接口的数据
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createDictData = (data: DictDataVO, expectedTenantScope: string) => {
  return request.post({ expectedTenantScope, url: '/system/dict-data/create', data })
}

/**
 * 修改字典数据。
 *
 * @param data - 提交给接口的数据
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateDictData = (data: DictDataVO, expectedTenantScope: string) => {
  return request.put({ expectedTenantScope, url: '/system/dict-data/update', data })
}

/**
 * 删除字典数据。
 *
 * @param id - 目标记录编号
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteDictData = (id: EntityId, expectedTenantScope: string) => {
  return request.delete({ expectedTenantScope, url: '/system/dict-data/delete?id=' + id })
}

/**
 * 批量删除字典数据。
 *
 * @param ids - 编号集合
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteDictDataList = (ids: EntityId[], expectedTenantScope: string) => {
  return request.delete({
    expectedTenantScope,
    url: '/system/dict-data/delete-list',
    params: { ids: ids.join(',') }
  })
}

/**
 * 导出字典数据。
 *
 * @param params - 接口查询参数
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportDictData = (params: any, expectedTenantScope: string) => {
  return request.download({ expectedTenantScope, url: '/system/dict-data/export-excel', params })
}

/**
 * 保存页面所属租户的标准展示。
 *
 * @param data - 类型、键值和展示配置
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @returns 保存成功的结果
 * @since 1.0.0
 */
export const saveDisplay = (data: DictDataVO, expectedTenantScope: string) =>
  request.put({ expectedTenantScope, url: '/system/dict-data/display', data })

/**
 * 恢复页面所属租户的标准展示。
 *
 * @param dictType - 标准类型
 * @param value - 标准编码
 * @param expectedTenantScope - 列表加载时的租户标识，变更后拒绝请求
 * @param displayVersion - 打开确认框时对应的展示版本
 * @returns 恢复成功的结果
 * @since 1.0.0
 */
export const resetDisplay = (
  dictType: string,
  value: string,
  expectedTenantScope: string,
  displayVersion?: string
) =>
  request.delete({
    expectedTenantScope,
    url: '/system/dict-data/display',
    params: { dictType, value, displayVersion }
  })
