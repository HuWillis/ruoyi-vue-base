<template>
  <el-cascader
    v-loading="loading"
    :model-value="modelValue"
    :options="areaTree"
    :props="cascaderProps"
    :disabled="disabled"
    :clearable="clearable"
    :filterable="filterable"
    :placeholder="placeholder"
    :show-all-levels="showAllLevels"
    @update:model-value="handleChange"
  />
</template>

<script lang="ts" setup>
import type { CascaderNode, CascaderOption } from 'element-plus'

import * as AreaApi from '@/api/system/area'
import { defaultProps } from '@/utils/tree'

defineOptions({ name: 'AreaSelect' })

const props = withDefaults(
  defineProps<{
    /**
     * 双向绑定的当前值。
     *
     * @since 1.0.0
     */
    modelValue?: number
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
     * 是否启用 checkStrictly。
     *
     * @since 1.0.0
     */
    checkStrictly?: boolean
    /**
     * 是否启用 showAllLevels。
     *
     * @since 1.0.0
     */
    showAllLevels?: boolean
    /**
     * 允许选择的层级。
     *
     * @since 1.0.0
     */
    selectableLevels?: number[]
    /**
     * 未填写时的输入提示。
     *
     * @since 1.0.0
     */
    placeholder?: string
  }>(),
  {
    disabled: false,
    clearable: true,
    filterable: true,
    checkStrictly: false,
    showAllLevels: true,
    placeholder: '请选择地区'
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
  'update:modelValue': [value: number | undefined]
}>()

/**
 * 地区树。
 *
 * @since 1.0.0
 */
const areaTree = ref<Tree[]>([])
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)

/**
 * 级联选择器配置。
 *
 * @since 1.0.0
 */
const cascaderProps = computed(() => ({
  ...defaultProps,
  checkStrictly: props.checkStrictly,
  ...(props.selectableLevels
    ? {
        /**
         * 判断当前控件是否禁用。
         *
         * @param _data - 数据
         * @param node - 当前节点
         * @returns 判断当前控件是否禁用的结果
         * @since 1.0.0
         */
        disabled: (_data: CascaderOption, node: CascaderNode) =>
          !props.selectableLevels?.includes(node.level)
      }
    : {}),
  emitPath: false
}))

/**
 * 同步用户修改后的值。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
const handleChange = (value: unknown) => {
  emit('update:modelValue', typeof value === 'number' ? value : undefined)
}

/**
 * 获得地区树。
 *
 * @since 1.0.0
 */
const getAreaTree = async () => {
  loading.value = true
  try {
    areaTree.value = await AreaApi.getAreaTree()
  } finally {
    loading.value = false
  }
}

/** 初始化 */
onMounted(() => {
  getAreaTree()
})
</script>
