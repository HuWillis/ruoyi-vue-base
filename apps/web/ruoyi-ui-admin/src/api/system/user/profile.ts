import request from '@/config/axios'

/**
 * 个人信息数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface ProfileVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  /**
   * 部门。
   *
   * @since 1.0.0
   */
  dept: {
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
  }
  /**
   * 角色。
   *
   * @since 1.0.0
   */
  roles: {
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
  }[]
  /**
   * 所属岗位数组。
   *
   * @since 1.0.0
   */
  posts: {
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
  }[]
  /**
   * 电子邮箱。
   *
   * @since 1.0.0
   */
  email: string
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile: string
  /**
   * 性别。
   *
   * @since 1.0.0
   */
  sex: number
  /**
   * 头像地址。
   *
   * @since 1.0.0
   */
  avatar: string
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
   * 最近一次登录IP地址。
   *
   * @since 1.0.0
   */
  loginIp: string
  /**
   * 最近一次登录时间。
   *
   * @since 1.0.0
   */
  loginDate: Date
  /**
   * 创建时间。
   *
   * @since 1.0.0
   */
  createTime: Date
}

/**
 * 管理端用户个人信息更新。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface UserProfileUpdateReqVO {
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname?: string
  /**
   * 电子邮箱。
   *
   * @since 1.0.0
   */
  email?: string
  /**
   * 手机号码。
   *
   * @since 1.0.0
   */
  mobile?: string
  /**
   * 性别。
   *
   * @since 1.0.0
   */
  sex?: number
  /**
   * 头像地址。
   *
   * @since 1.0.0
   */
  avatar?: string
}

/**
 * 查询用户个人信息。
 *
 * @returns 请求成功后返回用户个人信息
 * @since 1.0.0
 */
export const getUserProfile = () => {
  return request.get({ url: '/system/user/profile/get' })
}

/**
 * 修改用户个人信息。
 *
 * @param data - 提交给接口的数据
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateUserProfile = (data: UserProfileUpdateReqVO) => {
  return request.put({ url: '/system/user/profile/update', data })
}

/**
 * 用户密码重置。
 *
 * @param oldPassword - 原始密码
 * @param newPassword - 新密码
 * @returns 请求成功后返回操作结果
 * @since 1.0.0
 */
export const updateUserPassword = (oldPassword: string, newPassword: string) => {
  return request.put({
    url: '/system/user/profile/update-password',
    data: {
      oldPassword: oldPassword,
      newPassword: newPassword
    }
  })
}
