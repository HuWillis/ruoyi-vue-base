import request from '@/config/axios'

/**
 * 文件预签名地址 Response VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FilePresignedUrlRespVO {
  /**
   * 文件配置编号。
   *
   * @since 1.0.0
   */
  configId: number
  /**
   * 文件上传 URL。
   *
   * @since 1.0.0
   */
  uploadUrl: string
  /**
   * 文件 URL。
   *
   * @since 1.0.0
   */
  url: string
  /**
   * 文件路径。
   *
   * @since 1.0.0
   */
  path: string
}

/**
 * 查询文件列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getFilePage = (params: PageParam) => {
  return request.get({ url: '/infra/file/page', params })
}

/**
 * 删除文件。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteFile = (id: number) => {
  return request.delete({ url: '/infra/file/delete?id=' + id })
}

/**
 * 批量删除文件。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteFileList = (ids: number[]) => {
  return request.delete({ url: '/infra/file/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 获取文件预签名地址。
 *
 * @param name - 名称
 * @param directory - 目录
 * @returns 请求成功后返回文件预签名地址
 * @since 1.0.0
 */
export const getFilePresignedUrl = (name: string, directory?: string) => {
  return request.get<FilePresignedUrlRespVO>({
    url: '/infra/file/presigned-url',
    params: { name, directory }
  })
}

/**
 * 创建文件。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createFile = (data: any) => {
  return request.post({ url: '/infra/file/create', data })
}

/**
 * 上传文件。
 *
 * @param data - 提交给接口的数据
 * @param onUploadProgress - 汇报上传进度的回调
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateFile = (data: any, onUploadProgress?: Function) => {
  return request.upload({ url: '/infra/file/upload', data, onUploadProgress })
}

/**
 * 只提取应用内下载接口的路径。禁止将认证头发送到存储配置或用户输入的外部域名。
 *
 * @param url 原始文件地址
 * @returns 由当前 API 网关处理的相对路径，其他资源返回空串
 * @since 1.0.0
 */
export const tenantFilePath = (url: string): string => {
  if (!url || !URL.canParse(url, location.origin)) return ''
  const { pathname } = new URL(url, location.origin)
  return pathname.match(/\/admin-api(\/infra\/file\/\d+\/get\/tenant\/[1-9]\d*\/.+)$/)?.[1] ?? ''
}

/**
 * 通过现有认证拦截器下载租户文件，保留外部预签名地址的原有处理方式。
 *
 * @param url 持久化的文件地址
 * @returns 租户文件的二进制内容，外部地址无需代理
 * @since 1.0.0
 */
export const getTenantFile = async (url: string): Promise<Blob | undefined> => {
  const path = tenantFilePath(url)
  if (!path) return
  const data = await request.download<Blob>({ url: path })
  if (!(data instanceof Blob)) throw new Error('文件响应格式不正确')
  return data
}
