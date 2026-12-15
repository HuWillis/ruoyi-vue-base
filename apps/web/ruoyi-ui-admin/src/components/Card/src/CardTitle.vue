<script lang="ts" setup>
defineComponent({
  name: 'CardTitle'
})

defineProps({
  /**
   * 显示标题。
   *
   * @since 1.0.0
   */
  title: {
    type: String,
    required: true
  }
})
</script>

<template>
  <span class="card-title">{{ title }}</span>
</template>

<style scoped lang="scss">
.card-title {
  font-size: 14px;
  font-weight: 600;

  &::before {
    position: relative;
    top: 8px;
    left: -5px;
    display: inline-block;
    width: 3px;
    height: 14px;
    //background-color: #105cfb;
    background: var(--el-color-primary);
    border-radius: 5px;
    content: '';
    transform: translateY(-50%);
  }
}
</style>
