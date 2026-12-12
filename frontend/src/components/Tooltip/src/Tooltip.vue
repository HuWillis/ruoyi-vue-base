<script lang="ts" setup>
defineOptions({ name: 'Tooltip' })

defineProps({
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title: { type: String, default: '' },
  /**
   * 提示内容。
   *
   * @since 1.0.0
   */
  message: { type: String, default: '' },
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon: { type: String, default: 'ep:question-filled' }
})
</script>
<template>
  <span>{{ title }}</span>
  <ElTooltip :content="message" placement="top">
    <Icon :icon="icon" class="relative top-1px ml-1px" />
  </ElTooltip>
</template>
