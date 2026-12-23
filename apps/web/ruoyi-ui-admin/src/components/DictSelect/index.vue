<!-- 普通表单和表单设计器共用字典选项，已选停用项仅供回显。 -->
<template>
  <el-text v-if="hasIncompatibleCodes" type="warning" role="alert">
    部分字典编码与字段类型不匹配，已禁止选择。请核对字典或改用字符串类型。
  </el-text>
  <el-select
    v-if="selectType === 'select'"
    v-model="selectedValue"
    class="w-1/1"
    v-bind="attrs"
    :allow-create="false"
    @change="handleChange"
  >
    <el-option
      v-for="dict in displayOptions"
      :key="String(dict.value)"
      :disabled="dict.status === 1"
      :label="dict.label"
      :value="dict.value"
    />
  </el-select>
  <el-radio-group
    v-if="selectType === 'radio'"
    v-model="selectedValue"
    class="w-1/1"
    v-bind="attrs"
    @change="handleChange"
  >
    <el-radio
      v-for="dict in displayOptions"
      :key="String(dict.value)"
      :disabled="dict.status === 1"
      :value="dict.value"
    >
      {{ dict.label }}
    </el-radio>
  </el-radio-group>
  <el-checkbox-group
    v-if="selectType === 'checkbox'"
    v-model="selectedValue"
    class="w-1/1"
    v-bind="attrs"
    @change="handleChange"
  >
    <el-checkbox
      v-for="dict in displayOptions"
      :key="String(dict.value)"
      :disabled="dict.status === 1"
      :label="dict.label"
      :value="dict.value"
    />
  </el-checkbox-group>
  <el-button v-if="canRemoveDisabled()" type="primary" link size="small" @click="removeDisabled">
    移除已停用或失效选项
  </el-button>
</template>

<script lang="ts" setup>
import { useFormDisabled } from 'element-plus'
import type { DictDataType } from '@/utils/dict'
import { useDictStore } from '@/store/modules/dict'
import {
  getDictOptions,
  toBoolDictOptions,
  toIntDictOptions,
  withSelectedDictValues
} from '@/utils/dict'

defineOptions({ name: 'DictSelect' })

const attrs = useAttrs()
const formDisabled = useFormDisabled()
const dictStore = useDictStore()

/**
 * 接受父组件参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface Props {
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /** 指定独立来源时仅使用其选项，空数组也不能回退到其他租户的字典。 */
  options?: DictDataType[]
  /**
   * 选中值，由 form-create 默认 modelValue 绑定。
   *
   * @since 1.0.0
   */
  modelValue?: any
  /**
   * 字典值类型。
   *
   * @since 1.0.0
   */
  valueType?: 'str' | 'int' | 'bool'
  /**
   * 选择器类型，下拉框 select、多选框 checkbox、单选框 radio。
   *
   * @since 1.0.0
   */
  selectType?: 'select' | 'radio' | 'checkbox'
  /**
   * 表单设计器注入的上下文。
   *
   * @since 1.0.0
   */
  formCreateInject?: any
}

const props = withDefaults(defineProps<Props>(), {
  valueType: 'str',
  selectType: 'select'
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  (e: 'update:modelValue', value: any): void
}>()

const selectedValue = ref<any>()

watch(
  () => props.modelValue,
  (newValue) => {
    selectedValue.value = newValue
  },
  { immediate: true }
)

/** 已选停用项保留原始键，其他历史编码不参与选择和配置提示。 */
const visibleRows = computed(() => {
  const value = selectedValue.value
  const selected = new Set((Array.isArray(value) ? value : [value]).map(String))
  const rows = props.options ?? getDictOptions(props.dictType, true)
  return rows.filter((row) => row.status !== 1 || selected.has(String(row.value)))
})

const typedRows = computed(() => {
  switch (props.valueType) {
    case 'int':
      return toIntDictOptions(visibleRows.value)
    case 'bool':
      return toBoolDictOptions(visibleRows.value)
    default:
      return visibleRows.value
  }
})

const hasIncompatibleCodes = computed(() => typedRows.value.length !== visibleRows.value.length)

/** 类型配置不匹配时只回显原编码对应的标签，禁止把它作为另一项提交。 */
const displayOptions = computed(() => {
  if (!hasIncompatibleCodes.value)
    return withSelectedDictValues(typedRows.value, selectedValue.value)
  const valid = new Set(typedRows.value.map((row) => String(row.value)))
  const value = selectedValue.value
  const selected = new Set(Array.isArray(value) ? value : [value])
  const historical = visibleRows.value
    .filter((row) => !valid.has(String(row.value)) && selected.has(row.value))
    .map((row) => ({ ...row, status: 1 }))
  return withSelectedDictValues([...typedRows.value, ...historical], value)
})

/**
 * 同步用户修改后的值。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
const handleChange = (value: any) => {
  emit('update:modelValue', value)
}
// 保持历史项禁选，显式移除时只清理停用值，保留其余编码和原顺序。
const disabledValues = computed(
  () =>
    new Set(displayOptions.value.filter((row) => row.status === 1).map((row) => String(row.value)))
)

const canRemoveDisabled = () =>
  // 生成表单在预加载期间也会传入空 options，不能据此判定已有值失效。
  dictStore.isDictReady() &&
  !formDisabled.value &&
  !('disabled' in attrs && attrs.disabled !== false && attrs.disabled != null) &&
  (props.selectType === 'checkbox' ||
    (props.selectType === 'select' && (attrs.multiple === '' || attrs.multiple === true))) &&
  Array.isArray(selectedValue.value) &&
  selectedValue.value.some((value: unknown) => disabledValues.value.has(String(value)))

const removeDisabled = () => {
  if (!canRemoveDisabled()) return
  selectedValue.value = selectedValue.value.filter(
    (value: unknown) => !disabledValues.value.has(String(value))
  )
  handleChange(selectedValue.value)
}
</script>
