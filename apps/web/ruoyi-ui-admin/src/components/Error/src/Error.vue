<script lang="ts" setup>
import pageError from '@/assets/svgs/404.svg'
import networkError from '@/assets/svgs/500.svg'
import noPermission from '@/assets/svgs/403.svg'

defineOptions({ name: 'Error' })

/**
 * 错误映射表。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface ErrorMap {
  /**
   * 访问地址。
   *
   * @since 1.0.0
   */
  url: string
  /**
   * 提示内容。
   *
   * @since 1.0.0
   */
  message: string
  /**
   * 按钮文字。
   *
   * @since 1.0.0
   */
  buttonText: string
}

const { t } = useI18n()

/**
 * 文案随语言切换更新：不刷新页面切换语言后，错误页提示与按钮也使用新语言。
 *
 * @since 1.0.0
 */
const errorMap = computed<Record<string, ErrorMap>>(() => ({
  '404': {
    url: pageError,
    message: t('error.pageError'),
    buttonText: t('error.returnToHome')
  },
  '500': {
    url: networkError,
    message: t('error.networkError'),
    buttonText: t('error.returnToHome')
  },
  '403': {
    url: noPermission,
    message: t('error.noPermission'),
    buttonText: t('error.returnToHome')
  }
}))

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: {
    type: String,
    default: '404',
    /**
     * 校验输入并反馈不满足约束的原因。
     *
     * @param v - 输入值
     * @returns 输入是否满足校验规则
     * @since 1.0.0
     */
    validator: (v: string) => ['404', '500', '403'].includes(v)
  }
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['errorClick'])

/**
 * 向父组件发送 errorClick 事件。
 *
 * @since 1.0.0
 */
const btnClick = () => {
  emit('errorClick', props.type)
}
</script>

<template>
  <div class="flex justify-center">
    <div class="text-center">
      <img :src="errorMap[type].url" alt="" width="350" />
      <div class="text-14px text-[var(--el-color-info)]">{{ errorMap[type].message }}</div>
      <div class="mt-20px">
        <el-button type="primary" @click="btnClick">{{ errorMap[type].buttonText }}</el-button>
      </div>
    </div>
  </div>
</template>
