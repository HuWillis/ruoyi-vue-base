import request from '@/config/axios'

/**
 * BPM 流程分类 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface CategoryVO {
  /**
   * 分类编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 分类名。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 分类标志。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 分类状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 分类排序。
   *
   * @since 1.0.0
   */
  sort: number
}

// BPM 流程分类 API
export const CategoryApi = {
  /**
   * 查询流程分类分页。
   *
   * @param params - 查询条件和分页参数
   * @returns 请求成功后返回当前页的记录和总数
   * @since 1.0.0
   */
  getCategoryPage: async (params: any) => {
    return await request.get({ url: `/bpm/category/page`, params })
  },

  /**
   * 查询流程分类列表。
   *
   * @returns 请求成功后返回符合条件的记录列表
   * @since 1.0.0
   */
  getCategorySimpleList: async () => {
    return await request.get({ url: `/bpm/category/simple-list` })
  },

  /**
   * 查询流程分类详情。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回流程分类详情
   * @since 1.0.0
   */
  getCategory: async (id: EntityId) => {
    return await request.get({ url: `/bpm/category/get?id=` + id })
  },

  /**
   * 新增流程分类。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回接口响应数据
   * @since 1.0.0
   */
  createCategory: async (data: CategoryVO) => {
    return await request.post({ url: `/bpm/category/create`, data })
  },

  /**
   * 修改流程分类。
   *
   * @param data - 提交给接口的数据
   * @returns 请求成功后返回操作结果
   * @since 1.0.0
   */
  updateCategory: async (data: CategoryVO) => {
    return await request.put({ url: `/bpm/category/update`, data })
  },

  /**
   * 批量修改流程分类的排序。
   *
   * @param ids - 编号集合
   * @returns 请求成功后返回操作结果
   * @since 1.0.0
   */
  updateCategorySortBatch: async (ids: EntityId[]) => {
    return await request.put({
      url: `/bpm/category/update-sort-batch`,
      params: {
        ids: ids.join(',')
      }
    })
  },

  /**
   * 删除流程分类。
   *
   * @param id - 目标记录编号
   * @returns 请求成功后返回操作结果
   * @since 1.0.0
   */
  deleteCategory: async (id: EntityId) => {
    return await request.delete({ url: `/bpm/category/delete?id=` + id })
  }
}
