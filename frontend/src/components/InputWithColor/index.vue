<template>
  <el-input v-model="modelValue" v-bind="$attrs">
    <template #append>
      <el-color-picker v-model="color" :predefine="PREDEFINE_COLORS" />
    </template>
  </el-input>
</template>

<script lang="ts" setup>
import { PREDEFINE_COLORS } from '@/utils/color'
import { useVModels } from '@vueuse/core'

/**
 * 带颜色选择器输入框
 */
defineOptions({ name: 'InputWithColor' })

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps({
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue: { type: String, default: '' },
  /**
   * 显示颜色。
   *
   * @since 1.0.0
   */
  color: { type: String, default: '' }
})
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue', 'update:color'])
const { modelValue, color } = useVModels(props, emit)
</script>
<style scoped lang="scss">
:deep(.el-input-group__append) {
  padding: 0;

  .el-color-picker__trigger {
    padding: 0;
    border-left: none;
    border-radius: 0 var(--el-input-border-radius) var(--el-input-border-radius) 0;
  }
}
</style>
