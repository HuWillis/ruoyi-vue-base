/**
 * 账号登录需要的表单数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type UserLoginVO = {
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password: string
  /**
   * 验证码校验通过后返回的凭证。
   *
   * @since 1.0.0
   */
  captchaVerification: string
  /**
   * 社交类型。
   *
   * @since 1.0.0
   */
  socialType?: string
  /**
   * 社交编码。
   *
   * @since 1.0.0
   */
  socialCode?: string
  /**
   * 社交状态。
   *
   * @since 1.0.0
   */
  socialState?: string
}

/**
 * 认证成功后返回的令牌信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TokenType = {
  /**
   * 编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 访问令牌。
   *
   * @since 1.0.0
   */
  accessToken: string
  /**
   * 刷新令牌。
   *
   * @since 1.0.0
   */
  refreshToken: string
  /**
   * 用户编号。
   *
   * @since 1.0.0
   */
  userId: EntityId
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  userType: number
  /**
   * 客户端编号。
   *
   * @since 1.0.0
   */
  clientId: string
  /**
   * 过期时间。
   *
   * @since 1.0.0
   */
  expiresTime: number
}

/**
 * 用户资料与组织信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type UserVO = {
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
   * 所属部门编号。
   *
   * @since 1.0.0
   */
  deptId: EntityId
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
  loginDate: string
}

/**
 * 账号注册表单数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type RegisterVO = {
  /**
   * 租户名称。
   *
   * @since 1.0.0
   */
  tenantName: string
  /**
   * 用户账号。
   *
   * @since 1.0.0
   */
  username: string
  /**
   * 用户密码。
   *
   * @since 1.0.0
   */
  password: string
  /**
   * 验证码校验通过后返回的凭证。
   *
   * @since 1.0.0
   */
  captchaVerification: string
}
