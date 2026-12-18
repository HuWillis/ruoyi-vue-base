import { defineAsyncComponent, type AsyncComponentLoader } from 'vue'
import LoginFormStatus from './LoginFormStatus.vue'
import LoginForm from './LoginForm.vue'
import { LoginStateEnum } from './useLogin'

const lazyForm = (loader: AsyncComponentLoader) =>
  defineAsyncComponent({
    loader,
    loadingComponent: LoginFormStatus,
    errorComponent: LoginFormStatus
  })

/**
 * 账号表单随入口并行加载，其余认证方式在首次切换时加载。
 *
 * @since 1.0.0
 */
export const loginForms = {
  [LoginStateEnum.LOGIN]: LoginForm,
  [LoginStateEnum.MOBILE]: lazyForm(() => import('./MobileForm.vue')),
  [LoginStateEnum.QR_CODE]: lazyForm(() => import('./QrCodeForm.vue')),
  [LoginStateEnum.REGISTER]: lazyForm(() => import('./RegisterForm.vue')),
  [LoginStateEnum.SSO]: lazyForm(() => import('./SSOLogin.vue')),
  [LoginStateEnum.RESET_PASSWORD]: lazyForm(() => import('./ForgetPasswordForm.vue'))
}
