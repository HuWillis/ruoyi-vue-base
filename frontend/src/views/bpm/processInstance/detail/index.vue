<template>
  <ContentWrap :bodyStyle="{ padding: '10px 20px 0' }" class="position-relative">
    <div class="processInstance-wrap-main">
      <el-scrollbar>
        <img
          class="position-absolute right-20px hidden md:block"
          width="150"
          :src="auditIconsMap[processInstance.status]"
          alt=""
        />
        <div class="flex">
          <div class="text-#878c93 min-h-15px break-all">编号：{{ id }}</div>
          <Icon icon="ep:printer" class="ml-15px cursor-pointer" @click="handlePrint" />
        </div>
        <el-divider class="!my-8px" />
        <div class="flex items-center flex-wrap gap-2 md:gap-5 mb-10px min-h-40px">
          <div class="text-20px md:text-26px font-bold break-all">{{ processInstance.name }}</div>
          <dict-tag
            v-if="processInstance.status"
            :type="DICT_TYPE.BPM_PROCESS_INSTANCE_STATUS"
            :value="processInstance.status"
          />
        </div>

        <div class="flex items-center flex-wrap gap-2 md:gap-5 mb-10px text-13px min-h-35px">
          <div
            class="bg-gray-100 h-35px rounded-3xl flex items-center p-8px gap-2 dark:color-gray-600"
          >
            <NameAvatar
              v-if="processInstance?.startUser?.avatar || processInstance?.startUser?.nickname"
              :size="28"
              :src="processInstance?.startUser?.avatar"
              :name="processInstance?.startUser?.nickname"
            />
            {{ processInstance?.startUser?.nickname }}
          </div>
          <div class="text-#878c93"> {{ formatDate(processInstance.startTime) }} 提交 </div>
        </div>

        <el-tabs v-model="activeTab">
          <!-- 表单信息 -->
          <el-tab-pane label="审批详情" name="form">
            <div class="form-scroll-area">
              <el-scrollbar>
                <el-row>
                  <el-col :span="17" :xs="24" class="!flex !flex-col formCol sm:pr-40px">
                    <!-- 表单信息 -->
                    <div
                      v-loading="processInstanceLoading"
                      class="form-box flex flex-col mb-30px flex-1"
                    >
                      <!-- 情况一：流程表单 -->
                      <div v-if="processDefinition?.formType === BpmModelFormType.NORMAL">
                        <form-create
                          v-model="detailForm.value"
                          v-model:api="fApi"
                          :option="detailForm.option"
                          :rule="detailForm.rule"
                        />
                      </div>
                      <!-- 情况二：业务表单 -->
                      <div v-if="processDefinition?.formType === BpmModelFormType.CUSTOM">
                        <BusinessFormComponent :id="processInstance.businessKey" />
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="7" :xs="24">
                    <!-- 审批记录时间线 -->
                    <ProcessInstanceTimeline :activity-nodes="activityNodes" />
                  </el-col>
                </el-row>
              </el-scrollbar>
            </div>
          </el-tab-pane>

          <!-- 流程图 -->
          <el-tab-pane label="流程图" name="diagram" lazy>
            <div class="form-scroll-area">
              <ProcessInstanceSimpleViewer
                v-show="
                  processDefinition.modelType && processDefinition.modelType === BpmModelType.SIMPLE
                "
                :loading="processInstanceLoading"
                :model-view="processModelView"
              />
              <ProcessInstanceBpmnViewer
                v-show="
                  processDefinition.modelType && processDefinition.modelType === BpmModelType.BPMN
                "
                :loading="processInstanceLoading"
                :model-view="processModelView"
              />
            </div>
          </el-tab-pane>

          <!-- 流转记录 -->
          <el-tab-pane label="流转记录" name="record">
            <div class="form-scroll-area">
              <el-scrollbar>
                <ProcessInstanceTaskList :loading="processInstanceLoading" :id="id" />
              </el-scrollbar>
            </div>
          </el-tab-pane>

          <!-- 流程评论 -->
          <el-tab-pane label="流程评论" name="comment">
            <div class="form-scroll-area">
              <el-scrollbar>
                <ProcessInstanceCommentList
                  ref="commentListRef"
                  :loading="processInstanceLoading"
                  :id="id"
                />
              </el-scrollbar>
            </div>
          </el-tab-pane>
        </el-tabs>

        <div class="b-t-solid border-t-1px border-[var(--el-border-color)]">
          <!-- 操作栏按钮 -->
          <ProcessInstanceOperationButton
            v-show="!revisionTaskId"
            ref="operationButtonRef"
            :process-instance="processInstance"
            :process-definition="processDefinition"
            :userOptions="userOptions"
            :normal-form="detailForm"
            :normal-form-api="fApi"
            :writable-fields="writableFields"
            @success="refresh"
          />
          <!-- 退回修改：当前用户是修改人时，修改表单后重新提交。按钮权限和后端 /bpm/task/resubmit 一致 -->
          <div
            v-if="revisionTaskId && checkPermi(['bpm:task:update', 'bpm:process-instance:query'])"
            class="h-50px flex items-center"
          >
            <el-button type="primary" :loading="resubmitLoading" @click="handleResubmit">
              <Icon icon="ep:promotion" />&nbsp; 重新提交
            </el-button>
          </div>
        </div>
      </el-scrollbar>
    </div>
  </ContentWrap>

  <!-- 打印预览弹窗 -->
  <PrintDialog ref="printRef" />
</template>
<script lang="ts" setup>
import { formatDate } from '@/utils/formatTime'
import { DICT_TYPE } from '@/utils/dict'
import { BpmModelType, BpmModelFormType } from '@/utils/constants'
import { setConfAndFields2 } from '@/utils/formCreate'
import { useFormCreate } from '@/plugins/formCreate'
import { registerComponent } from '@/utils/routerHelper'
import { checkPermi } from '@/utils/permission'
import { useTagsViewStore } from '@/store/modules/tagsView'
import type { Api as FormCreateApi } from '@form-create/element-ui'
import * as ProcessInstanceApi from '@/api/bpm/processInstance'
import * as TaskApi from '@/api/bpm/task'
import * as UserApi from '@/api/system/user'
import ProcessInstanceBpmnViewer from './ProcessInstanceBpmnViewer.vue'
import ProcessInstanceSimpleViewer from './ProcessInstanceSimpleViewer.vue'
import ProcessInstanceTaskList from './ProcessInstanceTaskList.vue'
import ProcessInstanceCommentList from './ProcessInstanceCommentList.vue'
import ProcessInstanceOperationButton from './ProcessInstanceOperationButton.vue'
import ProcessInstanceTimeline from './ProcessInstanceTimeline.vue'
import { FieldPermissionType } from '@/components/SimpleProcessDesignerV2/src/consts'
import {
  applySubFormsPermission,
  hasSubForm,
  isSubFieldPermissionField
} from '@/components/SimpleProcessDesignerV2/src/utils'
import { TaskStatusEnum } from '@/api/bpm/task'
import runningSvg from '@/assets/svgs/bpm/running.svg'
import approveSvg from '@/assets/svgs/bpm/approve.svg'
import rejectSvg from '@/assets/svgs/bpm/reject.svg'
import cancelSvg from '@/assets/svgs/bpm/cancel.svg'
import PrintDialog from './PrintDialog.vue'

defineOptions({ name: 'BpmProcessInstanceDetail' })
useFormCreate() // 按需安装 form-create，需在渲染表单之前
/**
 * 父组件传入的属性。
 *
 * @since 1.0.0
 */
const props = defineProps<{
  /**
   * 流程实例的编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 任务编号。
   *
   * @since 1.0.0
   */
  taskId?: string
  /**
   * 流程活动编号，用于抄送查看。
   *
   * @since 1.0.0
   */
  activityId?: string
}>()
const message = useMessage() // 消息弹窗
const { push, currentRoute } = useRouter() // 路由
const { delView } = useTagsViewStore() // 视图操作
/**
 * 退回修改中的任务编号：当前用户是修改人时，由后端返回。
 *
 * @since 1.0.0
 */
const revisionTaskId = ref<string>()
/**
 * 退回修改的批次编号：重新提交时传递，避免过期的页面提交。
 *
 * @since 1.0.0
 */
const revisionId = ref<string>()
/**
 * 重新提交的加载中。
 *
 * @since 1.0.0
 */
const resubmitLoading = ref(false)
/**
 * 流程实例的加载中。
 *
 * @since 1.0.0
 */
const processInstanceLoading = ref(false)
/**
 * 流程实例。
 *
 * @since 1.0.0
 */
const processInstance = ref<any>({})
/**
 * 流程定义。
 *
 * @since 1.0.0
 */
const processDefinition = ref<any>({})
/**
 * 流程模型视图。
 *
 * @since 1.0.0
 */
const processModelView = ref<any>({})
/**
 * 操作按钮组件 ref。
 *
 * @since 1.0.0
 */
const operationButtonRef = ref()
/**
 * 评论列表组件 ref。
 *
 * @since 1.0.0
 */
const commentListRef = ref()
const auditIconsMap = {
  [TaskStatusEnum.RUNNING]: runningSvg,
  [TaskStatusEnum.APPROVE]: approveSvg,
  [TaskStatusEnum.REJECT]: rejectSvg,
  [TaskStatusEnum.CANCEL]: cancelSvg
}

/**
 * ========== 申请信息 ==========。
 *
 * @since 1.0.0
 */
const fApi = ref<FormCreateApi>() //
/**
 * 流程实例的表单详情。
 *
 * @since 1.0.0
 */
const detailForm = ref({
  rule: [],
  option: {},
  value: {}
})

const writableFields: Array<string> = [] // 表单可以编辑的字段
/**
 * 表单字段权限，打印时沿用。
 *
 * @since 1.0.0
 */
const fieldsPermission = ref<Record<string, string>>()

/**
 * 获得详情。
 *
 * @since 1.0.0
 */
const getDetail = () => {
  // 获得审批详情
  getApprovalDetail()
  // 获得流程模型视图
  getProcessModelView()
}

/**
 * 加载流程实例。
 *
 * @since 1.0.0
 */
const BusinessFormComponent = ref<any>(null) // 异步组件
/**
 * 获取审批详情。
 *
 * @since 1.0.0
 */
const activityNodes = ref<ProcessInstanceApi.ApprovalNodeInfo[]>([]) // 审批节点信息
/**
 * 获取审批详情。
 *
 * @since 1.0.0
 */
const getApprovalDetail = async () => {
  processInstanceLoading.value = true
  try {
    const param = {
      processInstanceId: props.id,
      activityId: props.activityId,
      taskId: props.taskId
    }
    const data = await ProcessInstanceApi.getApprovalDetail(param)
    if (!data) {
      message.error('查询不到审批详情信息！')
      return
    }
    if (!data.processDefinition || !data.processInstance) {
      message.error('查询不到流程信息！')
      return
    }
    processInstance.value = data.processInstance
    processDefinition.value = data.processDefinition
    revisionTaskId.value = data.revisionTaskId
    revisionId.value = data.revisionId

    // 设置表单信息
    if (processDefinition.value.formType === BpmModelFormType.NORMAL) {
      // 获取表单字段权限
      const formFieldsPermission = data.formFieldsPermission
      fieldsPermission.value = formFieldsPermission
      // 清空可编辑字段为空
      writableFields.splice(0)
      // 子表单的子字段权限需要在渲染前写入规则，所以包含子表单时，重新设置表单
      if (detailForm.value.rule?.length > 0 && !hasSubForm(detailForm.value.rule)) {
        // 避免刷新 form-create 显示不了
        detailForm.value.value = processInstance.value.formVariables
      } else {
        setConfAndFields2(
          detailForm,
          processDefinition.value.formConf,
          processDefinition.value.formFields,
          processInstance.value.formVariables
        )
        applySubFormsPermission(detailForm.value.rule, formFieldsPermission)
      }
      nextTick().then(() => {
        fApi.value?.btn.show(false)
        fApi.value?.resetBtn.show(false)
        fApi.value?.disabled(true)
        // 设置表单字段权限
        if (formFieldsPermission) {
          Object.keys(data.formFieldsPermission)
            .filter((item) => !isSubFieldPermissionField(item)) // 子表单的子字段权限，已写入规则
            .forEach((item) => {
              setFieldPermission(item, formFieldsPermission[item])
            })
        }
      })
    } else {
      // 注意：data.processDefinition.formCustomViewPath 是组件的全路径，例如说：/crm/contract/detail/index.vue
      BusinessFormComponent.value = registerComponent(data.processDefinition.formCustomViewPath)
    }

    // 获取审批节点，显示 Timeline 的数据
    activityNodes.value = data.activityNodes

    // 获取待办任务显示操作按钮
    operationButtonRef.value?.loadTodoTask(data.todoTask)
  } finally {
    processInstanceLoading.value = false
  }
}

/**
 * 获取流程模型视图。
 *
 * @since 1.0.0
 */
const getProcessModelView = async () => {
  if (BpmModelType.BPMN === processDefinition.value?.modelType) {
    // 重置，解决 BPMN 流程图刷新不会重新渲染问题
    processModelView.value = {
      bpmnXml: ''
    }
  }
  const data = await ProcessInstanceApi.getProcessInstanceBpmnModelView(props.id)
  if (data) {
    processModelView.value = data
  }
}

/**
 * 设置表单权限。
 *
 * @param field - 绑定的数据字段
 * @param permission - 待校验的权限标识
 * @since 1.0.0
 */
const setFieldPermission = (field: string, permission: string) => {
  if (permission === FieldPermissionType.READ) {
    fApi.value?.disabled(true, field)
  }
  if (permission === FieldPermissionType.WRITE) {
    fApi.value?.disabled(false, field)
    // 加入可以编辑的字段。子字段全部隐藏的子表单已经隐藏，不加入，避免提交看不到的值
    if (!fApi.value?.getRule(field)?.hidden) {
      writableFields.push(field)
    }
  }
  if (permission === FieldPermissionType.NONE) {
    fApi.value?.hidden(true, field)
  }
}

/**
 * 重新加载当前数据。
 *
 * @since 1.0.0
 */
const refresh = () => {
  // 重新获取详情
  getDetail()
  // 重新获取评论
  commentListRef.value?.getList()
}

/**
 * 退回修改后，重新提交。
 *
 * @since 1.0.0
 */
const handleResubmit = async () => {
  if (!revisionTaskId.value) {
    return
  }
  // 校验流程表单
  try {
    await fApi.value?.validate()
  } catch {
    message.warning('表单校验不通过，请先完善表单!!')
    return
  }
  resubmitLoading.value = true
  try {
    // 只提交可编辑的字段，后端会按退回目标节点的表单字段权限校验
    const variables: Record<string, any> = {}
    writableFields.forEach((field) => {
      variables[field] = fApi.value?.getValue(field)
    })
    await TaskApi.resubmitTask({
      taskId: revisionTaskId.value,
      revisionId: revisionId.value!,
      variables
    })
    message.success('重新提交成功，等待审批人继续审批')
    // 只有待办权限的修改人，提交后不能再查看该流程详情，所以关闭当前页，回到待办列表
    if (!checkPermi(['bpm:process-instance:query'])) {
      delView(unref(currentRoute))
      await push({ name: 'BpmTodoTask' })
      return
    }
    // 刷新后，后端不再返回 revisionTaskId，切换回普通的操作栏
    refresh()
  } finally {
    resubmitLoading.value = false
  }
}

/**
 * 处理打印。
 *
 * @since 1.0.0
 */
const printRef = ref()
/**
 * 处理打印。
 *
 * @since 1.0.0
 */
const handlePrint = async () => {
  printRef.value.open(props.id, fieldsPermission.value)
}

/**
 * 当前的 Tab。
 *
 * @since 1.0.0
 */
const activeTab = ref('form')

/**
 * 初始化。
 *
 * @since 1.0.0
 */
const userOptions = ref<UserApi.UserVO[]>([]) // 用户列表
onMounted(async () => {
  getDetail()
  // 获得用户列表
  userOptions.value = await UserApi.getSimpleUserList()
})
</script>

<style lang="scss" scoped>
$wrap-padding-height: 20px;
$wrap-margin-height: 15px;
$button-height: 51px;
$process-header-height: 194px;

.processInstance-wrap-main {
  height: calc(
    100vh - var(--top-tool-height) - var(--tags-view-height) - var(--app-footer-height) - 35px
  );
  max-height: calc(
    100vh - var(--top-tool-height) - var(--tags-view-height) - var(--app-footer-height) - 35px
  );
  overflow: auto;

  .form-scroll-area {
    display: flex;
    height: calc(
      100vh - var(--top-tool-height) - var(--tags-view-height) - var(--app-footer-height) - 35px -
        $process-header-height - 40px
    );
    max-height: calc(
      100vh - var(--top-tool-height) - var(--tags-view-height) - var(--app-footer-height) - 35px -
        $process-header-height - 40px
    );
    overflow: auto;
    flex-direction: column;

    :deep(.box-card) {
      height: 100%;
      flex: 1;

      .el-card__body {
        height: 100%;
        padding: 0;
      }
    }
  }
}

.form-box {
  :deep(.el-card) {
    border: none;
  }
}
</style>
