<template>
  <div class="category-heading flex flex-wrap items-center min-h-50px gap-y-1">
    <!-- 头部：分类名 -->
    <div class="flex items-center">
      <el-tooltip content="拖动排序" v-if="isCategorySorting">
        <Icon
          :size="22"
          icon="ic:round-drag-indicator"
          class="ml-10px category-drag-icon cursor-move text-#8a909c"
        />
      </el-tooltip>
      <h3 class="ml-12px mr-8px text-16px md:text-18px break-all">{{ categoryInfo.name }}</h3>
      <div class="color-gray-600 text-16px"> ({{ categoryInfo.modelList?.length || 0 }}) </div>
    </div>
    <!-- 头部：操作 -->
    <div class="flex-auto flex" v-show="!isCategorySorting">
      <div
        v-if="categoryInfo.modelList.length > 0"
        class="ml-20px flex items-center"
        :class="[
          'transition-transform duration-300 cursor-pointer',
          isExpand ? 'rotate-180' : 'rotate-0'
        ]"
        @click="isExpand = !isExpand"
      >
        <Icon icon="ep:arrow-down-bold" color="#999" />
      </div>
      <div
        class="category-actions ml-auto flex items-center"
        :class="isModelSorting ? 'mr-15px' : 'mr-45px'"
      >
        <template v-if="!isModelSorting">
          <el-button
            v-if="hasPermiUpdate && categoryInfo.modelList.length > 1"
            link
            type="info"
            class="mr-20px"
            @click.stop="handleModelSort"
          >
            <Icon icon="fa:sort-amount-desc" class="mr-5px" />
            排序
          </el-button>
          <el-button
            v-else-if="hasPermiCreate && !categoryInfo.modelList.length"
            link
            type="info"
            class="mr-20px"
            @click.stop="openModelForm('create')"
          >
            <Icon icon="fa:plus" class="mr-5px" />
            新建
          </el-button>
          <el-dropdown
            v-if="categoryInfo.id && checkPermi(['bpm:category:update', 'bpm:category:delete'])"
            @command="(command) => handleCategoryCommand(command, categoryInfo)"
            placement="bottom"
          >
            <el-button link type="info">
              <Icon icon="ep:setting" class="mr-5px" />
              分类
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-if="checkPermi(['bpm:category:update'])" command="handleRename">
                  重命名
                </el-dropdown-item>
                <el-dropdown-item
                  v-if="checkPermi(['bpm:category:delete'])"
                  command="handleDeleteCategory"
                >
                  删除该类
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button @click.stop="handleModelSortCancel"> 取 消 </el-button>
          <el-button type="primary" @click.stop="handleModelSortSubmit"> 保存排序 </el-button>
        </template>
      </div>
    </div>
  </div>

  <!-- 模型列表 -->
  <el-collapse-transition>
    <div v-show="isExpand">
      <el-table
        v-if="modelList && modelList.length > 0"
        ref="tableRef"
        :data="modelList"
        row-key="id"
        :header-cell-style="tableHeaderStyle"
        :cell-style="tableCellStyle"
        :row-style="{ height: '68px' }"
      >
        <el-table-column label="流程名" prop="name" min-width="220">
          <template #default="{ row }">
            <div class="flex items-center">
              <el-tooltip content="拖动排序" v-if="isModelSorting">
                <Icon
                  icon="ic:round-drag-indicator"
                  class="drag-icon cursor-move text-#8a909c mr-10px"
                />
              </el-tooltip>
              <el-image v-if="row.icon" :src="row.icon" class="h-38px w-38px mr-10px rounded" />
              <div v-else class="flow-icon">
                <span style="font-size: 12px; color: #fff">{{ subString(row.name, 0, 2) }}</span>
              </div>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="可见范围" prop="startUserIds" min-width="150">
          <template #default="{ row }">
            <el-text v-if="!row.startUsers?.length && !row.startDepts?.length"> 全部可见 </el-text>
            <el-text v-else-if="row.startUsers.length === 1">
              {{ row.startUsers[0].nickname }}
            </el-text>
            <el-text v-else-if="row.startDepts?.length === 1">
              {{ row.startDepts[0].name }}
            </el-text>
            <el-text v-else-if="row.startDepts?.length > 1">
              <el-tooltip
                class="box-item"
                effect="dark"
                placement="top"
                :content="row.startDepts.map((dept: any) => dept.name).join('、')"
              >
                {{ row.startDepts[0].name }}等 {{ row.startDepts.length }} 个部门可见
              </el-tooltip>
            </el-text>
            <el-text v-else>
              <el-tooltip
                class="box-item"
                effect="dark"
                placement="top"
                :content="row.startUsers.map((user: any) => user.nickname).join('、')"
              >
                {{ row.startUsers[0].nickname }}等 {{ row.startUsers.length }} 人可见
              </el-tooltip>
            </el-text>
          </template>
        </el-table-column>
        <el-table-column label="流程类型" prop="type" min-width="120">
          <template #default="{ row }">
            <dict-tag :value="row.type" :type="DICT_TYPE.BPM_MODEL_TYPE" />
          </template>
        </el-table-column>
        <el-table-column label="表单信息" prop="formType" min-width="150">
          <template #default="scope">
            <el-button
              v-if="scope.row.formType === BpmModelFormType.NORMAL"
              type="primary"
              link
              @click="handleFormDetail(scope.row)"
            >
              <span>{{ scope.row.formName }}</span>
            </el-button>
            <el-button
              v-else-if="scope.row.formType === BpmModelFormType.CUSTOM"
              type="primary"
              link
              @click="handleFormDetail(scope.row)"
            >
              <span>{{ scope.row.formCustomCreatePath }}</span>
            </el-button>
            <label v-else>暂无表单</label>
          </template>
        </el-table-column>
        <el-table-column label="最后发布" prop="deploymentTime" min-width="250">
          <template #default="scope">
            <div class="flex items-center">
              <span v-if="scope.row.processDefinition" class="w-150px">
                {{ formatDate(scope.row.processDefinition.deploymentTime) }}
              </span>
              <el-tag v-if="scope.row.processDefinition">
                v{{ scope.row.processDefinition.version }}
              </el-tag>
              <el-tag v-else type="warning">未部署</el-tag>
              <el-tag
                v-if="scope.row.processDefinition?.suspensionState === 2"
                type="warning"
                class="ml-10px"
              >
                已停用
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" :fixed="isMobile ? false : 'right'">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="openModelForm('update', scope.row.id)"
              :disabled="!isManagerUser(scope.row) && !hasPermiUpdate"
            >
              修改
            </el-button>
            <el-button
              v-if="hasPermiCreate"
              link
              type="primary"
              @click="openModelForm('copy', scope.row.id)"
              :disabled="!isManagerUser(scope.row) && !hasPermiUpdate"
            >
              复制
            </el-button>
            <el-button
              link
              class="!ml-5px"
              type="primary"
              @click="handleDeploy(scope.row)"
              :disabled="!isManagerUser(scope.row) && !hasPermiDeploy"
            >
              发布
            </el-button>
            <el-dropdown
              class="!align-middle ml-5px"
              @command="(command) => handleModelCommand(command, scope.row)"
              v-if="hasPermiMore"
            >
              <el-button type="primary" link>更多</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="handleDefinitionList" v-if="hasPermiPdQuery">
                    历史
                  </el-dropdown-item>
                  <el-dropdown-item command="handleExport" v-if="hasPermiExport">
                    导出
                  </el-dropdown-item>
                  <el-dropdown-item
                    command="handleReport"
                    v-if="
                      checkPermi(['bpm:process-instance:manager-query']) &&
                      scope.row.processDefinition
                    "
                    :disabled="!isManagerUser(scope.row)"
                  >
                    报表
                  </el-dropdown-item>
                  <el-dropdown-item
                    command="handleChangeState"
                    v-if="hasPermiUpdate && scope.row.processDefinition"
                    :disabled="!isManagerUser(scope.row)"
                  >
                    {{ scope.row.processDefinition.suspensionState === 1 ? '停用' : '启用' }}
                  </el-dropdown-item>
                  <el-dropdown-item
                    type="danger"
                    command="handleClean"
                    v-if="checkPermi(['bpm:model:clean'])"
                    :disabled="!isManagerUser(scope.row)"
                  >
                    清理
                  </el-dropdown-item>
                  <el-dropdown-item
                    type="danger"
                    command="handleDelete"
                    v-if="hasPermiDelete"
                    :disabled="!isManagerUser(scope.row)"
                  >
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-collapse-transition>

  <!-- 弹窗：重命名分类 -->
  <Dialog :fullscreen="false" class="rename-dialog" v-model="renameCategoryVisible" width="400">
    <template #title>
      <div class="pl-10px font-bold text-18px"> 重命名分类 </div>
    </template>
    <div class="px-30px">
      <el-input v-model="renameCategoryForm.name" />
    </div>
    <template #footer>
      <div class="pr-25px pb-25px">
        <el-button @click="renameCategoryVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleRenameConfirm">确 定</el-button>
      </div>
    </template>
  </Dialog>

  <!-- 弹窗：表单详情 -->
  <Dialog title="表单详情" :fullscreen="true" v-model="formDetailVisible">
    <form-create :rule="formDetailPreview.rule" :option="formDetailPreview.option" />
  </Dialog>
</template>

<script lang="ts" setup>
import { DICT_TYPE } from '@/utils/dict'
import { CategoryApi, CategoryVO } from '@/api/bpm/category'
import Sortable from 'sortablejs'
import { formatDate } from '@/utils/formatTime'
import * as ModelApi from '@/api/bpm/model'
import * as FormApi from '@/api/bpm/form'
import { setConfAndFields2 } from '@/utils/formCreate'
import { useFormCreate } from '@/plugins/formCreate'
import { BpmModelFormType } from '@/utils/constants'
import { checkPermi } from '@/utils/permission'
import { getCurrentUserId } from '@/utils/auth'
import { useAppStore } from '@/store/modules/app'
import { cloneDeep, isEqual } from 'lodash-es'
import { useDebounceFn } from '@vueuse/core'
import { subString } from '@/utils/index'
import download from '@/utils/download'

defineOptions({ name: 'BpmModel' })

useFormCreate() // 按需安装 form-create，需在渲染表单之前

/**
 * 优化 Props 类型定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface UserInfo {
  /**
   * 用户昵称。
   *
   * @since 1.0.0
   */
  nickname: string
  [key: string]: any
}

/**
 * 流程定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface ProcessDefinition {
  /**
   * 部署时间。
   *
   * @since 1.0.0
   */
  deploymentTime: string
  /**
   * 版本号。
   *
   * @since 1.0.0
   */
  version: number
  /**
   * 流程定义的挂起状态。
   *
   * @since 1.0.0
   */
  suspensionState: number
}

/**
 * 模型信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface ModelInfo {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 图标标识。
   *
   * @since 1.0.0
   */
  icon?: string
  /**
   * 起始用户。
   *
   * @since 1.0.0
   */
  startUsers?: UserInfo[]
  /**
   * 流程定义。
   *
   * @since 1.0.0
   */
  processDefinition?: ProcessDefinition
  /**
   * 表单类型。
   *
   * @since 1.0.0
   */
  formType?: number
  /**
   * 表单编号。
   *
   * @since 1.0.0
   */
  formId?: EntityId
  /**
   * 表单名字。
   *
   * @since 1.0.0
   */
  formName?: string
  /**
   * 表单自定义创建路径。
   *
   * @since 1.0.0
   */
  formCustomCreatePath?: string
  /**
   * 可管理用户编号数组。
   *
   * @since 1.0.0
   */
  managerUserIds?: EntityId[]
  [key: string]: any
}

/**
 * 分类信息属性。
 *
 * @author HuWillis
 * @since 1.0.0
 */
interface CategoryInfoProps {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: EntityId
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 模型列表。
   *
   * @since 1.0.0
   */
  modelList: ModelInfo[]
}

/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps<{
  /**
   * 分类信息。
   *
   * @since 1.0.0
   */
  categoryInfo: CategoryInfoProps
  /**
   * 是否启用 CategorySorting 状态。
   *
   * @since 1.0.0
   */
  isCategorySorting: boolean
}>()

/**
 * 向父组件发送状态变更和操作结果。
 *
 * @since 1.0.0
 */
const emit = defineEmits(['success'])
const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化
const { push } = useRouter() // 路由
/**
 * 是否黑暗模式。
 *
 * @since 1.0.0
 */
const isDark = computed(() => useAppStore().getIsDark)
const isMobile = computed(() => useAppStore().getMobile)
const router = useRouter() // 路由

/**
 * 是否正处于排序状态。
 *
 * @since 1.0.0
 */
const isModelSorting = ref(false)
/**
 * 原始数据。
 *
 * @since 1.0.0
 */
const originalData = ref<ModelInfo[]>([])
/**
 * 模型列表。
 *
 * @since 1.0.0
 */
const modelList = ref<ModelInfo[]>([])
/**
 * 是否处于展开状态。
 *
 * @since 1.0.0
 */
const isExpand = ref(false)

/**
 * 使用 computed 优化表格样式计算。
 *
 * @since 1.0.0
 */
const tableHeaderStyle = computed(() => ({
  backgroundColor: isDark.value ? '' : '#edeff0',
  paddingLeft: '10px'
}))

const tableCellStyle = computed(() => ({
  paddingLeft: '10px'
}))

/**
 * 权限校验：通过 computed 解决列表的卡顿问题。
 *
 * @since 1.0.0
 */
const hasPermiCreate = computed(() => {
  return checkPermi(['bpm:model:create'])
})
const hasPermiUpdate = computed(() => {
  return checkPermi(['bpm:model:update'])
})
const hasPermiDelete = computed(() => {
  return checkPermi(['bpm:model:delete'])
})
const hasPermiDeploy = computed(() => {
  return checkPermi(['bpm:model:deploy'])
})
const hasPermiExport = computed(() => {
  return checkPermi(['bpm:model:export'])
})
const hasPermiMore = computed(() => {
  return checkPermi([
    'bpm:process-definition:query',
    'bpm:model:update',
    'bpm:model:delete',
    'bpm:model:export',
    'bpm:process-instance:manager-query',
    'bpm:model:clean'
  ])
})
const hasPermiPdQuery = computed(() => {
  return checkPermi(['bpm:process-definition:query'])
})

/**
 * '更多'操作按钮。
 *
 * @param command - 操作命令
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleModelCommand = (command: string, row: any) => {
  switch (command) {
    case 'handleDefinitionList':
      handleDefinitionList(row)
      break
    case 'handleDelete':
      handleDelete(row)
      break
    case 'handleExport':
      handleExport(row)
      break
    case 'handleChangeState':
      handleChangeState(row)
      break
    case 'handleClean':
      handleClean(row)
      break
    case 'handleReport':
      router.push({
        name: 'BpmProcessInstanceReport',
        query: {
          processDefinitionId: row.processDefinition.id,
          processDefinitionKey: row.key
        }
      })
      break
    default:
      break
  }
}

/**
 * 按当前筛选条件导出数据。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleExport = async (row: any) => {
  const data = await ModelApi.exportModel(row.id)
  download.json(new Blob([JSON.stringify(data, null, 2)]), `${row.key || row.name || 'model'}.json`)
  message.success('导出成功')
}

/**
 * '分类'操作按钮。
 *
 * @param command - 操作命令
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleCategoryCommand = async (command: string, row: any) => {
  switch (command) {
    case 'handleRename':
      renameCategoryForm.value = await CategoryApi.getCategory(row.id)
      renameCategoryVisible.value = true
      break
    case 'handleDeleteCategory':
      await handleDeleteCategory()
      break
    default:
      break
  }
}

/**
 * 确认后删除选中的记录。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleDelete = async (row: any) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await ModelApi.deleteModel(row.id)
    message.success(t('common.delSuccess'))
    emit('success')
  } catch {}
}

/**
 * 清理按钮操作。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleClean = async (row: any) => {
  try {
    // 清理的二次确认
    await message.confirm('是否确认清理流程名字为"' + row.name + '"的数据项?')
    // 发起清理
    await ModelApi.cleanModel(row.id)
    message.success('清理成功')
    emit('success')
  } catch {}
}

/**
 * 更新状态操作。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleChangeState = async (row: any) => {
  const state = row.processDefinition.suspensionState
  const newState = state === 1 ? 2 : 1
  try {
    // 修改状态的二次确认
    const id = row.id
    const statusState = state === 1 ? '停用' : '启用'
    const content = '是否确认' + statusState + '流程名字为"' + row.name + '"的数据项?'
    await message.confirm(content)
    // 发起修改状态
    await ModelApi.updateModelState(id, newState)
    message.success(statusState + '成功')
    emit('success')
  } catch {}
}

/**
 * 发布流程。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleDeploy = async (row: any) => {
  try {
    await message.confirm('是否确认发布该流程？')
    // 发起部署
    await ModelApi.deployModel(row.id)
    message.success(t('发布成功'))
    emit('success')
  } catch {}
}

/**
 * 跳转到指定流程定义列表。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleDefinitionList = (row: any) => {
  push({
    name: 'BpmProcessDefinition',
    query: {
      key: row.key
    }
  })
}

/**
 * 流程表单的详情按钮操作。
 *
 * @since 1.0.0
 */
const formDetailVisible = ref(false)
const formDetailPreview = ref({
  rule: [],
  option: {}
})
/**
 * 展示所选记录的表单详情。
 *
 * @param row - 当前数据行
 * @since 1.0.0
 */
const handleFormDetail = async (row: any) => {
  if (row.formType == BpmModelFormType.NORMAL) {
    // 设置表单
    const data = await FormApi.getForm(row.formId)
    setConfAndFields2(formDetailPreview, data.conf, data.fields)
    // 弹窗打开
    formDetailVisible.value = true
  } else {
    await push({
      path: row.formCustomCreatePath
    })
  }
}

/**
 * 判断是否可以操作。
 *
 * @param row - 当前数据行
 * @returns 满足条件时返回 true，否则返回 false
 * @since 1.0.0
 */
const isManagerUser = (row: any) => {
  const userId = getCurrentUserId()
  return row.managerUserIds && row.managerUserIds.includes(userId)
}

/**
 * 处理模型的排序 *。
 *
 * @since 1.0.0
 */
const handleModelSort = () => {
  if (isModelSorting.value) {
    // 如果已经在排序状态，则取消排序
    handleModelSortCancel()
  } else {
    // 保存初始数据
    originalData.value = cloneDeep(props.categoryInfo.modelList)
    isModelSorting.value = true
  }
}

/**
 * 处理模型的排序提交。
 *
 * @since 1.0.0
 */
const handleModelSortSubmit = async () => {
  // 保存排序
  const ids = modelList.value.map((item: any) => item.id)
  await ModelApi.updateModelSortBatch(ids)
  isModelSorting.value = false
  message.success('排序模型成功')
  emit('success')
}

/**
 * 处理模型的排序取消。
 *
 * @since 1.0.0
 */
const handleModelSortCancel = () => {
  // 恢复初始数据
  modelList.value = cloneDeep(originalData.value)
  isModelSorting.value = false
}

const tableRef = ref<{ $el: HTMLElement }>()
// 按实际表格绑定拖拽，避免分类名包含空格或标点时选择器失效、重复排序时叠加事件。
watchEffect(
  (onCleanup) => {
    if (!isModelSorting.value) return
    const table = tableRef.value?.$el.querySelector<HTMLElement>('.el-table__body-wrapper tbody')
    if (!table) return
    const sortable = Sortable.create(table, {
      animation: 150,
      draggable: '.el-table__row',
      handle: '.drag-icon',
      /**
       * 响应结束位置。
       *
       * @since 1.0.0
       */
      onEnd: ({ newDraggableIndex, oldDraggableIndex }) => {
        if (oldDraggableIndex !== newDraggableIndex) {
          modelList.value.splice(
            newDraggableIndex ?? 0,
            0,
            modelList.value.splice(oldDraggableIndex ?? 0, 1)[0]
          )
        }
      }
    })
    onCleanup(() => sortable.destroy())
  },
  { flush: 'post' }
)

/** 更新 modelList 模型列表 */
const updateModeList = useDebounceFn(() => {
  const newModelList = props.categoryInfo.modelList
  if (!isEqual(modelList.value, newModelList)) {
    modelList.value = cloneDeep(newModelList)
    if (newModelList?.length > 0) {
      isExpand.value = true
    }
  }
}, 100)

/**
 * 重命名弹窗确定。
 *
 * @since 1.0.0
 */
const renameCategoryVisible = ref(false)
const renameCategoryForm = ref({
  name: ''
})
/**
 * 向父组件发送 success 事件。
 *
 * @since 1.0.0
 */
const handleRenameConfirm = async () => {
  if (renameCategoryForm.value?.name.length === 0) {
    return message.warning('请输入名称')
  }
  // 发起修改
  await CategoryApi.updateCategory(renameCategoryForm.value as CategoryVO)
  message.success('重命名成功')
  renameCategoryVisible.value = false
  emit('success')
}

/**
 * 删除分类。
 *
 * @since 1.0.0
 */
const handleDeleteCategory = async () => {
  try {
    if (props.categoryInfo.modelList.length > 0) {
      return message.warning('该分类下仍有流程定义,不允许删除')
    }
    await message.confirm('确认删除分类吗?')
    // 发起删除
    await CategoryApi.deleteCategory(props.categoryInfo.id)
    message.success(t('common.delSuccess'))
    emit('success')
  } catch {}
}

/**
 * 添加/修改/复制流程模型弹窗。
 *
 * @param type - 类型标识
 * @param id - 记录编号
 * @since 1.0.0
 */
const openModelForm = async (type: string, id?: EntityId) => {
  if (type === 'create') {
    await push({ name: 'BpmModelCreate' })
  } else {
    await push({
      name: 'BpmModelUpdate',
      params: { id, type }
    })
  }
}

watchEffect(() => {
  if (props.categoryInfo?.modelList) {
    updateModeList()
  }

  if (props.isCategorySorting) {
    isExpand.value = false
  }
})
</script>

<style lang="scss">
.rename-dialog.el-dialog {
  padding: 0 !important;

  .el-dialog__header {
    border-bottom: none;
  }

  .el-dialog__footer {
    border-top: none !important;
  }
}
</style>
<style lang="scss" scoped>
.flow-icon {
  display: flex;
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  margin-right: 10px;
  background-color: var(--el-color-primary);
  border-radius: 0.25rem;
  align-items: center;
  justify-content: center;
}

@media (width <= 767px) {
  .category-heading {
    padding-block: 10px;

    .category-actions {
      margin-right: 10px;
    }
  }
}

.category-draggable-model {
  :deep(.el-table__cell) {
    overflow: hidden;
    border-bottom: none !important;
  }

  // 优化表格渲染性能
  :deep(.el-table__body) {
    will-change: transform;
    transform: translateZ(0);
  }
}
</style>
