<template>
  <Dialog v-model="dialogVisible" title="导入表" width="800px">
    <!-- 搜索栏 -->
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" label-width="68px">
      <el-form-item label="数据源" prop="dataSourceConfigId">
        <el-select
          v-model="queryParams.dataSourceConfigId"
          class="!w-240px"
          placeholder="请选择数据源"
        >
          <el-option
            v-for="config in dataSourceConfigList"
            :key="config.id"
            :label="config.name"
            :value="config.id!"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="表名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入表名称"
          @keyup.enter="getList"
        />
      </el-form-item>
      <el-form-item label="表描述" prop="comment">
        <el-input
          v-model="queryParams.comment"
          class="!w-240px"
          clearable
          placeholder="请输入表描述"
          @keyup.enter="getList"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="getList">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
      </el-form-item>
    </el-form>
    <!-- 列表 -->
    <el-row>
      <el-table
        ref="tableRef"
        v-loading="dbTableLoading"
        :data="dbTableList"
        height="260px"
        @row-click="handleRowClick"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column :show-overflow-tooltip="true" label="表名称" prop="name" />
        <el-table-column :show-overflow-tooltip="true" label="表描述" prop="comment" />
      </el-table>
    </el-row>
    <!-- 操作 -->
    <template #footer>
      <el-button
        :disabled="tableList.length === 0 || dbTableLoading"
        type="primary"
        @click="handleImportTable"
      >
        导入
      </el-button>
      <el-button @click="close">关闭</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import * as CodegenApi from '@/api/infra/codegen'
import * as DataSourceConfigApi from '@/api/infra/dataSourceConfig'
import { ElTable } from 'element-plus'
import type { TableInstance } from 'element-plus'

defineOptions({ name: 'InfraCodegenImportTable' })

const message = useMessage() // 消息弹窗

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 数据源的加载中。
 *
 * @since 1.0.0
 */
const dbTableLoading = ref(true)
/**
 * 表的列表。
 *
 * @since 1.0.0
 */
const dbTableList = ref<CodegenApi.DatabaseTableVO[]>([])
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  name: undefined,
  comment: undefined,
  dataSourceConfigId: 0 as EntityId
})
/**
 * 数据源列表。
 *
 * @since 1.0.0
 */
const dataSourceConfigList = ref<DataSourceConfigApi.DataSourceConfigVO[]>([])

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  dbTableLoading.value = true
  try {
    dbTableList.value = await CodegenApi.getSchemaTableList(queryParams)
  } finally {
    dbTableLoading.value = false
  }
}

/**
 * 清空筛选条件并重新查询。
 *
 * @since 1.0.0
 */
const resetQuery = async () => {
  queryParams.name = undefined
  queryParams.comment = undefined
  queryParams.dataSourceConfigId = dataSourceConfigList.value[0].id ?? 0
  await getList()
}

/**
 * 打开当前面板并准备展示数据。
 *
 * @since 1.0.0
 */
const open = async () => {
  // 加载数据源的列表
  dataSourceConfigList.value = await DataSourceConfigApi.getDataSourceConfigList()
  if (!dataSourceConfigList.value.length) {
    message.warning('当前租户没有可用的数据源，请先配置数据源')
    return
  }
  queryParams.dataSourceConfigId = dataSourceConfigList.value[0].id ?? 0
  dialogVisible.value = true
  // 加载表的列表
  await getList()
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/**
 * 关闭当前面板。
 *
 * @since 1.0.0
 */
const close = () => {
  dialogVisible.value = false
  tableList.value = []
}

/**
 * 表格实例，用于读取或更新选中状态。
 *
 * @since 1.0.0
 */
const tableRef = ref<TableInstance>()
/**
 * 选中的表名。
 *
 * @since 1.0.0
 */
const tableList = ref<string[]>([])

/**
 * 处理某一行的点击。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleRowClick = (row) => {
  unref(tableRef)?.toggleRowSelection(row)
}

/**
 * 多选框选中数据。
 *
 * @param selection - 选中的内容
 * @since 1.0.0
 */
const handleSelectionChange = (selection) => {
  tableList.value = selection.map((item) => item.name)
}

/**
 * 导入按钮操作。
 *
 * @since 1.0.0
 */
const handleImportTable = async () => {
  dbTableLoading.value = true
  try {
    await CodegenApi.createCodegenList({
      dataSourceConfigId: queryParams.dataSourceConfigId,
      tableNames: tableList.value
    })
    message.success('导入成功')
    emit('success')
    close()
  } finally {
    dbTableLoading.value = false
  }
}
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success'])
</script>
