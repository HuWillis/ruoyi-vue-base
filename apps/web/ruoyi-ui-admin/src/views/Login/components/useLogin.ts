import type { InjectionKey, Ref } from 'vue'
import { getTenantByWebsite, getTenantIdByName } from '@/api/login'
import { getLoginForm, setTenantId } from '@/utils/auth'

const tenantKey: InjectionKey<{
  name: Ref<string>
  resolveId: () => ReturnType<typeof getTenantIdByName>
}> = Symbol('loginTenant')

/**
 * 登录页内共享租户名。域名查询只执行一次，迟到的响应不能覆盖用户输入或离开页面后的租户。
 *
 * @since 1.0.0
 */
export function provideLoginTenant() {
  const name = ref<string>(
    getLoginForm()?.tenantName || import.meta.env.VITE_APP_DEFAULT_LOGIN_TENANT || ''
  )
  let active = true
  let allowDefault = true
  provide(tenantKey, {
    name,
    async resolveId() {
      // 用户已提交时，不再让迟到的域名默认值改变本次请求的租户。
      allowDefault = false
      const submitted = name.value
      const id = await getTenantIdByName(submitted)
      if (!active || name.value !== submitted) throw new Error('租户已变更，请重新提交')
      return id
    }
  })
  if (import.meta.env.VITE_APP_TENANT_ENABLE !== 'true') return
  watch(
    name,
    () => {
      allowDefault = false
    },
    { flush: 'sync', once: true }
  )
  onBeforeUnmount(() => {
    active = false
  })
  onMounted(async () => {
    const tenant = await getTenantByWebsite(location.host)
    if (active && allowDefault && tenant) {
      name.value = tenant.name
      setTenantId(tenant.id)
    }
  })
}

/**
 * 读取本次登录的租户输入。提交时仍由服务端按名称确认租户编号。
 *
 * @returns 共享租户名与提交时按名称查询租户编号的方法
 * @since 1.0.0
 */
export function useLoginTenant() {
  const tenant = inject(tenantKey)
  if (!tenant) throw new Error('登录表单缺少租户上下文')
  return tenant
}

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
