<template>
  <el-form
    v-show="getShow"
    ref="formLogin"
    :model="loginData.loginForm"
    :rules="LoginRules"
    class="login-form"
    label-position="top"
    label-width="120px"
    size="large"
  >
    <LoginFormTitle class="login-heading" />
    <el-form-item v-if="loginData.tenantEnable === 'true'" prop="tenantName">
      <el-input
        v-model="loginData.loginForm.tenantName"
        :aria-label="t('login.tenantname')"
        :placeholder="t('login.tenantNamePlaceholder')"
        :prefix-icon="iconHouse"
      />
    </el-form-item>
    <el-form-item prop="username">
      <el-input
        v-model="loginData.loginForm.username"
        :aria-label="t('login.username')"
        :placeholder="t('login.usernamePlaceholder')"
        autocomplete="username"
        :prefix-icon="iconAvatar"
      />
    </el-form-item>
    <el-form-item prop="password">
      <el-input
        v-model="loginData.loginForm.password"
        :aria-label="t('login.password')"
        :placeholder="t('login.passwordPlaceholder')"
        autocomplete="current-password"
        :prefix-icon="iconLock"
        show-password
        type="password"
        @keyup.enter.stop="getCode()"
      />
    </el-form-item>
    <div class="login-options">
      <el-checkbox v-model="loginData.loginForm.rememberMe">
        {{ t('login.remember') }}
      </el-checkbox>
      <el-button link type="primary" @click="setLoginState(LoginStateEnum.RESET_PASSWORD)">
        {{ t('login.forgetPassword') }}
      </el-button>
    </div>
    <el-button :loading="loginLoading" class="w-full" type="primary" @click="getCode()">
      {{ t('login.login') }}
    </el-button>
    <Verify
      v-if="loginData.captchaEnable === 'true'"
      ref="verify"
      :captchaType="captchaType"
      :imgSize="{ width: '400px', height: '200px' }"
      mode="pop"
      @success="handleLogin"
    />
    <div class="login-actions">
      <el-button @click="setLoginState(LoginStateEnum.MOBILE)">
        {{ t('login.btnMobile') }}
      </el-button>
      <el-button @click="handleQrcodeLogin">
        {{ t('login.btnQRCode') }}
      </el-button>
      <el-button @click="setLoginState(LoginStateEnum.REGISTER)">
        {{ t('login.btnRegister') }}
      </el-button>
    </div>
    <el-divider>{{ t('login.otherLogin') }}</el-divider>
    <div class="social-options">
      <button
        v-for="item in socialList"
        :key="item.icon"
        type="button"
        :style="{ color: item.color }"
        :aria-label="t(item.label)"
        :title="t(item.label)"
        @click="doSocialLogin(item.type)"
      >
        <Icon :icon="item.icon" :size="30" aria-hidden="true" />
      </button>
    </div>
  </el-form>
</template>

<script lang="ts" setup>
import { ElLoading } from 'element-plus'
import LoginFormTitle from './LoginFormTitle.vue'
import type { RouteLocationNormalizedLoaded } from 'vue-router'

import { useIcon } from '@/hooks/web/useIcon'

import * as authUtil from '@/utils/auth'
import { buildSocialRedirectUri } from '@/utils/social'
import * as LoginApi from '@/api/login'
import { LoginStateEnum, resolveLoginRedirect, useFormValid, useLoginState } from './useLogin'

defineOptions({ name: 'LoginForm' })

const { t } = useI18n()
const message = useMessage()
const iconHouse = useIcon({ icon: 'ep:house' })
const iconAvatar = useIcon({ icon: 'ep:avatar' })
const iconLock = useIcon({ icon: 'ep:lock' })
const formLogin = ref()
const { validForm } = useFormValid(formLogin)
const { setLoginState, getLoginState } = useLoginState()
const { currentRoute, push, resolve } = useRouter()
const redirect = ref<string>('')
const loginLoading = ref(false)
const verify = ref()
/**
 * blockPuzzle 滑块 clickWord 点击文字 pictureWord 文字验证码。
 *
 * @since 1.0.0
 */
const captchaType = ref('blockPuzzle')

const getShow = computed(() => unref(getLoginState) === LoginStateEnum.LOGIN)

const LoginRules = {
  tenantName: [required],
  username: [required],
  password: [required]
}
const loginData = reactive({
  isShowPassword: false,
  captchaEnable: import.meta.env.VITE_APP_CAPTCHA_ENABLE,
  tenantEnable: import.meta.env.VITE_APP_TENANT_ENABLE,
  loginForm: {
    tenantName: import.meta.env.VITE_APP_DEFAULT_LOGIN_TENANT || '',
    username: import.meta.env.VITE_APP_DEFAULT_LOGIN_USERNAME || '',
    password: import.meta.env.VITE_APP_DEFAULT_LOGIN_PASSWORD || '',
    captchaVerification: '',
    rememberMe: true // 默认记录我。如果不需要，可手动修改
  }
})

const socialList = [
  { icon: 'ant-design:wechat-filled', label: 'login.wechatLogin', color: '#07c160', type: 30 },
  {
    icon: 'ant-design:dingtalk-circle-filled',
    label: 'login.dingTalkLogin',
    color: '#0089ff',
    type: 20
  },
  {
    icon: 'ant-design:github-filled',
    label: 'login.githubLogin',
    color: 'var(--github-color)',
    type: 0
  },
  { icon: 'ant-design:alipay-circle-filled', label: 'login.alipayLogin', color: '#1677ff', type: 0 }
]

// 登录进行中的同步锁：Enter 与点击、验证码 success 重复回调只触发一次登录；
// 不复用 loginLoading，避免社交登录失败未复位 loginLoading 时阻塞账号登录
let loginPending = false
/**
 * 获取验证码。
 *
 * @since 1.0.0
 */
const getCode = async () => {
  if (loginPending) {
    return
  }
  // 情况一，未开启：则直接登录
  if (loginData.captchaEnable === 'false') {
    await handleLogin({})
  } else {
    // 情况二，已开启：则展示验证码；只有完成验证码的情况，才进行登录
    // 弹出验证码
    verify.value.show()
  }
}
/**
 * 读取当前租户编号。
 *
 * @since 1.0.0
 */
const getTenantId = async () => {
  if (loginData.tenantEnable === 'true') {
    const res = await LoginApi.getTenantIdByName(loginData.loginForm.tenantName)
    authUtil.setTenantId(res)
  }
}
/**
 * 扫码登录与账号登录一样，先确定租户。
 *
 * @since 1.0.0
 */
const handleQrcodeLogin = async () => {
  await getTenantId()
  setLoginState(LoginStateEnum.QR_CODE)
}
/**
 * 记住我。
 *
 * @since 1.0.0
 */
const getLoginFormCache = () => {
  const loginForm = authUtil.getLoginForm()
  if (loginForm) {
    loginData.loginForm = {
      ...loginData.loginForm,
      username: loginForm.username ? loginForm.username : loginData.loginForm.username,
      rememberMe: loginForm.rememberMe,
      tenantName: loginForm.tenantName ? loginForm.tenantName : loginData.loginForm.tenantName
    }
  }
}
/**
 * 根据域名，获得租户信息。
 *
 * @since 1.0.0
 */
const getTenantByWebsite = async () => {
  if (loginData.tenantEnable === 'true') {
    const website = location.host
    const res = await LoginApi.getTenantByWebsite(website)
    if (res) {
      loginData.loginForm.tenantName = res.name
      authUtil.setTenantId(res.id)
    }
  }
}
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref()
/**
 * 登录。
 *
 * @param params - 请求参数
 * @since 1.0.0
 */
const handleLogin = async (params: any) => {
  if (loginPending) {
    return
  }
  loginPending = true
  loginLoading.value = true
  try {
    await getTenantId()
    const data = await validForm()
    if (!data) {
      return
    }
    const loginDataLoginForm = { ...loginData.loginForm }
    loginDataLoginForm.captchaVerification = params.captchaVerification
    const res = await LoginApi.login(loginDataLoginForm)
    if (!res) {
      return
    }
    loading.value = ElLoading.service({
      lock: true,
      text: '正在加载系统中...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
    if (loginDataLoginForm.rememberMe) {
      authUtil.setLoginForm(loginDataLoginForm)
    } else {
      authUtil.removeLoginForm()
    }
    authUtil.setToken(res)
    if (!redirect.value) {
      redirect.value = '/'
    }
    // 判断是否为SSO登录
    if (redirect.value.indexOf('sso') !== -1) {
      window.location.href = window.location.href.replace('/login?redirect=', '')
    } else {
      // 整串交给路由解析，原样保留 query、hash（{ path } 形式会丢弃 query 并重复编码 hash）；只接受站内绝对路径
      await push(resolveLoginRedirect(redirect.value))
    }
  } finally {
    loginPending = false
    loginLoading.value = false
    // 校验失败、接口无返回或异常时，尚未创建 loading 实例
    loading.value?.close()
    loading.value = undefined
  }
}

/**
 * 社交登录。
 *
 * @param type - 类型标识
 * @since 1.0.0
 */
const doSocialLogin = async (type: number) => {
  if (type === 0) {
    message.error('此方式未配置')
  } else {
    loginLoading.value = true
    if (loginData.tenantEnable === 'true') {
      // 尝试先通过 tenantName 获取租户
      await getTenantId()
      // 如果获取不到，则需要弹出提示，进行处理
      if (!authUtil.getTenantId()) {
        try {
          const data = await message.prompt('请输入租户名称', t('common.reminder'))
          if (data?.action !== 'confirm') throw 'cancel'
          const res = await LoginApi.getTenantIdByName(data.value)
          authUtil.setTenantId(res)
        } catch (error) {
          if (error === 'cancel') return
        } finally {
          loginLoading.value = false
        }
      }
    }
    // 计算 redirectUri
    // 注意: type、redirect 需要先 encode 一次，否则钉钉回调会丢失。
    // 配合 social-login.vue#getUrlValue() 使用
    const redirectUri = buildSocialRedirectUri(resolve('/social-login').href, {
      type,
      redirect: redirect.value || '/'
    })

    // 进行跳转
    window.location.href = await LoginApi.socialAuthRedirect(type, encodeURIComponent(redirectUri))
  }
}
// 取消记住我时，立即清除已缓存的登录信息
watch(
  () => loginData.loginForm.rememberMe,
  (rememberMe) => {
    if (!rememberMe) {
      authUtil.removeLoginForm()
    }
  }
)
watch(
  () => currentRoute.value,
  (route: RouteLocationNormalizedLoaded) => {
    redirect.value = route?.query?.redirect as string
  },
  {
    immediate: true
  }
)
onMounted(() => {
  getLoginFormCache()
  getTenantByWebsite()
})
</script>

<style lang="scss" scoped>
.login-heading {
  margin: 0 0 clamp(25px, 2.62vw, 34px);
  font-size: clamp(26px, 2.76vw, 32px);
  line-height: 1.3;
}

.login-options {
  display: flex;
  margin: -8px 0 7px;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;

  .el-checkbox {
    margin-right: 0;
  }

  .el-button {
    padding-inline: 0;
    font-size: 14px;
  }
}

.login-actions {
  display: grid;
  margin-top: var(--login-gap);
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: clamp(5px, 0.7vw, 9px);

  .el-button {
    height: auto;
    padding: 7px 3px;
    margin: 0;
    font-size: clamp(13px, 1.3vw, 15px);
    line-height: 1.3;
    white-space: normal;
    text-wrap: balance;

    &:not(:hover, :focus-visible) {
      color: var(--login-muted);
      background: var(--login-card);
      border-color: var(--login-line);
    }
  }
}

.el-divider {
  margin: clamp(35px, 4vw, 48px) 0 16px;
  border-color: var(--login-line);
}

.social-options {
  --github-color: #000;

  display: flex;
  justify-content: space-between;

  .dark & {
    --github-color: #fff;
  }

  button {
    display: grid;
    width: 44px;
    height: 44px;
    padding: 0;
    cursor: pointer;
    background: none;
    border: 0;
    border-radius: 50%;
    place-items: center;

    &:hover,
    &:focus-visible {
      background: color-mix(in srgb, currentcolor 10%, transparent);
    }
  }
}

@media (width <= 390px) {
  .login-actions .el-button,
  .login-options .el-button,
  .login-options :deep(.el-checkbox__label) {
    font-size: 12px;
  }
}
</style>
