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
            :label="`${item.name}（${item.type}）`"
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
          v-if="dynamic && checkPermi(['system:dict:create'])"
          :disabled="typeDisabled || loading || loadFailed"
          @click="openForm('create')"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          v-if="checkPermi(['system:dict:export'])"
          type="success"
          plain
          :disabled="!currentType"
          @click="handleExport"
          :loading="exportLoading"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <el-button
          type="danger"
          plain
          v-if="dynamic && checkPermi(['system:dict:delete'])"
          :disabled="checkedIds.length === 0"
          @click="handleDeleteBatch"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-alert
      v-if="typeDisabled"
      title="字典类型已停用，所有选项仅供历史回显。下表保留各项原有状态，重新启用类型后生效。"
      type="warning"
      :closable="false"
      show-icon
      class="mb-12px"
    />
    <el-skeleton v-if="typeState === 'loading'" :rows="3" animated />
    <el-alert v-else-if="!currentType" type="error" :closable="false" show-icon>
      {{ typeState === 'failed' ? '字典类型加载失败' : '未找到当前字典类型，请重新选择' }}
      <el-button link type="primary" @click="reload">重新加载</el-button>
    </el-alert>
    <el-alert v-else-if="loadFailed" type="error" :closable="false" show-icon>
      字典数据加载失败
      <el-button link type="primary" @click="getList">重新加载</el-button>
    </el-alert>
    <el-table v-else v-loading="loading" :data="list" @selection-change="handleRowCheckboxChange">
      <el-table-column v-if="dynamic" type="selection" width="55" />
      <el-table-column v-if="dynamic" label="字典编码" align="center" prop="id" />
      <el-table-column label="字典标签" align="center" prop="label" />
      <el-table-column label="字典键值" align="center" prop="value" />
      <el-table-column label="字典排序" align="center" prop="sort" />
      <el-table-column label="字典项状态" align="center" prop="status">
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
            :disabled="typeDisabled"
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
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:dict:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 查询失败时卸载分页，避免总数清零触发页码回退并覆盖重试入口。 -->
    <Pagination
      v-if="currentType && total > 0"
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <DictDataForm ref="formRef" :tenant-scope="tenantScope" @success="getList" @reload="getList" />
</template>
<script lang="ts" setup>
import { getIntDictOptions, DICT_TYPE } from '@/utils/dict'
import { CommonStatusEnum } from '@/utils/constants'
import { dateFormatter } from '@/utils/formatTime'
import { useDictCacheRefresh } from '../useDictEditor'
import { getTenantContext } from '@/utils/auth'
import { checkPermi } from '@/utils/permission'
import download from '@/utils/download'
import * as DictDataApi from '@/api/system/dict/dict.data'
import * as DictTypeApi from '@/api/system/dict/dict.type'
import DictDataForm from './DictDataForm.vue'

defineOptions({ name: 'SystemDictData' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化
// 页面与其编辑弹窗共享同一份租户快照，切换后需重新加载。
const tenantScope = getTenantContext().scope
const refreshDictCache = useDictCacheRefresh(tenantScope)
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
const list = ref<DictDataApi.DictDataVO[]>([])
/** 加载失败单独展示重试入口，避免误认为字典没有数据。 */
const loadFailed = ref(false)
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
/** 分类和启停状态就绪后才能展示字典项操作。 */
const typeState = ref<'loading' | 'ready' | 'failed'>('loading')
const dictTypeList = ref<DictTypeApi.DictTypeVO[]>([])
const currentType = computed(() =>
  dictTypeList.value.find((row) => row.type === queryParams.dictType)
)
const dynamic = computed(() => currentType.value?.category === 'DYNAMIC')
const typeDisabled = computed(() => currentType.value?.status === CommonStatusEnum.DISABLE)

// 切换分页或筛选条件后，只有最后一次请求可以更新表格和加载状态。
let querySeq = 0

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  const seq = ++querySeq
  loading.value = true
  loadFailed.value = false
  // 先撤下上一页的行和勾选项，查询期间不得对旧字典发起操作。
  list.value = []
  checkedIds.value = []
  try {
    const data = await DictDataApi.getDictDataPage({ ...queryParams }, tenantScope)
    if (seq !== querySeq) return
    list.value = data.list
    total.value = data.total
  } catch {
    if (seq !== querySeq) return
    total.value = 0
    loadFailed.value = true
  } finally {
    if (seq === querySeq) loading.value = false
  }
}

/**
 * 按当前筛选条件重新查询列表。
 *
 * @since 1.0.0
 */
const handleQuery = () => {
  queryParams.pageNo = 1
  if (!currentType.value && typeState.value !== 'loading') {
    reload()
    return
  }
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
 * 表单实例，用于校验和重置字段。
 *
 * @since 1.0.0
 */
const formRef = ref()
/** 确认框打开期间也可能重新查询，旧行不能再写入。 */
const isCurrentRow = (row: DictDataApi.DictDataVO) =>
  row.dictType === currentType.value?.type && list.value.includes(row)

/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param row - 编辑行，标准项可能没有数据库主键
 * @since 1.0.0
 */
const openForm = (type: string, row?: DictDataApi.DictDataVO) => {
  if (!currentType.value || loading.value || loadFailed.value || (row && !isCurrentRow(row))) return
  formRef.value.open(type, row, queryParams.dictType)
}

/** 恢复后重新获取列表和全局选项。 */
const handleResetDisplay = async (row: DictDataApi.DictDataVO) => {
  if (!isCurrentRow(row)) return
  await message.confirm('恢复默认标签、排序和样式？')
  if (!isCurrentRow(row)) return
  try {
    await DictDataApi.resetDisplay(row.dictType, row.value, tenantScope, row.displayVersion)
  } catch {
    // 请求层已提示版本冲突或请求错误，重新查询当前行，避免再次使用旧版本。
    if (isCurrentRow(row)) await getList()
    return
  }
  message.success('已恢复默认展示')
  refreshDictCache()
  getList()
}

/**
 * 确认后删除选中的记录。
 *
 * @param row - 当前动态字典的数据行
 * @since 1.0.0
 */
const handleDelete = async (row: DictDataApi.DictDataVO) => {
  if (!isCurrentRow(row) || row.standard || row.id == null) return
  try {
    await message.delConfirm()
    if (!isCurrentRow(row)) return
    await DictDataApi.deleteDictData(row.id, tenantScope)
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
  const seq = querySeq
  const ids = checkedIds.value
  if (!ids.length) return
  try {
    await message.delConfirm()
    if (seq !== querySeq || ids !== checkedIds.value) return
    await DictDataApi.deleteDictDataList(ids, tenantScope)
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
    const data = await DictDataApi.exportDictData(queryParams, tenantScope)
    download.excel(data, '字典数据.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

// 类型请求和分页独立返回，分类未知时清除旧选中项，避免把动态项误判成历史编码。
let typeQuerySeq = 0
const loadTypes = async () => {
  const seq = ++typeQuerySeq
  typeState.value = 'loading'
  dictTypeList.value = []
  checkedIds.value = []
  try {
    const rows = await DictTypeApi.getSimpleDictTypeList(tenantScope)
    if (seq !== typeQuerySeq) return
    dictTypeList.value = rows
    typeState.value = 'ready'
  } catch {
    if (seq === typeQuerySeq) typeState.value = 'failed'
  }
}

const reload = () => {
  loadTypes()
  getList()
}

onMounted(reload)
onActivated(() => {
  // 首次激活复用挂载时的请求，返回页面时重新读取类型启停状态。
  if (typeState.value !== 'loading') loadTypes()
})
</script>
