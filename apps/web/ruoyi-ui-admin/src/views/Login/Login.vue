<template>
  <LoginLayout>
    <KeepAlive>
      <component :is="loginForms[getLoginState]" class="w-full" />
    </KeepAlive>
  </LoginLayout>
</template>

<script lang="ts" setup>
import LoginLayout from './components/LoginLayout.vue'
import { loginForms } from './components'
import { LoginStateEnum, provideLoginTenant, useLoginState } from './components/useLogin'

defineOptions({ name: 'Login' })

provideLoginTenant()
const route = useRoute()
const { getLoginState, setLoginState } = useLoginState()
watch(
  () => route.name,
  (name) => {
    if (name === 'SSOLogin') setLoginState(LoginStateEnum.SSO)
    if (name === 'Login') setLoginState(LoginStateEnum.LOGIN)
  },
  { immediate: true }
)
</script>
