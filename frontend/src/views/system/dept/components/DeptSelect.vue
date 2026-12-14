<template>
  <el-tree-select
    :model-value="modelValue"
    :data="deptTree"
    :props="defaultProps"
    :multiple="multiple"
    :disabled="disabled"
    :clearable="clearable"
    :filterable="filterable"
    :loading="loading"
    :placeholder="placeholder"
    check-strictly
    node-key="id"
    :render-after-expand="false"
    @update:model-value="handleChange"
  />
</template>

<script lang="ts" setup>
import { parseId, isIdType } from '@/utils/id'

import * as DeptApi from '@/api/system/dept'
import { defaultProps, handleTree } from '@/utils/tree'

defineOptions({ name: 'DeptSelect' })

withDefaults(
  defineProps<{
    /**
     * 双向绑定的当前值。
     *
     * @since 1.0.0
     */
    modelValue?: EntityId | EntityId[]
    /**
     * 多个。
     *
     * @since 1.0.0
     */
    multiple?: boolean
    /**
     * 是否禁用交互。
     *
     * @since 1.0.0
     */
    disabled?: boolean
    /**
     * 是否允许清空已选值。
     *
     * @since 1.0.0
     */
    clearable?: boolean
    /**
     * 是否启用 filterable。
     *
     * @since 1.0.0
     */
    filterable?: boolean
    /**
     * 未填写时的输入提示。
     *
     * @since 1.0.0
     */
    placeholder?: string
  }>(),
  {
    multiple: false,
    disabled: false,
    clearable: true,
    filterable: true,
    placeholder: '请选择部门'
  }
)

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  /**
   * 更新 modelValue 绑定值时传递的新值。
   *
   * @since 1.0.0
   */
  'update:modelValue': [value: EntityId | EntityId[] | undefined]
}>()

/**
 * 部门树。
 *
 * @since 1.0.0
 */
const deptTree = ref<Tree[]>([])
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)

/**
 * 同步用户修改后的值。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
const handleChange = (value: unknown) => {
  if (Array.isArray(value)) {
    emit('update:modelValue', value.map(parseId).filter(isIdType))
    return
  }
  emit('update:modelValue', parseId(value))
}

/**
 * 获得部门树。
 *
 * @since 1.0.0
 */
const getDeptTree = async () => {
  loading.value = true
  try {
    deptTree.value = handleTree(await DeptApi.getSimpleDeptList())
  } finally {
    loading.value = false
  }
}

/** 初始化 */
onMounted(() => {
  getDeptTree()
})
</script>
