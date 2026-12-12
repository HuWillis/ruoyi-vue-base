<template>
  <el-form ref="formRef" :model="password" :rules="rules" :label-width="200">
    <el-form-item :label="t('profile.password.oldPassword')" prop="oldPassword">
      <InputPassword v-model="password.oldPassword" />
    </el-form-item>
    <el-form-item :label="t('profile.password.newPassword')" prop="newPassword">
      <InputPassword v-model="password.newPassword" strength />
    </el-form-item>
    <el-form-item :label="t('profile.password.confirmPassword')" prop="confirmPassword">
      <InputPassword v-model="password.confirmPassword" strength />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="submit(formRef)">{{ t('common.save') }}</el-button>
      <el-button type="danger" @click="reset(formRef)">{{ t('common.reset') }}</el-button>
    </el-form-item>
  </el-form>
</template>
<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus'

import { InputPassword } from '@/components/InputPassword'
import { updateUserPassword } from '@/api/system/user/profile'

defineOptions({ name: 'ResetPwd' })

const { t } = useI18n()
const message = useMessage()
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref<FormInstance>()
const password = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 判断两次输入的密码是否匹配。
 *
 * @param _rule - 规则
 * @param value - 当前取值
 * @returns 确认密码是否匹配
 * @since 1.0.0
 */
const equalToPassword = (_rule, value) => {
  if (password.newPassword !== value) {
    return Promise.reject(new Error(t('profile.password.diffPwd')))
  }
  return Promise.resolve()
}

/**
 * 提示文案在校验时按当前语言取值，不刷新切换语言后同样生效。
 *
 * @since 1.0.0
 */
const rules = reactive<FormRules>({
  oldPassword: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.password.oldPwdMsg'),
      trigger: 'blur'
    },
    {
      min: 4,
      max: 16,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.password.pwdRules'),
      trigger: 'blur'
    }
  ],
  newPassword: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.password.newPwdMsg'),
      trigger: 'blur'
    },
    {
      min: 4,
      max: 16,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.password.pwdRules'),
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.password.cfPwdMsg'),
      trigger: 'blur'
    },
    { required: true, validator: equalToPassword, trigger: 'blur' }
  ]
})

/**
 * 提交当前编辑内容。
 *
 * @param formEl - 表单El
 * @since 1.0.0
 */
const submit = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      await updateUserPassword(password.oldPassword, password.newPassword)
      message.success(t('common.updateSuccess'))
    }
  })
}

/**
 * 恢复初始状态。
 *
 * @param formEl - 表单El
 * @since 1.0.0
 */
const reset = (formEl: FormInstance | undefined) => {
  if (!formEl) return
  formEl.resetFields()
}
</script>
