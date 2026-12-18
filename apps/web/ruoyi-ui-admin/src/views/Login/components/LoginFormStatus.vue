<template>
  <div v-loading="!error" class="min-h-120px text-center" role="status">
    <template v-if="error">
      <p>{{ t('sys.api.networkExceptionMsg') }}</p>
      <el-button v-if="getLoginState !== LoginStateEnum.SSO" @click="handleBackLogin">
        {{ t('login.backLogin') }}
      </el-button>
      <el-button type="primary" @click="reload">{{ t('common.reload') }}</el-button>
    </template>
  </div>
</template>

<script setup lang="ts">
import { LoginStateEnum, useLoginState } from './useLogin'

defineProps<{
  /** 异步登录表单加载失败时由 Vue 传入，加载中为空。 */
  error?: Error
}>()
const { t } = useI18n()
const { getLoginState, handleBackLogin } = useLoginState()
const reload = () => window.location.reload()
</script>
