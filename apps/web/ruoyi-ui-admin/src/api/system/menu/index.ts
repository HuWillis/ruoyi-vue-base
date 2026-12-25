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
  id: EntityId
  /**
   * 是否来自当前租户的自建导航。
   *
   * @since 1.0.0
   */
  tenantNavigation: boolean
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
  parentId: EntityId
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
 * 菜单保存字段。新增时由服务端分配编号，修改时另传原编号。
 *
 * @since 1.0.0
 */
export type MenuSaveVO = Omit<MenuVO, 'id' | 'tenantNavigation' | 'createTime'>

/**
 * 从详情或树表行中提取可修改字段，排除下级树和服务端只读属性。
 *
 * @param menu - 菜单详情或列表中的节点
 * @returns 已有菜单的编号及保存字段，保留原始编号精度
 * @since 1.0.0
 */
export const toMenuUpdate = (menu: MenuVO): MenuSaveVO & { id: EntityId } => ({
  id: menu.id,
  name: menu.name,
  permission: menu.permission,
  type: menu.type,
  sort: menu.sort,
  parentId: menu.parentId,
  path: menu.path,
  icon: menu.icon,
  component: menu.component,
  componentName: menu.componentName,
  status: menu.status,
  visible: menu.visible,
  keepAlive: menu.keepAlive,
  alwaysShow: menu.alwaysShow
})

/**
 * 查询当前租户的精简菜单，排除停用菜单及其下级。
 *
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getSimpleMenusList = () => {
  return request.get<Pick<MenuVO, 'id' | 'name' | 'parentId' | 'type'>[]>({
    url: '/system/menu/simple-list'
  })
}

/**
 * 查询菜单列表。
 *
 * @param params - 接口查询参数
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getMenuList = (params) => {
  return request.get<MenuVO[]>({ url: '/system/menu/list', params })
}

/**
 * 获取菜单详情。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回菜单详情，记录不存在时返回 null
 * @since 1.0.0
 */
export const getMenu = (id: EntityId) => {
  return request.get<MenuVO | null>({ url: '/system/menu/get?id=' + id })
}

/**
 * 新增菜单。
 *
 * @param data - 待保存的菜单信息
 * @returns 创建成功后返回新菜单编号
 * @since 1.0.0
 */
export const createMenu = (data: MenuSaveVO) => {
  return request.post<EntityId>({ url: '/system/menu/create', data })
}

/**
 * 修改菜单。
 *
 * @param data - 原菜单编号及修改后的信息
 * @returns 保存成功时返回 true
 * @since 1.0.0
 */
export const updateMenu = (data: MenuSaveVO & { id: EntityId }) => {
  return request.put<boolean>({ url: '/system/menu/update', data })
}

/**
 * 删除菜单。
 *
 * @param id - 目标记录编号
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const deleteMenu = (id: EntityId) => {
  return request.delete({ url: '/system/menu/delete?id=' + id })
}
