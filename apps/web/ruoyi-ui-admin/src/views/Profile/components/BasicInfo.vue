<template>
  <el-form ref="formRef" :label-width="200" :model="formData" :rules="rules" @submit.prevent>
    <el-form-item :label="t('profile.user.nickname')" prop="nickname">
      <el-input
        v-model="formData.nickname"
        :placeholder="t('common.inputText') + t('profile.user.nickname')"
        clearable
      />
    </el-form-item>
    <el-form-item :label="t('profile.user.mobile')" prop="mobile">
      <el-input
        v-model="formData.mobile"
        :placeholder="t('common.inputText') + t('profile.user.mobile')"
        clearable
      />
    </el-form-item>
    <el-form-item :label="t('profile.user.email')" prop="email">
      <el-input
        v-model="formData.email"
        :placeholder="t('common.inputText') + t('profile.user.email')"
        clearable
      />
    </el-form-item>
    <el-form-item :label="t('profile.user.sex')" prop="sex">
      <el-radio-group v-model="formData.sex">
        <el-radio :value="1">{{ t('profile.user.man') }}</el-radio>
        <el-radio :value="2">{{ t('profile.user.woman') }}</el-radio>
      </el-radio-group>
    </el-form-item>
  </el-form>
  <div style="text-align: center">
    <el-button type="primary" @click="submit()">{{ t('common.save') }}</el-button>
    <el-button type="danger" @click="init()">{{ t('common.reset') }}</el-button>
  </div>
</template>
<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus'
import { cloneDeep } from 'lodash-es'
import {
  getUserProfile,
  updateUserProfile,
  UserProfileUpdateReqVO
} from '@/api/system/user/profile'
import { useUserStore } from '@/store/modules/user'

defineOptions({ name: 'BasicInfo' })

const { t } = useI18n()
const message = useMessage() // 消息弹窗
const userStore = useUserStore()

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  (e: 'success'): void
}>()

/**
 * 表单校验（提示文案在校验时按当前语言取值，不刷新切换语言后同样生效）
 *
 * @since 1.0.0
 */
const rules = reactive<FormRules>({
  nickname: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.rules.nickname'),
      trigger: 'blur'
    }
  ],
  email: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.rules.mail'),
      trigger: 'blur'
    },
    {
      type: 'email',
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.rules.truemail'),
      trigger: ['blur', 'change']
    }
  ],
  mobile: [
    {
      required: true,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.rules.phone'),
      trigger: 'blur'
    },
    {
      pattern: /^1[3-9]\d{9}$/,
      /**
       * 生成当前操作对应的提示内容。
       *
       * @returns 生成当前操作对应的提示内容的结果
       * @since 1.0.0
       */
      message: () => t('profile.rules.truephone'),
      trigger: 'blur'
    }
  ]
})
/**
 * 当前编辑的表单数据。
 *
 * @since 1.0.0
 */
const formData = ref<Recordable>({
  nickname: '',
  mobile: '',
  email: '',
  sex: 0
})
/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref<FormInstance>()

// 监听 userStore 中头像的变化，同步更新表单数据
watch(
  () => userStore.getUser.avatar,
  (newAvatar) => {
    if (newAvatar) {
      formData.value.avatar = newAvatar
    }
  }
)

/**
 * 提交当前编辑内容。
 *
 * @since 1.0.0
 */
const submit = () => {
  const elForm = unref(formRef)
  if (!elForm) return
  elForm.validate(async (valid) => {
    if (valid) {
      const data = formData.value as UserProfileUpdateReqVO
      await updateUserProfile(data)
      message.success(t('common.updateSuccess'))
      const profile = await init()
      await userStore.setUserNicknameAction(profile.nickname)
      // 发送成功事件
      emit('success')
    }
  })
}

/**
 * 初始化当前组件所需的数据。
 *
 * @returns 异步操作完成后的结果
 * @since 1.0.0
 */
const init = async () => {
  const res = await getUserProfile()
  // 合并接口返回的全部字段（隔离接口对象，避免编辑时改动原数据）
  Object.assign(formData.value, cloneDeep(res))
  return res
}

onMounted(async () => {
  await init()
})
</script>
