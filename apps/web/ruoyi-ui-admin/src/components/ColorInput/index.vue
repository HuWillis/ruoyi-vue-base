<template>
  <el-input v-model="color">
    <template #prepend>
      <el-color-picker v-model="color" :predefine="PREDEFINE_COLORS" />
    </template>
  </el-input>
</template>

<script setup lang="ts">
import { PREDEFINE_COLORS } from '@/utils/color'

// 颜色输入框
defineOptions({ name: 'ColorInput' })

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
  modelValue: { type: String, default: '' }
})
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['update:modelValue'])
const color = computed({
  /**
   * 读取当前值。
   *
   * @returns 当前值
   * @since 1.0.0
   */
  get: () => {
    return props.modelValue
  },
  /**
   * 写入新的绑定值。
   *
   * @param val - 输入值
   * @since 1.0.0
   */
  set: (val: string) => {
    emit('update:modelValue', val)
  }
})
</script>

<style scoped lang="scss">
:deep(.el-input-group__prepend) {
  padding: 0;
}
</style>
