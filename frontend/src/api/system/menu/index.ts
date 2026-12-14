import request from '@/config/axios'

/**
 * 管理端登录用户的菜单信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface MenuVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: number
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 待校验的权限标识。
   *
   * @since 1.0.0
   */
  permission: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort: number
  /**
   * 上级节点编号。
   *
   * @since 1.0.0
   */
  parentId: number
  /**
   * 访问路径。
   *
   * @since 1.0.0
   */
  path: string
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon: string
  /**
   * 渲染使用的组件。
   *
   * @since 1.0.0
   */
  component: string
  /**
   * 组件名称。
   *
   * @since 1.0.0
   */
  componentName?: string
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status: number
  /**
   * 是否可见。
   *
   * @since 1.0.0
   */
  visible: boolean
  /**
   * 切换页面时是否缓存组件实例。
   *
   * @since 1.0.0
   */
  keepAlive: boolean
  /**
   * 是否始终显示父级菜单。
   *
   * @since 1.0.0
   */
  alwaysShow?: boolean
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 查询菜单（精简）列表。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleMenusList = () => {
  return request.get({ url: '/system/menu/simple-list' })
}

/**
 * 查询菜单列表。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getMenuList = (params) => {
  return request.get({ url: '/system/menu/list', params })
}

/**
 * 获取菜单详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回菜单详情
 * @since 1.0.0
 */
export const getMenu = (id: number) => {
  return request.get({ url: '/system/menu/get?id=' + id })
}

/**
 * 新增菜单。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const createMenu = (data: MenuVO) => {
  return request.post({ url: '/system/menu/create', data })
}

/**
 * 修改菜单。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateMenu = (data: MenuVO) => {
  return request.put({ url: '/system/menu/update', data })
}

/**
 * 删除菜单。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteMenu = (id: number) => {
  return request.delete({ url: '/system/menu/delete?id=' + id })
}

/**
 * 租户自建导航的编号下界，与后端 TenantNavigationService 的独立编号段一致。
 *
 * @since 1.0.0
 */
export const TENANT_MENU_START = 1_000_000_000_000
