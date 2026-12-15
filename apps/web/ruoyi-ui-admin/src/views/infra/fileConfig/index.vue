<template>
  <doc-alert title="上传下载" url="https://doc.iocoder.cn/file/" />

  <!-- 搜索 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="配置名" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入配置名"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="存储器" prop="storage">
        <el-select
          v-model="queryParams.storage"
          placeholder="请选择存储器"
          clearable
          class="!w-240px"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.INFRA_FILE_STORAGE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['infra:file-config:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="checkedIds.length === 0"
          @click="handleDeleteBatch"
          v-hasPermi="['infra:file-config:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" @selection-change="handleRowCheckboxChange">
      <el-table-column type="selection" width="55" />
      <el-table-column label="编号" align="center" prop="id" />
      <el-table-column label="配置名" align="center" prop="name" />
      <el-table-column label="存储器" align="center" prop="storage">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.INFRA_FILE_STORAGE" :value="scope.row.storage" />
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="主配置" align="center" prop="primary">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.INFRA_BOOLEAN_STRING" :value="scope.row.master" />
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        width="180"
        :formatter="dateFormatter"
      />
      <el-table-column label="操作" align="center" width="240px">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-hasPermi="['infra:file-config:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="primary"
            :disabled="scope.row.master"
            @click="handleMaster(scope.row.id)"
            v-hasPermi="['infra:file-config:update']"
          >
            主配置
          </el-button>
          <el-button link type="primary" @click="handleTest(scope.row.id)"> 测试 </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['infra:file-config:delete']"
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
  <el-dialog v-model="showPreview" title="测试文件" width="420px" @closed="previewUrl = ''">
    <img v-if="previewUrl" class="w-full" :src="previewUrl" alt="测试文件" />
  </el-dialog>
  <FileConfigForm ref="formRef" @success="getList" />
</template>
<script lang="ts" setup>
import { loadTenantImage } from '@/hooks/web/useTenantFile'
import * as FileConfigApi from '@/api/infra/fileConfig'
import FileConfigForm from './FileConfigForm.vue'
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'

defineOptions({ name: 'InfraFileConfig' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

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
  name: undefined,
  storage: undefined,
  createTime: []
})
/**
 * 查询表单实例，用于重置筛选条件。
 *
 * @since 1.0.0
 */
const queryFormRef = ref()

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    const data = await FileConfigApi.getFileConfigPage(queryParams)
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
/**
 * 根据操作类型打开新增或编辑表单。
 *
 * @param type - 类型标识
 * @param id - 记录编号
 * @since 1.0.0
 */
const openForm = (type: string, id?: EntityId) => {
  formRef.value.open(type, id)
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
    await FileConfigApi.deleteFileConfig(id)
    message.success(t('common.delSuccess'))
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
const handleRowCheckboxChange = (rows) => {
  checkedIds.value = rows.map((row) => row.id)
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
    await FileConfigApi.deleteFileConfigList(checkedIds.value)
    checkedIds.value = []
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/**
 * 主配置按钮操作。
 *
 * @param id - 记录编号
 * @since 1.0.0
 */
const handleMaster = async (id) => {
  try {
    await message.confirm('是否确认修改配置编号为"' + id + '"的数据项为主配置?')
    await FileConfigApi.updateFileConfigMaster(id)
    message.success(t('common.updateSuccess'))
    await getList()
  } catch {}
}

const showPreview = ref(false)
const previewUrl = ref('')

/**
 * 测试按钮操作。
 *
 * @param id - 记录编号
 * @since 1.0.0
 */
const handleTest = async (id) => {
  try {
    const response = await FileConfigApi.testFileConfig(id)
    await message.confirm('是否要访问该文件？', '测试上传成功')
    previewUrl.value = await loadTenantImage(response)
    showPreview.value = true
  } catch {}
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
