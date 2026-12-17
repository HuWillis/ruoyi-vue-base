<!-- 数据字典 Select 选择器 -->
<template>
  <el-select
    v-if="selectType === 'select'"
    v-model="selectedValue"
    class="w-1/1"
    v-bind="attrs"
    @change="handleChange"
  >
    <el-option
      v-for="(dict, index) in getDictOptions"
      :key="index"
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
      v-for="(dict, index) in getDictOptions"
      :key="index"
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
      v-for="(dict, index) in getDictOptions"
      :key="index"
      :disabled="dict.status === 1"
      :label="dict.label"
      :value="dict.value"
    />
  </el-checkbox-group>
</template>

<script lang="ts" setup>
import { getBoolDictOptions, getIntDictOptions, getStrDictOptions } from '@/utils/dict'

defineOptions({ name: 'DictSelect' })

const attrs = useAttrs()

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

/**
 * 获得字典配置。
 *
 * @since 1.0.0
 */
const allDictOptions = computed(() => {
  switch (props.valueType) {
    case 'str':
      return getStrDictOptions(props.dictType, true)
    case 'int':
      return getIntDictOptions(props.dictType, true)
    case 'bool':
      return getBoolDictOptions(props.dictType, true)
    default:
      return []
  }
})

/** 已选的历史值保留标签并锁定，其他停用项不出现在表单中。 */
const getDictOptions = computed(() => {
  const value = selectedValue.value
  const selected = new Set(Array.isArray(value) ? value : [value])
  return allDictOptions.value.filter((option) => option.status !== 1 || selected.has(option.value))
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
</script>
