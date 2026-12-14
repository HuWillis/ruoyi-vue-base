<!--
  部门树选择组件（通用复用）

  功能：搜索输入框 + 部门树，支持点击同一节点取消选中
  Props:
    filterPlaceholder — 搜索输入框占位文字（默认 '请输入部门名称'）
  Events:
    node-click(deptId: EntityId | undefined) — 点击节点后触发，取消选中时传 undefined
  Expose:
    reset() — 清空选中状态（供外部重置按钮调用）
-->
<template>
  <div class="h-full">
    <el-input v-model="filterText" class="p-[15px]" clearable :placeholder="filterPlaceholder">
      <template #prefix>
        <Icon icon="ep:search" />
      </template>
    </el-input>
    <el-scrollbar class="!h-[calc(100%-32px-30px)]">
      <el-tree
        ref="treeRef"
        :data="deptList"
        :expand-on-click-node="false"
        :filter-node-method="filterNode"
        :props="defaultProps"
        default-expand-all
        highlight-current
        node-key="id"
        @node-click="handleNodeClick"
      />
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { ElTree } from 'element-plus'
import * as DeptApi from '@/api/system/dept'
import { defaultProps, handleTree } from '@/utils/tree'

defineOptions({ name: 'DeptTreeSelect' })

withDefaults(
  defineProps<{
    /**
     * 搜索输入框占位文字。
     *
     * @since 1.0.0
     */
    filterPlaceholder?: string
  }>(),
  {
    filterPlaceholder: '请输入部门名称'
  }
)

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  /**
   * 节点点击。
   *
   * @since 1.0.0
   */
  'node-click': [deptId: EntityId | undefined]
}>()

/**
 * 过滤关键字。
 *
 * @since 1.0.0
 */
const filterText = ref('')
/**
 * 可选部门列表。
 *
 * @since 1.0.0
 */
const deptList = ref<Tree[]>([])
/**
 * 树 Ref。
 *
 * @since 1.0.0
 */
const treeRef = ref<InstanceType<typeof ElTree>>()
let currentNodeId: number | null = null // 当前选中的节点 ID

/**
 * 加载部门树。
 *
 * @since 1.0.0
 */
const loadTree = async () => {
  const res = await DeptApi.getSimpleDeptList()
  deptList.value = handleTree(res)
}

/**
 * 基于名字过滤。
 *
 * @param name - 名称
 * @param data - 当前数据项
 * @returns 条件满足时返回 true，否则返回 false
 * @since 1.0.0
 */
const filterNode = (name: string, data: Tree) => {
  if (!name) return true
  return data.name.includes(name)
}

/** 监听过滤关键字 */
watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

/**
 * 处理节点点击：支持点击同一节点取消选中。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleNodeClick = (row: { [key: string]: any }) => {
  if (currentNodeId === row.id) {
    // 再次点击同一节点 → 取消选中
    treeRef.value?.setCurrentKey(undefined)
    currentNodeId = null
    emit('node-click', undefined)
  } else {
    // 选中新节点
    currentNodeId = row.id
    emit('node-click', row.id)
  }
}

/**
 * 清空选中状态（供外部重置按钮调用）
 *
 * @since 1.0.0
 */
const reset = () => {
  currentNodeId = null
  filterText.value = ''
  treeRef.value?.setCurrentKey(undefined)
}

/**
 * 设置当前选中项。
 *
 * @param deptId - 所属部门编号
 * @since 1.0.0
 */
const setCurrent = (deptId: EntityId) => {
  treeRef.value?.setCurrentKey(deptId)
}

defineExpose({ reset, setCurrent })

/** 初始化 */
onMounted(async () => {
  await loadTree()
})
</script>
