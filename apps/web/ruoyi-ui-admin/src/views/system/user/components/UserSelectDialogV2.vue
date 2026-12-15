<!--
  系统用户弹窗选择器（V2，支持单选/多选）

  对齐 MdVendorSelectDialog 架构模式 + userSelect 左侧部门树
  搜索字段 & 展示字段：用户名称、用户昵称、部门、手机号码

  Props:
    multiple — true 多选（checkbox），false 单选（radio）；默认 true
    deptId   — 部门 ID
  Events:
    selected(rows: UserVO[]) — 确认选择后触发，单选时数组长度为 1
  Expose:
    open(selectedIds?: EntityId[]) — 打开弹窗，可传入已选 ID 用于预选高亮
-->
<template>
  <Dialog :title="title" v-model="dialogVisible" width="80%" align-center append-to-body>
    <el-row class="h-[calc(100vh-196px)]" :gutter="15">
      <!-- 左侧部门树 -->
      <el-col class="h-full" :span="5" :xs="24">
        <ContentWrap class="h-full" :body-style="{ height: '100%', '--el-card-padding': '0px' }">
          <DeptTreeSelect ref="deptTreeRef" @node-click="handleDeptNodeClick" />
        </ContentWrap>
      </el-col>
      <!-- 右侧：搜索表单 + 用户表格 -->
      <el-col class="h-full overflow-auto" :span="19" :xs="24">
        <ContentWrap>
          <el-form class="-mb-[15px]" :inline="true" :model="queryParams" label-width="72px">
            <el-form-item label="用户名称">
              <el-input
                v-model="queryParams.username"
                placeholder="请输入用户名称"
                clearable
                @keyup.enter="handleQuery"
                class="!w-240px"
              />
            </el-form-item>
            <el-form-item label="用户昵称">
              <el-input
                v-model="queryParams.nickname"
                placeholder="请输入用户昵称"
                clearable
                @keyup.enter="handleQuery"
                class="!w-240px"
              />
            </el-form-item>
            <el-form-item label="手机号码">
              <el-input
                v-model="queryParams.mobile"
                placeholder="请输入手机号码"
                clearable
                @keyup.enter="handleQuery"
                class="!w-240px"
              />
            </el-form-item>
            <el-form-item label="状态">
              <el-select
                v-model="queryParams.status"
                placeholder="请选择状态"
                clearable
                class="!w-240px"
              >
                <el-option
                  v-for="dict in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button @click="handleQuery">
                <Icon icon="ep:search" class="mr-5px" /> 搜索
              </el-button>
              <el-button @click="resetQuery">
                <Icon icon="ep:refresh" class="mr-5px" /> 重置
              </el-button>
            </el-form-item>
          </el-form>
        </ContentWrap>
        <!-- 数据表格：单选 radio / 多选 checkbox 统一在一个 table 内 -->
        <ContentWrap
          class="h-[calc(100%-var(--content-wrap-padding,10px)*2-var(--content-wrap-margin,15px)*2-32px*2-3px*2-2px)] !mb-0"
          :body-style="{ height: '100%', padding: 'var(--content-wrap-padding,10px)' }"
        >
          <el-table
            ref="tableRef"
            class="!h-[calc(100%-32px-30px+var(--content-wrap-padding,10px))]"
            v-loading="loading"
            :data="list"
            :stripe="true"
            :show-overflow-tooltip="true"
            row-key="id"
            :highlight-current-row="!multiple"
            @selection-change="handleSelectionChange"
            @row-click="handleRowClick"
            @row-dblclick="handleRowDblClick"
          >
            <!-- 多选：checkbox（reserve-selection 保证跨页勾选不丢失） -->
            <el-table-column
              v-if="multiple"
              type="selection"
              :selectable="selectable"
              :reserve-selection="true"
              width="50"
              align="center"
            />
            <!-- 单选：radio -->
            <el-table-column v-else width="50" align="center">
              <template #default="{ row }">
                <el-radio
                  v-model="selectedRadioId"
                  :value="row.id"
                  class="radio-no-label"
                  :disabled="row.disabled"
                  @change="handleRadioChange(row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="用户编号" align="center" prop="id" width="150" />
            <el-table-column label="用户名称" align="center" prop="username" width="150" />
            <el-table-column label="用户昵称" align="left" prop="nickname" min-width="150" />
            <el-table-column label="部门" align="center" prop="deptName" width="150" />
            <el-table-column label="手机号码" align="center" prop="mobile" width="130" />
            <el-table-column label="状态" align="center" prop="status" width="80">
              <template #default="scope">
                <dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="scope.row.status" />
              </template>
            </el-table-column>
            <el-table-column
              label="创建时间"
              align="center"
              prop="createTime"
              :formatter="dateFormatter"
              width="180"
            />
          </el-table>
          <Pagination
            :total="total"
            v-model:page="queryParams.pageNo"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
          />
        </ContentWrap>
      </el-col>
    </el-row>
    <template #footer>
      <el-button type="primary" @click="confirmSelect">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { CommonStatusEnum } from '@/utils/constants'
import * as UserApi from '@/api/system/user'
import DeptTreeSelect from '@/views/system/dept/components/DeptTreeSelect.vue'
import { dateFormatter } from '@/utils/formatTime'

defineOptions({ name: 'UserSelectDialogV2' })

/**
 * 用户选择行。
 *
 * @author HuWillis
 * @since 1.0.0
 */
type UserSelectRow = UserApi.UserVO & {
  /**
   * 是否禁用交互。
   *
   * @since 1.0.0
   */
  disabled?: boolean
}

const props = withDefaults(
  defineProps<{
    /**
     * 显示标题。
     *
     * @since 1.0.0
     */
    title?: string
    /**
     * true 多选（checkbox），false 单选（radio）
     *
     * @since 1.0.0
     */
    multiple?: boolean
    /**
     * 部门 ID。
     *
     * @since 1.0.0
     */
    deptId?: EntityId
  }>(),
  {
    title: '人员选择',
    multiple: true
  }
)

const message = useMessage()
/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits<{
  /**
   * 当前选中项。
   *
   * @since 1.0.0
   */
  selected: [rows: UserApi.UserVO[], activityId?: any]
}>()

/**
 * 控制对话框的显示和隐藏。
 *
 * @since 1.0.0
 */
const dialogVisible = ref(false)
/**
 * 等待请求完成时显示加载状态。
 *
 * @since 1.0.0
 */
const loading = ref(false)
/**
 * 当前页展示的数据列表。
 *
 * @since 1.0.0
 */
const list = ref<UserSelectRow[]>([])
/**
 * 符合筛选条件的记录总数。
 *
 * @since 1.0.0
 */
const total = ref(0)
const activityId = ref()

/**
 * ==================== 部门树 ====================。
 *
 * @since 1.0.0
 */
const deptTreeRef = ref() // 部门树 Ref

/**
 * 部门节点点击。
 *
 * @param deptId - 所属部门编号
 * @since 1.0.0
 */
const handleDeptNodeClick = (deptId: EntityId | undefined) => {
  queryParams.deptId = deptId
  handleQuery()
}

/**
 * 表格实例，用于读取或更新选中状态。
 *
 * @since 1.0.0
 */
const tableRef = ref() // 表格 Ref
/**
 * 多选模式：选中行。
 *
 * @since 1.0.0
 */
const selectedRows = ref<UserSelectRow[]>([])
/**
 * 单选模式：选中 ID。
 *
 * @since 1.0.0
 */
const selectedRadioId = ref<EntityId>()
/**
 * 单选模式：选中行对象。
 *
 * @since 1.0.0
 */
const currentRadioRow = ref<UserSelectRow>()
/**
 * 打开弹窗时传入的已选 ID。
 *
 * @since 1.0.0
 */
const preSelectedIds = ref<EntityId[]>([])
/**
 * 打开弹窗时传入的禁选 ID。
 *
 * @since 1.0.0
 */
const preDisabledIds = ref<EntityId[]>([])

/**
 * 多选：是否可以选中。
 *
 * @param row - 当前数据行
 * @returns 多选：是否可以选中的结果
 * @since 1.0.0
 */
const selectable = (row: UserSelectRow) => {
  return !preDisabledIds.value.includes(row.id)
}

/**
 * 多选：checkbox 变化。
 *
 * @param rows - 选中的数据行
 * @since 1.0.0
 */
const handleSelectionChange = (rows: UserSelectRow[]) => {
  if (props.multiple) {
    selectedRows.value = rows
  }
}

/**
 * 单选：radio 变化。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleRadioChange = (row: UserSelectRow) => {
  currentRadioRow.value = row
}

/**
 * 单击行：单选模式下点击整行即选中（降低操作成本），多选不处理（避免和 dblclick 冲突）
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleRowClick = (row: UserSelectRow) => {
  if (row.disabled) {
    return
  }
  if (props.multiple) {
    return
  }
  selectedRadioId.value = row.id
  currentRadioRow.value = row
}

/**
 * 双击行：多选模式切换勾选，单选模式直接确认。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleRowDblClick = (row: UserSelectRow) => {
  if (row.disabled) {
    return
  }
  if (props.multiple) {
    tableRef.value?.toggleRowSelection(row)
    return
  }
  selectedRadioId.value = row.id
  currentRadioRow.value = row
  confirmSelect()
}

/**
 * 列表查询使用的筛选和分页条件。
 *
 * @since 1.0.0
 */
const queryParams = reactive({
  pageNo: 1, // 页码
  pageSize: 10, // 每页条数
  username: undefined as string | undefined, // 用户名称
  nickname: undefined as string | undefined, // 用户昵称
  mobile: undefined as string | undefined, // 手机号码
  status: CommonStatusEnum.ENABLE as number | undefined, // 状态：默认只查启用
  deptId: undefined as EntityId | undefined // 部门 ID（从左侧树选择）
})

/**
 * 按当前条件加载列表数据。
 *
 * @since 1.0.0
 */
const getList = async () => {
  loading.value = true
  try {
    const data = await UserApi.getUserPage(queryParams)
    list.value = data.list
    total.value = data.total
    list.value.forEach((row) => {
      row.disabled = preDisabledIds.value.includes(row.id)
    })
    await nextTick()
    applyPreSelection()
  } finally {
    loading.value = false
  }
}

/**
 * 恢复预选状态（当前页可见范围内）
 *
 * @since 1.0.0
 */
const applyPreSelection = () => {
  if (preSelectedIds.value.length === 0) {
    return
  }
  if (props.multiple) {
    const table = tableRef.value
    if (!table) {
      return
    }
    list.value.forEach((row) => {
      if (preSelectedIds.value.includes(row.id)) {
        table.toggleRowSelection(row, true)
      }
    })
  } else {
    const match = list.value.find((row) => preSelectedIds.value.includes(row.id))
    if (match) {
      selectedRadioId.value = match.id
      currentRadioRow.value = match
    }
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
  queryParams.username = undefined
  queryParams.mobile = undefined
  queryParams.status = CommonStatusEnum.ENABLE
  queryParams.deptId = undefined
  // 清空部门树选中
  deptTreeRef.value?.reset()
  handleQuery()
}

/**
 * 确认选择。
 *
 * @since 1.0.0
 */
const confirmSelect = () => {
  if (props.multiple) {
    if (selectedRows.value.length === 0) {
      message.warning('请至少选择一条数据')
      return
    }
    emit('selected', selectedRows.value, activityId.value)
  } else {
    if (!currentRadioRow.value) {
      message.warning('请选择一条数据')
      return
    }
    emit('selected', [currentRadioRow.value], activityId.value)
  }
  dialogVisible.value = false
}

// ==================== 打开弹窗 ====================

/**
 * 打开弹窗，可传入已选 ID 用于预选高亮。
 *
 * @param selectedIds - 已选项编号集合
 * @param disabledIds - 停用编号集合
 * @param _activityId - 活动编号
 * @since 1.0.0
 */
const open = async (selectedIds?: EntityId[], disabledIds?: EntityId[], _activityId?: any) => {
  preDisabledIds.value = disabledIds ?? []
  activityId.value = _activityId
  dialogVisible.value = true
  // 重置查询条件 + 页码，避免二次打开继承上次过滤上下文
  queryParams.username = undefined
  queryParams.mobile = undefined
  queryParams.status = CommonStatusEnum.ENABLE
  queryParams.deptId = props.deptId
  queryParams.pageNo = 1
  // 清空上一次的选中状态
  selectedRows.value = []
  selectedRadioId.value = undefined
  currentRadioRow.value = undefined
  preSelectedIds.value = (selectedIds ?? []).filter((id) => !preDisabledIds.value.includes(id))
  // 清空部门树选中 + 多选模式清空跨页缓存的勾选
  await nextTick()
  deptTreeRef.value?.reset()
  tableRef.value?.clearSelection()
  await getList()
  if (queryParams.deptId) {
    deptTreeRef.value?.setCurrent(queryParams.deptId)
  }
}
defineExpose({ open })
</script>

<style lang="scss" scoped>
/* 隐藏 radio 的 label 文字，只保留圆圈 */
.radio-no-label {
  :deep(.el-radio__label) {
    display: none;
  }
}
</style>
