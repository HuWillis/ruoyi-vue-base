import { Ref } from 'vue'

/**
 * 登录页当前所处的认证步骤。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum LoginStateEnum {
  /**
   * 登录。
   *
   * @since 1.0.0
   */
  LOGIN,
  /**
   * 注册。
   *
   * @since 1.0.0
   */
  REGISTER,
  /**
   * 重置密码。
   *
   * @since 1.0.0
   */
  RESET_PASSWORD,
  /**
   * 手机号。
   *
   * @since 1.0.0
   */
  MOBILE,
  /**
   * 二维码。
   *
   * @since 1.0.0
   */
  QR_CODE,
  /**
   * 单点登录。
   *
   * @since 1.0.0
   */
  SSO
}

const currentState = ref(LoginStateEnum.LOGIN)

/**
 * 提供登录状态。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useLoginState() {
  /**
   * 设置登录状态。
   *
   * @param state - 当前状态
   * @since 1.0.0
   */
  function setLoginState(state: LoginStateEnum) {
    currentState.value = state
  }
  const getLoginState = computed(() => currentState.value)

  /**
   * 处理 BackLogin 事件。
   *
   * @since 1.0.0
   */
  function handleBackLogin() {
    setLoginState(LoginStateEnum.LOGIN)
  }

  return {
    setLoginState,
    getLoginState,
    handleBackLogin
  }
}

/**
 * 登录、注册、第三方登录成功后的跳转目标：只接受站内绝对路径（以 / 开头且不是 // 协议相对地址），。
 * 其它值（空、非字符串如路由 query 的数组、相对路径、外部地址）回到首页。返回字符串，由 router.push 按原样解析 query、hash
 *
 * @param redirect - 重定向地址
 * @returns 处理后的文本
 * @since 1.0.0
 */
export function resolveLoginRedirect(redirect: unknown): string {
  return typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')
    ? redirect
    : '/'
}

/**
 * 提供表单有效。
 *
 * @typeParam T - 输入数据的类型
 * @param formRef - 表单引用
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useFormValid<T extends Object = any>(formRef: Ref<any>) {
  /**
   * 校验表单中已填写的数据。
   *
   * @returns 表单是否通过校验
   * @since 1.0.0
   */
  async function validForm() {
    const form = unref(formRef)
    if (!form) return
    const data = await form.validate()
    return data as T
  }

  return {
    validForm
  }
}
