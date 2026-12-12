<!-- 省市区选择器 (Element Plus 版本 - Vue3) -->
<template>
  <el-cascader
    v-model="selectedValue"
    class="w-full"
    :options="areaTree"
    :props="cascaderProps"
    :disabled="disabled"
    :placeholder="placeholder"
    :clearable="clearable"
    :show-all-levels="showAllLevels"
    :separator="separator"
    :loading="loading"
    @change="handleChange"
  />
</template>

<script lang="ts" setup>
import { onMounted, ref, watch } from 'vue'
import { getAreaTree } from '@/api/system/area'
import { AreaLevelEnum } from '@/utils/constants'

defineOptions({ name: 'AreaSelect' })

/**
 * 地区视图对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface AreaVO {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: number
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 编码。
   *
   * @since 1.0.0
   */
  code: string
  /**
   * 上级节点编号。
   *
   * @since 1.0.0
   */
  parentId?: number
  /**
   * 排序值。
   *
   * @since 1.0.0
   */
  sort?: number
  /**
   * 当前状态。
   *
   * @since 1.0.0
   */
  status?: number
  /**
   * 下级节点列表。
   *
   * @since 1.0.0
   */
  children?: AreaVO[]
}

/**
 * 组件接收的属性。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface Props {
  /**
   * 双向绑定的当前值。
   *
   * @since 1.0.0
   */
  modelValue?: number[] | string[]
  /**
   * 层级。
   *
   * @since 1.0.0
   */
  level?: (typeof AreaLevelEnum)[keyof typeof AreaLevelEnum]
  /**
   * 是否禁用交互。
   *
   * @since 1.0.0
   */
  disabled?: boolean
  /**
   * 未填写时的输入提示。
   *
   * @since 1.0.0
   */
  placeholder?: string
  /**
   * 是否允许清空已选值。
   *
   * @since 1.0.0
   */
  clearable?: boolean
  /**
   * 是否启用 showAllLevels。
   *
   * @since 1.0.0
   */
  showAllLevels?: boolean
  /**
   * 分隔符。
   *
   * @since 1.0.0
   */
  separator?: string
  /**
   * 表单设计器注入的上下文。
   *
   * @since 1.0.0
   */
  formCreateInject?: any
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: undefined,
  level: AreaLevelEnum.DISTRICT,
  disabled: false,
  placeholder: '请选择省市区',
  clearable: true,
  showAllLevels: true,
  separator: '/'
})

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  (e: 'update:modelValue', value: number[] | string[] | undefined): void
}>()

const cascaderProps = {
  label: 'name',
  value: 'id',
  children: 'children',
  checkStrictly: true, // 允许选择任意级别
  emitPath: true // 返回完整路径
} // Element Plus Cascader 的 props 配置

/**
 * 地区树形数据。
 *
 * @since 1.0.0
 */
const areaTree = ref<AreaVO[]>([])
/**
 * 当前选中值。
 *
 * @since 1.0.0
 */
const selectedValue = ref<number[] | undefined>()
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)

/**
 * 加载地区树形数据。
 *
 * @since 1.0.0
 */
async function loadAreaTree(): Promise<void> {
  try {
    loading.value = true
    const data = await getAreaTree()
    // 根据 level 限制层级
    areaTree.value = filterTreeByLevel(data || [], props.level)
  } catch (error) {
    console.warn('[AreaSelect] 加载地区数据失败:', error)
    areaTree.value = []
  } finally {
    loading.value = false
  }
}

/**
 * 根据层级过滤树形数据。
 *
 * @param tree - 树形数据
 * @param maxLevel - 允许的最大层级
 * @returns 类型为 `AreaVO[]` 的结果
 * @since 1.0.0
 */
function filterTreeByLevel(tree: AreaVO[], maxLevel: number): AreaVO[] {
  if (maxLevel <= 0) {
    return []
  }
  return tree.map((node) => {
    const newNode = { ...node }
    // 如果当前是最后一层，移除 children
    if (maxLevel === 1) {
      delete newNode.children
    } else if (node.children && node.children.length > 0) {
      // 递归处理子节点
      newNode.children = filterTreeByLevel(node.children, maxLevel - 1)
    }
    return newNode
  })
}

/**
 * 同步用户修改后的值。
 *
 * @param value - 当前取值
 * @since 1.0.0
 */
function handleChange(value: number[] | undefined): void {
  if (value === undefined || value === null) {
    emit('update:modelValue', undefined)
    return
  }
  emit('update:modelValue', value)
}

/**
 * 同步 modelValue 到内部选中值。
 *
 * @since 1.0.0
 */
function syncSelectedValue(): void {
  const newValue = props.modelValue
  if (newValue === undefined || newValue === null) {
    selectedValue.value = undefined
    return
  }

  // 确保是数组格式
  if (Array.isArray(newValue)) {
    selectedValue.value = newValue as number[]
  } else {
    selectedValue.value = [newValue as number]
  }
}

/** 监听 modelValue 变化 */
watch(() => props.modelValue, syncSelectedValue, { immediate: true })

/** 组件挂载时加载数据 */
onMounted(async () => {
  await loadAreaTree()
})
</script>
