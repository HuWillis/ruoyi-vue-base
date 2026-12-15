import request from '@/config/axios'

/**
 * 文件客户端配置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileClientConfig {
  /**
   * 基础路径。
   *
   * @since 1.0.0
   */
  basePath: string
  /**
   * 服务主机地址。
   *
   * @since 1.0.0
   */
  host?: string
  /**
   * 服务监听端口。
   *
   * @since 1.0.0
   */
  port?: number
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username?: string
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password?: string
  /**
   * 运行模式。
   *
   * @since 1.0.0
   */
  mode?: string
  /**
   * 存储服务访问端点。
   *
   * @since 1.0.0
   */
  endpoint?: string
  /**
   * 文件所属的存储桶。
   *
   * @since 1.0.0
   */
  bucket?: string
  /**
   * 访问键。
   *
   * @since 1.0.0
   */
  accessKey?: string
  /**
   * 访问密钥。
   *
   * @since 1.0.0
   */
  accessSecret?: string
  /**
   * 启用路径样式访问。
   *
   * @since 1.0.0
   */
  enablePathStyleAccess?: boolean
  /**
   * 是否启用 enablePublicAccess。
   *
   * @since 1.0.0
   */
  enablePublicAccess?: boolean
  /**
   * 区域。
   *
   * @since 1.0.0
   */
  region?: string
  /**
   * 访问域名。
   *
   * @since 1.0.0
   */
  domain: string
}

/**
 * 文件配置数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface FileConfigVO {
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
   * 存储器。
   *
   * @since 1.0.0
   */
  storage?: number
  /**
   * 是否为主配置。
   *
   * @since 1.0.0
   */
  master: boolean
  /**
   * 是否可见。
   *
   * @since 1.0.0
   */
  visible: boolean
  /**
   * 配置选项。
   *
   * @since 1.0.0
   */
  config: FileClientConfig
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
 * 查询文件配置列表。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getFileConfigPage = (params: PageParam) => {
  return request.get({ url: '/infra/file-config/page', params })
}

/**
 * 查询文件配置详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回文件配置详情
 * @since 1.0.0
 */
export const getFileConfig = (id: EntityId) => {
  return request.get({ url: '/infra/file-config/get?id=' + id })
}

/**
 * 更新文件配置为主配置。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateFileConfigMaster = (id: EntityId) => {
  return request.put({ url: '/infra/file-config/update-master?id=' + id })
}

/**
 * 新增文件配置。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createFileConfig = (data: FileConfigVO) => {
  return request.post({ url: '/infra/file-config/create', data })
}

/**
 * 修改文件配置。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateFileConfig = (data: FileConfigVO) => {
  return request.put({ url: '/infra/file-config/update', data })
}

/**
 * 删除文件配置。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteFileConfig = (id: EntityId) => {
  return request.delete({ url: '/infra/file-config/delete?id=' + id })
}

/**
 * 批量删除文件配置。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteFileConfigList = (ids: EntityId[]) => {
  return request.delete({ url: '/infra/file-config/delete-list', params: { ids: ids.join(',') } })
}

/**
 * 测试文件配置。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const testFileConfig = (id: EntityId) => {
  return request.get({ url: '/infra/file-config/test?id=' + id })
}
