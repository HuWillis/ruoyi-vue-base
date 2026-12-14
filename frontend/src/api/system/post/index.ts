import request from '@/config/axios'

/**
 * 岗位数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface PostVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id?: EntityId
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort: number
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
 * 查询岗位列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getPostPage = async (params: PageParam) => {
  return await request.get({ url: '/system/post/page', params })
}

/**
 * 获取岗位精简信息列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimplePostList = async (): Promise<PostVO[]> => {
  return await request.get({ url: '/system/post/simple-list' })
}

/**
 * 查询岗位详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回岗位详情
 * @since 1.0.0
 */
export const getPost = async (id: EntityId) => {
  return await request.get({ url: '/system/post/get?id=' + id })
}

/**
 * 新增岗位。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createPost = async (data: PostVO) => {
  return await request.post({ url: '/system/post/create', data })
}

/**
 * 修改岗位。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updatePost = async (data: PostVO) => {
  return await request.put({ url: '/system/post/update', data })
}

/**
 * 删除岗位。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deletePost = async (id: EntityId) => {
  return await request.delete({ url: '/system/post/delete?id=' + id })
}

/**
 * 批量删除岗位。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deletePostList = async (ids: EntityId[]) => {
  return await request.delete({ url: '/system/post/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 导出岗位。
 *
 * @param params - 接口查询参数
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const exportPost = async (params) => {
  return await request.download({ url: '/system/post/export-excel', params })
}
