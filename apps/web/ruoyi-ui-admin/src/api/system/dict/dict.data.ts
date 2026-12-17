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
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getDictDataPage = (params: PageParam) => {
  return request.get({ url: '/system/dict-data/page', params })
}

/**
 * 查询字典数据详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回字典数据详情
 * @since 1.0.0
 */
export const getDictData = (id: EntityId) => {
  return request.get({ url: '/system/dict-data/get?id=' + id })
}

/**
 * 根据字典类型查询字典数据。
 *
 * @param dictType - 字典类型
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const getDictDataByType = (dictType: string) => {
  return request.get({ url: '/system/dict-data/type?type=' + dictType })
}

/**
 * 新增字典数据。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createDictData = (data: DictDataVO) => {
  return request.post({ url: '/system/dict-data/create', data })
}

/**
 * 修改字典数据。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateDictData = (data: DictDataVO) => {
  return request.put({ url: '/system/dict-data/update', data })
}

/**
 * 删除字典数据。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteDictData = (id: EntityId) => {
  return request.delete({ url: '/system/dict-data/delete?id=' + id })
}

/**
 * 批量删除字典数据。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteDictDataList = (ids: EntityId[]) => {
  return request.delete({ url: '/system/dict-data/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出字典数据。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportDictData = (params: any) => {
  return request.download({ url: '/system/dict-data/export-excel', params })
}

/** 以类型和键值定位标准项，不依赖数据库主键。 */
export const saveDisplay = (data: DictDataVO) =>
  request.put({ url: '/system/dict-data/display', data })

/** 恢复当前租户的标准展示。 */
export const resetDisplay = (dictType: string, value: string) =>
  request.delete({ url: '/system/dict-data/display', params: { dictType, value } })
