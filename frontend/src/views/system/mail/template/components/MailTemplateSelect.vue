<template>
  <el-select
    :model-value="modelValue"
    :placeholder="placeholder"
    :disabled="disabled"
    :loading="loading"
    class="w-full"
    filterable
    clearable
    @update:model-value="handleChange"
  >
    <el-option
      v-for="template in templateList"
      :key="template.id"
      :label="`${template.name}（${template.code}）`"
      :value="template.code"
    />
  </el-select>
</template>

<script setup lang="ts">
import { getSimpleMailTemplateList, type MailTemplateSimpleVO } from '@/api/system/mail/template'

/** 邮件模板下拉选择器 */
defineOptions({ name: 'MailTemplateSelect' })

withDefaults(
  defineProps<{
    /**
     * 是否禁用交互。
     *
     * @since 1.0.0
     */
    disabled?: boolean
    /**
     * 双向绑定的当前值。
     *
     * @since 1.0.0
     */
    modelValue?: string
    /**
     * 未填写时的输入提示。
     *
     * @since 1.0.0
     */
    placeholder?: string
  }>(),
  {
    disabled: false,
    modelValue: undefined,
    placeholder: '请选择邮件模板'
  }
)

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  (e: 'update:modelValue', value?: string): void
  (e: 'change', value?: string): void
}>()

/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)
const templateList = ref<MailTemplateSimpleVO[]>([])

/**
 * 同步用户修改后的值。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
const handleChange = (value?: string) => {
  emit('update:modelValue', value)
  emit('change', value)
}

/**
 * 查询可选模板列表。
 *
 * @since 1.0.0
 */
const getTemplateList = async () => {
  try {
    loading.value = true
    templateList.value = (await getSimpleMailTemplateList()) || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getTemplateList()
})
</script>
