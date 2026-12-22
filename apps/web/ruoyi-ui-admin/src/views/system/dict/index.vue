<template>
  <!-- 搜索工作栏 -->
  <ContentWrap>
    <el-tabs v-model="queryParams.category" @tab-change="handleQuery">
      <el-tab-pane label="系统字典" name="SYSTEM" />
      <el-tab-pane label="业务字典" name="BUSINESS" />
      <el-tab-pane label="动态字典" name="DYNAMIC" />
    </el-tabs>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="字典名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入字典名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="字典类型" prop="type">
        <el-input
          v-model="queryParams.type"
          class="!w-240px"
          clearable
          placeholder="请输入字典类型"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select
          v-model="queryParams.status"
          class="!w-240px"
          clearable
          placeholder="请选择字典状态"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item v-if="dynamic" label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
        <el-button
          v-if="dynamic && checkPermi(['system:dict:create'])"
          plain
          type="primary"
          @click="openForm('create')"
        >
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button
          v-if="checkPermi(['system:dict:export'])"
          :loading="exportLoading"
          plain
          type="success"
          @click="handleExport"
        >
          <Icon class="mr-5px" icon="ep:download" />
          导出
        </el-button>
        <el-button
          v-if="dynamic && checkPermi(['system:dict:delete'])"
          :disabled="checkedIds.length === 0"
          plain
          type="danger"
          @click="handleDeleteBatch"
        >
          <Icon class="mr-5px" icon="ep:delete" />
          批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-alert v-if="loadFailed" type="error" :closable="false" show-icon>
      字典类型加载失败
      <el-button link type="primary" @click="getList">重新加载</el-button>
    </el-alert>
    <el-table v-else v-loading="loading" :data="list" @selection-change="handleRowCheckboxChange">
      <el-table-column v-if="dynamic" type="selection" width="55" />
      <el-table-column v-if="dynamic" align="center" label="字典编号" prop="id" />
      <el-table-column align="center" label="字典名称" prop="name" show-overflow-tooltip />
      <el-table-column align="center" label="字典类型" prop="type" width="300" />
      <el-table-column align="center" label="状态" prop="status">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column v-if="dynamic" align="center" label="备注" prop="remark" />
      <el-table-column
        v-if="dynamic"
        :formatter="dateFormatter"
        align="center"
        label="创建时间"
        prop="createTime"
        width="180"
      />
      <el-table-column align="center" label="操作">
        <template #default="scope">
          <el-button
            v-hasPermi="['system:dict:update']"
            v-if="scope.row.category === 'DYNAMIC'"
            link
            type="primary"
            @click="openForm('update', scope.row)"
          >
            修改
          </el-button>
          <router-link :to="{ name: 'SystemDictData', params: { dictType: scope.row.type } }">
            <el-button link type="primary">数据</el-button>
          </router-link>
          <el-button
            v-hasPermi="['system:dict:delete']"
            v-if="scope.row.category === 'DYNAMIC'"
            link
            type="danger"
            @click="handleDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 查询失败时卸载分页，避免总数清零触发页码回退并覆盖重试入口。 -->
    <Pagination
      v-if="total > 0"
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <DictTypeForm ref="formRef" :tenant-scope="tenantScope" @success="getList" />
</template>

<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import { useDictCacheRefresh } from './useDictEditor'
import { getTenantContext } from '@/utils/auth'
import { checkPermi } from '@/utils/permission'
import * as DictTypeApi from '@/api/system/dict/dict.type'
import DictTypeForm from './DictTypeForm.vue'
import download from '@/utils/download'

defineOptions({ name: 'SystemDictType' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化
// 页面与其编辑弹窗共享同一份租户快照，切换后需重新加载。
const tenantScope = getTenantContext().scope
const refreshDictCache = useDictCacheRefresh(tenantScope)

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
const list = ref<DictTypeApi.DictTypeVO[]>([])
const loadFailed = ref(false)
/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  category: 'SYSTEM',
  pageNo: 1,
  pageSize: 10,
  name: '',
  type: '',
  status: undefined,
  createTime: []
})
/**
 * 查询表单实例，用于重置筛选条件。
 *
 * @since 1.0.0
 */
const dynamic = computed(() => queryParams.category === 'DYNAMIC')
const queryFormRef = ref()
/**
 * 导出的加载中。
 *
 * @since 1.0.0
 */
const exportLoading = ref(false)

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
  list.value = []
  checkedIds.value = []
  try {
    const data = await DictTypeApi.getDictTypePage({ ...queryParams }, tenantScope)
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
  if (!dynamic.value) queryParams.createTime = []
  queryParams.pageNo = 1
  getList()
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
/** 分类或分页变化后，旧行及其确认框不再拥有操作目标。 */
const isCurrentRow = (row: DictTypeApi.DictTypeVO) =>
  dynamic.value && row.category === 'DYNAMIC' && row.id != null && list.value.includes(row)
/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param row - 修改时选中的动态类型
 * @since 1.0.0
 */
const openForm = (type: string, row?: DictTypeApi.DictTypeVO) => {
  if (!dynamic.value || (row && !isCurrentRow(row))) return
  formRef.value.open(type, row?.id)
}

/**
 * 确认后删除选中的记录。
 *
 * @param row - 待删除的动态类型
 * @since 1.0.0
 */
const handleDelete = async (row: DictTypeApi.DictTypeVO) => {
  if (!isCurrentRow(row) || row.id == null) return
  try {
    await message.delConfirm()
    if (!isCurrentRow(row)) return
    await DictTypeApi.deleteDictType(row.id, tenantScope)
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
const handleRowCheckboxChange = (rows: DictTypeApi.DictTypeVO[]) => {
  checkedIds.value = rows.flatMap((row) => (isCurrentRow(row) && row.id != null ? [row.id] : []))
}

/**
 * 批量删除当前勾选的记录。
 *
 * @since 1.0.0
 */
const handleDeleteBatch = async () => {
  const seq = querySeq
  const ids = checkedIds.value
  if (!dynamic.value || !ids.length) return
  try {
    await message.delConfirm()
    if (seq !== querySeq || ids !== checkedIds.value || !dynamic.value) return
    await DictTypeApi.deleteDictTypeList(ids, tenantScope)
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
    const data = await DictTypeApi.exportDictType(queryParams, tenantScope)
    download.excel(data, '字典类型.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
