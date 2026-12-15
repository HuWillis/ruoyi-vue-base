<script setup lang="ts">
const { label } = defineProps({
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: {
    type: String,
    required: true
  },
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon: {
    type: String,
    required: false
  }
})
</script>

<template>
  <div class="cell-item">
    <Icon :icon="icon" v-if="icon" style="vertical-align: middle" :size="18" />
    {{ label }}
  </div>
</template>

<style scoped lang="scss">
.cell-item {
  display: inline;
}

.cell-item::after {
  content: ':';
}
</style>
