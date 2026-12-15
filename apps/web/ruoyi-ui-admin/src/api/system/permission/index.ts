import request from '@/config/axios'

/**
 * 管理端赋予用户角色。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface PermissionAssignUserRoleReqVO {
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId
  /**
   * 角色编号集合。
   *
   * @since 1.0.0
   */
  roleIds: EntityId[]
}

/**
 * 管理端赋予角色菜单。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface PermissionAssignRoleMenuReqVO {
  /**
   * 角色编号。
   *
   * @since 1.0.0
   */
  roleId: EntityId
  /**
   * 菜单编号集合。
   *
   * @since 1.0.0
   */
  menuIds: EntityId[]
}

/**
 * 管理端赋予角色数据权限。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface PermissionAssignRoleDataScopeReqVO {
  /**
   * 角色编号。
   *
   * @since 1.0.0
   */
  roleId: EntityId
  /**
   * 数据范围。
   *
   * @since 1.0.0
   */
  dataScope: number
  /**
   * 数据范围(指定部门数组)
   *
   * @since 1.0.0
   */
  dataScopeDeptIds: EntityId[]
}

/**
 * 查询角色拥有的菜单权限。
 *
 * @param roleId - 角色编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getRoleMenuList = async (roleId: EntityId) => {
  return await request.get({ url: '/system/permission/list-role-menus?roleId=' + roleId })
}

/**
 * 赋予角色菜单权限。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const assignRoleMenu = async (data: PermissionAssignRoleMenuReqVO) => {
  return await request.post({ url: '/system/permission/assign-role-menu', data })
}

/**
 * 赋予角色数据权限。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const assignRoleDataScope = async (data: PermissionAssignRoleDataScopeReqVO) => {
  return await request.post({ url: '/system/permission/assign-role-data-scope', data })
}

/**
 * 查询用户拥有的角色数组。
 *
 * @param userId - 用户编号
 * @returns 请求成功后返回符合条件的记录列表
 * @since 1.0.0
 */
export const getUserRoleList = async (userId: EntityId) => {
  return await request.get({ url: '/system/permission/list-user-roles?userId=' + userId })
}

/**
 * 赋予用户角色。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回接口响应数据
 * @since 1.0.0
 */
export const assignUserRole = async (data: PermissionAssignUserRoleReqVO) => {
  return await request.post({ url: '/system/permission/assign-user-role', data })
}
