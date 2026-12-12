<!-- 列表选择通用组件，参考 ProductList 组件使用 -->
<!-- TODO 芋艿：可能会移除 -->
<template>
  <Dialog v-model="dialogVisible" :appendToBody="true" :scroll="true" :title="title" width="60%">
    <el-table
      ref="multipleTableRef"
      v-loading="loading"
      :data="list"
      :show-overflow-tooltip="true"
      :stripe="true"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <slot></slot>
    </el-table>
    <!-- 分页 -->
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { ElTable } from 'element-plus'
import type { TableInstance } from 'element-plus'

defineOptions({ name: 'TableSelectForm' })
withDefaults(
  defineProps<{
    /**
     * 双向绑定的当前值。
     *
     * @since 1.0.0
     */
    modelValue?: any[]
    /**
     * 显示标题。
     *
     * @since 1.0.0
     */
    title?: string
  }>(),
  {
    /**
     * 同步组件与外部绑定的值。
     *
     * @returns 按输入顺序生成的结果列表
     * @since 1.0.0
     */
    modelValue: () => [],
    title: '选择'
  }
)
/**
 * 当前页展示的数据列表。
 *
 * @since 1.0.0
 */
const list = ref([])
/**
 * 符合筛选条件的记录总数。
 *
 * @since 1.0.0
 */
const total = ref(0)
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)
/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 加载或提交表单时阻止重复操作。
 *
 * @since 1.0.0
 */
const formLoading = ref(false)
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10
})
/**
 * 确认选择时的触发事件。
 *
 * @since 1.0.0
 */
const emits = defineEmits<{
  (e: 'update:modelValue', v: number[]): void
}>()
const multipleTableRef = ref<TableInstance>()
const multipleSelection = ref<any[]>([])
/**
 * 处理 SelectionChange 事件。
 *
 * @param val - 输入值
 * @since 1.0.0
 */
const handleSelectionChange = (val: any[]) => {
  multipleSelection.value = val
}
/**
 * 校验并提交表单。
 *
 * @since 1.0.0
 */
const submitForm = () => {
  formLoading.value = true
  try {
    emits('update:modelValue', multipleSelection.value) // 返回选择的原始数据由使用方处理
  } finally {
    formLoading.value = false
    // 关闭弹窗
    dialogVisible.value = false
  }
}

/**
 * 按当前条件加载列表数据。
 *
 * @param getListFunc - get列表函数
 * @since 1.0.0
 */
const getList = async (getListFunc: Function) => {
  loading.value = true
  try {
    const data = await getListFunc(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/**
 * 打开当前面板并准备展示数据。
 *
 * @param getListFunc - get列表函数
 * @since 1.0.0
 */
const open = async (getListFunc: Function) => {
  dialogVisible.value = true
  await nextTick()
  if (multipleSelection.value.length > 0) {
    multipleTableRef.value!.clearSelection()
  }
  await getList(getListFunc)
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗
</script>
