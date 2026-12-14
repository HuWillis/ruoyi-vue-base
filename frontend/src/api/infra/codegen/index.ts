import request from '@/config/axios'

/**
 * 代码生成表格数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CodegenTableVO = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 表编号。
   *
   * @since 1.0.0
   */
  tableId: EntityId
  /**
   * 判断上级菜单编号是否合法。
   *
   * @since 1.0.0
   */
  isParentMenuIdValid: boolean
  /**
   * 数据源配置编号。
   *
   * @since 1.0.0
   */
  dataSourceConfigId: EntityId
  /**
   * 使用场景。
   *
   * @since 1.0.0
   */
  scene: number
  /**
   * 表名。
   *
   * @since 1.0.0
   */
  tableName: string
  /**
   * 表描述。
   *
   * @since 1.0.0
   */
  tableComment: string
  /**
   * 备注信息。
   *
   * @since 1.0.0
   */
  remark: string
  /**
   * 模块名。
   *
   * @since 1.0.0
   */
  moduleName: string
  /**
   * 业务名。
   *
   * @since 1.0.0
   */
  businessName: string
  /**
   * 类名。
   *
   * @since 1.0.0
   */
  className: string
  /**
   * 类描述。
   *
   * @since 1.0.0
   */
  classComment: string
  /**
   * 作者。
   *
   * @since 1.0.0
   */
  author: string
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
  /**
   * 最后更新时间。
   *
   * @since 1.0.0
   */
  updateTime: Date
  /**
   * 模板类型。
   *
   * @since 1.0.0
   */
  templateType: number
  /**
   * 父菜单编号。
   *
   * @since 1.0.0
   */
  parentMenuId: EntityId
}

/**
 * 管理端代码生成表定义创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CodegenTableSaveReqVO = CodegenTableVO & {
  /**
   * 前端模板类型。
   *
   * @since 1.0.0
   */
  frontType?: number | null
  /**
   * 生成文件的输出路径。
   *
   * @since 1.0.0
   */
  genPath?: string
  /**
   * 代码生成方式。
   *
   * @since 1.0.0
   */
  genType?: string
  /**
   * 主表的编号。
   *
   * @since 1.0.0
   */
  masterTableId?: EntityId
  /**
   * 子表关联列编号。
   *
   * @since 1.0.0
   */
  subJoinColumnId?: EntityId
  /**
   * 主表与子表是否一对多。
   *
   * @since 1.0.0
   */
  subJoinMany?: boolean
  /**
   * 树表的父字段编号。
   *
   * @since 1.0.0
   */
  treeParentColumnId?: EntityId
  /**
   * 树表的名字字段编号。
   *
   * @since 1.0.0
   */
  treeNameColumnId?: EntityId
}

/**
 * 创建空值代码生成表格保存请求参数。
 *
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createEmptyCodegenTableSaveReqVO = (): CodegenTableSaveReqVO => ({
  id: 0,
  tableId: 0,
  isParentMenuIdValid: false,
  dataSourceConfigId: 0,
  scene: 0,
  tableName: '',
  tableComment: '',
  remark: '',
  moduleName: '',
  businessName: '',
  className: '',
  classComment: '',
  author: '',
  createTime: new Date(),
  updateTime: new Date(),
  templateType: 0,
  parentMenuId: 0,
  frontType: null,
  genPath: '',
  genType: '',
  masterTableId: undefined,
  subJoinColumnId: undefined,
  subJoinMany: undefined,
  treeParentColumnId: undefined,
  treeNameColumnId: undefined
})

/**
 * 代码生成列数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CodegenColumnVO = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 表编号。
   *
   * @since 1.0.0
   */
  tableId: EntityId
  /**
   * 列名。
   *
   * @since 1.0.0
   */
  columnName: string
  /**
   * 数据类型。
   *
   * @since 1.0.0
   */
  dataType: string
  /**
   * 字段描述。
   *
   * @since 1.0.0
   */
  columnComment: string
  /**
   * 是否允许为空。
   *
   * @since 1.0.0
   */
  nullable: number
  /**
   * 是否主键。
   *
   * @since 1.0.0
   */
  primaryKey: number
  /**
   * 排序。
   *
   * @since 1.0.0
   */
  ordinalPosition: number
  /**
   * Java 属性类型。
   *
   * @since 1.0.0
   */
  javaType: string
  /**
   * Java 属性名。
   *
   * @since 1.0.0
   */
  javaField: string
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /**
   * 接口参数的示例值。
   *
   * @since 1.0.0
   */
  example: string
  /**
   * 是否为 Create 创建操作的字段。
   *
   * @since 1.0.0
   */
  createOperation: number
  /**
   * 是否为 Update 更新操作的字段。
   *
   * @since 1.0.0
   */
  updateOperation: number
  /**
   * 是否为 List 查询操作的字段。
   *
   * @since 1.0.0
   */
  listOperation: number
  /**
   * 列表操作条件。
   *
   * @since 1.0.0
   */
  listOperationCondition: string
  /**
   * 是否为 List 查询操作的返回字段。
   *
   * @since 1.0.0
   */
  listOperationResult: number
  /**
   * 显示类型。
   *
   * @since 1.0.0
   */
  htmlType: string
}

/**
 * 数据库表格数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type DatabaseTableVO = {
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 备注内容。
   *
   * @since 1.0.0
   */
  comment: string
}

/**
 * 代码生成预览数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CodegenPreviewVO = {
  /**
   * 文件路径。
   *
   * @since 1.0.0
   */
  filePath: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
}

/**
 * 管理端代码生成表和字段的修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CodegenUpdateReqVO = {
  /**
   * 表信息。
   *
   * @since 1.0.0
   */
  table: CodegenTableSaveReqVO
  /**
   * 表格列配置。
   *
   * @since 1.0.0
   */
  columns: CodegenColumnVO[]
}

/**
 * 查询列表代码生成表定义。
 *
 * @param dataSourceConfigId - 数据源配置编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getCodegenTableList = (dataSourceConfigId: EntityId) => {
  return request.get({ url: '/infra/codegen/table/list?dataSourceConfigId=' + dataSourceConfigId })
}

/**
 * 查询列表代码生成表定义。
 *
 * @param params - 查询条件和分页参数
 * @returns 请求成功后返回当前页的记录和总数
 * @since 1.0.0
 */
export const getCodegenTablePage = (params: PageParam) => {
  return request.get({ url: '/infra/codegen/table/page', params })
}

/**
 * 查询详情代码生成表定义。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回详情代码生成表定义
 * @since 1.0.0
 */
export const getCodegenTable = (id: EntityId) => {
  return request.get<CodegenUpdateReqVO>({ url: '/infra/codegen/detail?tableId=' + id })
}

/**
 * 修改代码生成表定义。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateCodegenTable = (data: CodegenUpdateReqVO) => {
  return request.put({ url: '/infra/codegen/update', data })
}

/**
 * 基于数据库的表结构，同步数据库的表和字段定义。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const syncCodegenFromDB = (id: EntityId) => {
  return request.put({ url: '/infra/codegen/sync-from-db?tableId=' + id })
}

/**
 * 预览生成代码。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const previewCodegen = (id: EntityId) => {
  return request.get({ url: '/infra/codegen/preview?tableId=' + id })
}

/**
 * 下载生成代码。
 *
 * @param id - 目标记录编号
 * @returns 可供浏览器保存的文件内容
 * @since 1.0.0
 */
export const downloadCodegen = (id: EntityId) => {
  return request.download({ url: '/infra/codegen/download?tableId=' + id })
}

/**
 * 获得表定义。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSchemaTableList = (params) => {
  return request.get({ url: '/infra/codegen/db/table/list', params })
}

/**
 * 基于数据库的表结构，创建代码生成器的表定义。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const createCodegenList = (data) => {
  return request.post({ url: '/infra/codegen/create-list', data })
}

/**
 * 删除代码生成表定义。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteCodegenTable = (id: EntityId) => {
  return request.delete({ url: '/infra/codegen/delete?tableId=' + id })
}

/**
 * 批量删除代码生成表定义。
 *
 * @param ids - 编号集合
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const deleteCodegenTableList = (ids: EntityId[]) => {
  return request.delete({ url: '/infra/codegen/delete-list', params: { tableIds: ids.join(',') } })
}
