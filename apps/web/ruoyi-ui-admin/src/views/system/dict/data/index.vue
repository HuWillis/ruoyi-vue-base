<template>
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="字典名称" prop="dictType">
        <el-select v-model="queryParams.dictType" class="!w-240px" @change="dictChange">
          <el-option
            v-for="item in dictTypeList"
            :key="item.type"
            :label="item.name"
            :value="item.type"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="字典标签" prop="label">
        <el-input
          v-model="queryParams.label"
          placeholder="请输入字典标签"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="数据状态" clearable class="!w-240px">
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          v-if="dynamic"
          @click="openForm('create')"
          v-hasPermi="['system:dict:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['system:dict:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <el-button
          type="danger"
          plain
          v-if="dynamic"
          :disabled="checkedIds.length === 0"
          @click="handleDeleteBatch"
          v-hasPermi="['system:dict:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" @selection-change="handleRowCheckboxChange">
      <el-table-column v-if="dynamic" type="selection" width="55" />
      <el-table-column v-if="dynamic" label="字典编码" align="center" prop="id" />
      <el-table-column label="字典标签" align="center" prop="label" />
      <el-table-column label="字典键值" align="center" prop="value" />
      <el-table-column label="字典排序" align="center" prop="sort" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="颜色类型" align="center" prop="colorType" />
      <el-table-column label="CSS Class" align="center" prop="cssClass" />
      <el-table-column label="备注" align="center" prop="remark" show-overflow-tooltip />
      <el-table-column
        v-if="dynamic"
        label="创建时间"
        align="center"
        prop="createTime"
        width="180"
        :formatter="dateFormatter"
      />
      <el-table-column v-if="!dynamic" label="展示来源" align="center">
        <template #default="{ row }">
          {{ !row.standard ? '历史编码' : row.id ? '租户设置' : '默认' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" min-width="170">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-if="dynamic || scope.row.standard"
            @click="openForm(dynamic ? 'update' : 'display', scope.row)"
            v-hasPermi="['system:dict:update']"
          >
            {{ dynamic ? '修改' : '修改展示' }}
          </el-button>
          <el-button
            v-if="scope.row.standard && scope.row.id"
            v-hasPermi="['system:dict:update']"
            link
            type="primary"
            @click="handleResetDisplay(scope.row)"
          >
            恢复默认
          </el-button>
          <el-button
            v-if="dynamic"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['system:dict:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <DictDataForm ref="formRef" @success="handleFormSuccess" />
</template>
<script lang="ts" setup>
import { getIntDictOptions, DICT_TYPE } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import { useDictStore } from '@/store/modules/dict'
import download from '@/utils/download'
import * as DictDataApi from '@/api/system/dict/dict.data'
import * as DictTypeApi from '@/api/system/dict/dict.type'
import DictDataForm from './DictDataForm.vue'

defineOptions({ name: 'SystemDictData' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化
const dictStore = useDictStore() // 字典缓存
const route = useRoute() // 路由

/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(true)
/**
 * 符合筛选条件的记录总数。
 *
 * @since 1.0.0
 */
const total = ref(0)
/**
 * 当前页展示的数据列表。
 *
 * @since 1.0.0
 */
const list = ref([])
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  label: '',
  status: undefined,
  dictType: String(route.params.dictType ?? '')
})
/**
 * 查询表单实例，用于重置筛选条件。
 *
 * @since 1.0.0
 */
const queryFormRef = ref()
/**
 * 导出的加载中。
 *
 * @since 1.0.0
 */
const exportLoading = ref(false)
/**
 * 字典类型的列表。
 *
 * @since 1.0.0
 */
const dictTypeList = ref<DictTypeApi.DictTypeVO[]>([])
const dynamic = computed(
  () => dictTypeList.value.find((row) => row.type === queryParams.dictType)?.category === 'DYNAMIC'
)

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    const data = await DictDataApi.getDictDataPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/**
 * 按当前筛选条件重新查询列表。
 *
 * @since 1.0.0
 */
const handleQuery = () => {
  checkedIds.value = []
  queryParams.pageNo = 1
  getList()
}

/**
 * 字典类型更改同时更新列表数据。
 *
 * @param v - 输入值
 * @since 1.0.0
 */
const dictChange = (v: string) => {
  queryParams.dictType = v
  handleQuery()
}

/**
 * 清空筛选条件并重新查询。
 *
 * @since 1.0.0
 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/**
 * 刷新字典缓存：字典变更后，让其它页面（如 BPM 流程表单的字典选择器）读取到最新数据。刷新失败不影响本次操作结果。
 *
 * @since 1.0.0
 */
const refreshDictCache = () => {
  dictStore.resetDict().catch((error) => console.error('[dict] 刷新字典缓存失败', error))
}

/**
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()
/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param row - 编辑行，标准项可能没有数据库主键
 * @since 1.0.0
 */
const openForm = (type: string, row?: DictDataApi.DictDataVO) => {
  formRef.value.open(type, row, queryParams.dictType)
}

/** 恢复后重新获取列表和全局选项。 */
const handleResetDisplay = async (row: DictDataApi.DictDataVO) => {
  await message.confirm('恢复默认标签、排序和样式？')
  await DictDataApi.resetDisplay(row.dictType, row.value)
  message.success('已恢复默认展示')
  handleFormSuccess()
}

/**
 * 添加/修改成功。
 *
 * @since 1.0.0
 */
const handleFormSuccess = () => {
  refreshDictCache()
  getList()
}

/**
 * 确认后删除选中的记录。
 *
 * @param id - 记录编号
 * @since 1.0.0
 */
const handleDelete = async (id: EntityId) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await DictDataApi.deleteDictData(id)
    message.success(t('common.delSuccess'))
    refreshDictCache()
    await getList()
  } catch {}
}

/**
 * 批量删除选中的记录。
 *
 * @since 1.0.0
 */
const checkedIds = ref<EntityId[]>([])
/**
 * 根据表格勾选结果更新待操作的记录。
 *
 * @param rows - 选中的数据行
 * @since 1.0.0
 */
const handleRowCheckboxChange = (rows: DictDataApi.DictDataVO[]) => {
  checkedIds.value = rows.flatMap((row) => (!row.standard && row.id != null ? [row.id] : []))
}

/**
 * 批量删除当前勾选的记录。
 *
 * @since 1.0.0
 */
const handleDeleteBatch = async () => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起批量删除
    await DictDataApi.deleteDictDataList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    refreshDictCache()
    await getList()
  } catch {}
}

/**
 * 按当前筛选条件导出数据。
 *
 * @since 1.0.0
 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const data = await DictDataApi.exportDictData(queryParams)
    download.excel(data, '字典数据.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 初始化 **/
onMounted(async () => {
  await getList()
  // 查询字典（精简)列表
  dictTypeList.value = await DictTypeApi.getSimpleDictTypeList()
})
</script>
