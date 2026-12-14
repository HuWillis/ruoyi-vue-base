<template>
  <ContentWrap :bodyStyle="{ padding: '20px 16px' }">
    <SimpleProcessDesigner
      :model-form-id="modelFormId"
      :model-form-type="modelFormType"
      :start-user-ids="startUserIds"
      :start-dept-ids="startDeptIds"
      @success="handleSuccess"
      ref="designerRef"
    />
  </ContentWrap>
</template>
<script setup lang="ts">
import { SimpleProcessDesigner } from '@/components/SimpleProcessDesignerV2/src/'

defineOptions({
  name: 'SimpleModelDesign'
})

defineProps<{
  /**
   * 模型名称。
   *
   * @since 1.0.0
   */
  modelName?: string
  /**
   * 模型表单编号。
   *
   * @since 1.0.0
   */
  modelFormId?: EntityId
  /**
   * 模型表单类型。
   *
   * @since 1.0.0
   */
  modelFormType?: number
  /**
   * 可发起用户编号数组。
   *
   * @since 1.0.0
   */
  startUserIds?: EntityId[]
  /**
   * 可发起部门编号数组。
   *
   * @since 1.0.0
   */
  startDeptIds?: EntityId[]
}>()

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success'])

/**
 * 处理操作成功后的页面更新。
 *
 * @param data - 当前数据项
 * @since 1.0.0
 */
const handleSuccess = (data?: any) => {
  console.info('handleSuccess', data)
  if (data) {
    emit('success', data)
  }
}
</script>
<style lang="scss" scoped></style>
