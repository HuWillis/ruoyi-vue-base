import { TaskStatusEnum } from '@/api/bpm/task'
import * as RoleApi from '@/api/system/role'
import * as DeptApi from '@/api/system/dept'
import * as PostApi from '@/api/system/post'
import * as UserApi from '@/api/system/user'
import * as UserGroupApi from '@/api/bpm/userGroup'
import {
  SimpleFlowNode,
  CandidateStrategy,
  NodeType,
  ApproveMethodType,
  RejectHandlerType,
  ReturnApproveMode,
  NODE_DEFAULT_NAME,
  AssignStartUserHandlerType,
  AssignEmptyHandlerType,
  FieldPermissionType,
  HttpRequestParam,
  ProcessVariableEnum,
  ConditionType,
  ConditionGroup,
  COMPARISON_OPERATORS
} from './consts'
import { parseFormFields } from '@/components/FormCreate/src/utils'
import { getSubFieldPermissionField } from './utils'

/**
 * 提供 WatchNode 的状态与操作。
 *
 * @param props - 组件接收的属性
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useWatchNode(props: {
  /**
   * 当前编辑的流程节点。
   *
   * @since 1.0.0
   */
  flowNode: SimpleFlowNode
}): Ref<SimpleFlowNode> {
  const node = ref<SimpleFlowNode>(props.flowNode)
  watch(
    () => props.flowNode,
    (newValue) => {
      node.value = newValue
    }
  )
  return node
}

/**
 * 解析 formCreate 所有表单字段, 并返回。
 *
 * @param formFields - 表单项的数组
 * @returns 处理结果
 * @since 1.0.0
 */
const parseFormCreateFields = (formFields?: string[]) => {
  const result: Array<Record<string, any>> = []
  if (formFields) {
    formFields.forEach((fieldStr: string) => {
      parseFormFields(JSON.parse(fieldStr), result)
    })
  }
  return result
}

/**
 * 提供表单字段权限。
 *
 * @param defaultPermission - 默认权限
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useFormFieldsPermission(defaultPermission: FieldPermissionType) {
  // 字段权限配置. 需要有 field, title,  permissioin 属性；子表单还有 children 子字段权限
  const fieldsPermissionConfig = ref<Array<Record<string, any>>>([])

  const formType = inject<Ref<number | undefined>>('formType', ref()) // 表单类型

  const formFields = inject<Ref<string[]>>('formFields', ref([])) // 流程表单字段

  // 合并已经设置的表单字段权限，当前流程表单字段 (可能新增，或删除了字段)
  // 未设置的字段使用默认权限；未设置的子字段，权限为空，表示继承子表单
  const getNodeConfigFormFields = (nodeFormFields?: Array<Record<string, string>>) => {
    const fieldsPermission = toRaw(nodeFormFields) ?? []
    const getPermission = (field: string) => {
      return fieldsPermission.find((item) => item.field === field)?.permission
    }
    fieldsPermissionConfig.value = parseFormCreateFields(unref(formFields)).map((item) => ({
      field: item.field,
      title: item.title,
      permission: getPermission(item.field) ?? defaultPermission,
      children: item.children?.map((child: Record<string, any>) => ({
        field: child.field,
        title: child.title,
        permission: getPermission(getSubFieldPermissionField(item.field, child.field))
      }))
    }))
  }

  // 获得需要保存的表单字段权限：子表单的子字段，仅保存单独设置的权限，其余继承子表单
  const getFieldsPermission = () => {
    return fieldsPermissionConfig.value.flatMap((item) => [
      { field: item.field, title: item.title, permission: item.permission },
      ...(item.children ?? [])
        .filter((child: Record<string, any>) => child.permission)
        .map((child: Record<string, any>) => ({
          field: getSubFieldPermissionField(item.field, child.field),
          title: `${item.title}.${child.title}`,
          permission: child.permission
        }))
    ])
  }

  // 获取表单的所有字段，作为下拉框选项
  const formFieldOptions = useFormFields()

  return {
    formType,
    fieldsPermissionConfig,
    formFieldOptions,
    getNodeConfigFormFields,
    getFieldsPermission
  }
}

/**
 * 提供表单字段。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useFormFields() {
  const formFields = inject<Ref<string[]>>('formFields', ref([])) // 流程表单字段
  return parseFormCreateFields(unref(formFields))
}

// DONE @芋艿：后续需要把各种类似 useFormFieldsPermission 的逻辑，抽成一个通用方法。
/**
 * 获取表单字段和流程发起人。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useFormFieldsAndStartUser() {
  const formFields = useFormFields()
  // 添加发起人
  formFields.unshift({
    field: ProcessVariableEnum.START_USER_ID,
    title: '发起人',
    required: true
  })
  return formFields
}

/**
 * 用户任务表单类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type UserTaskFormType = {
  /**
   * 任务候选人计算策略。
   *
   * @since 1.0.0
   */
  candidateStrategy: CandidateStrategy
  /**
   * 审批方法。
   *
   * @since 1.0.0
   */
  approveMethod: ApproveMethodType
  /**
   * 角色。
   *
   * @since 1.0.0
   */
  roleIds?: EntityId[]
  /**
   * 部门。
   *
   * @since 1.0.0
   */
  deptIds?: EntityId[]
  /**
   * 部门层级。
   *
   * @since 1.0.0
   */
  deptLevel?: number
  /**
   * 用户。
   *
   * @since 1.0.0
   */
  userIds?: EntityId[]
  /**
   * 用户组。
   *
   * @since 1.0.0
   */
  userGroups?: EntityId[]
  /**
   * 岗位。
   *
   * @since 1.0.0
   */
  postIds?: EntityId[]
  /**
   * 流程表达式。
   *
   * @since 1.0.0
   */
  expression?: string
  /**
   * 表单内用户字段。
   *
   * @since 1.0.0
   */
  formUser?: string
  /**
   * 表单内部门字段。
   *
   * @since 1.0.0
   */
  formDept?: string
  /**
   * 审批通过比例。
   *
   * @since 1.0.0
   */
  approveRatio?: number
  /**
   * 驳回处理器类型。
   *
   * @since 1.0.0
   */
  rejectHandlerType?: RejectHandlerType
  /**
   * 退回审批模式。
   *
   * @since 1.0.0
   */
  returnApproveMode?: ReturnApproveMode
  /**
   * 任务拒绝后驳回的节点 Id。
   *
   * @since 1.0.0
   */
  returnNodeId?: string
  /**
   * 超时处理器启用。
   *
   * @since 1.0.0
   */
  timeoutHandlerEnable?: boolean
  /**
   * 超时处理器类型。
   *
   * @since 1.0.0
   */
  timeoutHandlerType?: number
  /**
   * 超时后跳转的节点编号。
   *
   * @since 1.0.0
   */
  timeoutJumpNodeId?: string
  /**
   * 候选人为空处理器类型。
   *
   * @since 1.0.0
   */
  assignEmptyHandlerType?: AssignEmptyHandlerType
  /**
   * 候选人为空处理器用户编号集合。
   *
   * @since 1.0.0
   */
  assignEmptyHandlerUserIds?: EntityId[]
  /**
   * 分配发起人处理器类型。
   *
   * @since 1.0.0
   */
  assignStartUserHandlerType?: AssignStartUserHandlerType
  /**
   * 时间时长。
   *
   * @since 1.0.0
   */
  timeDuration?: number
  /**
   * 允许的最大提醒次数。
   *
   * @since 1.0.0
   */
  maxRemindCount?: number
  /**
   * 节点操作按钮设置。
   *
   * @since 1.0.0
   */
  buttonsSetting: any[]
  /**
   * 任务创建监听器启用。
   *
   * @since 1.0.0
   */
  taskCreateListenerEnable?: boolean
  /**
   * 任务创建监听器路径。
   *
   * @since 1.0.0
   */
  taskCreateListenerPath?: string
  /**
   * 任务创建监听器。
   *
   * @since 1.0.0
   */
  taskCreateListener?: {
    /**
     * 表头内容。
     *
     * @since 1.0.0
     */
    header: HttpRequestParam[]
    /**
     * 响应内容。
     *
     * @since 1.0.0
     */
    body: HttpRequestParam[]
  }
  /**
   * 任务分配监听器启用。
   *
   * @since 1.0.0
   */
  taskAssignListenerEnable?: boolean
  /**
   * 任务分配监听器路径。
   *
   * @since 1.0.0
   */
  taskAssignListenerPath?: string
  /**
   * 任务分配监听器。
   *
   * @since 1.0.0
   */
  taskAssignListener?: {
    /**
     * 表头内容。
     *
     * @since 1.0.0
     */
    header: HttpRequestParam[]
    /**
     * 响应内容。
     *
     * @since 1.0.0
     */
    body: HttpRequestParam[]
  }
  /**
   * 任务完成监听器启用。
   *
   * @since 1.0.0
   */
  taskCompleteListenerEnable?: boolean
  /**
   * 任务完成监听器路径。
   *
   * @since 1.0.0
   */
  taskCompleteListenerPath?: string
  /**
   * 任务完成监听器。
   *
   * @since 1.0.0
   */
  taskCompleteListener?: {
    /**
     * 表头内容。
     *
     * @since 1.0.0
     */
    header: HttpRequestParam[]
    /**
     * 响应内容。
     *
     * @since 1.0.0
     */
    body: HttpRequestParam[]
  }
  /**
   * 是否需要签名。
   *
   * @since 1.0.0
   */
  signEnable: boolean
  /**
   * 是否填写审批意见。
   *
   * @since 1.0.0
   */
  reasonRequire: boolean
  /**
   * 跳过当前节点的条件表达式。
   *
   * @since 1.0.0
   */
  skipExpression?: string
}

/**
 * 抄送任务表单类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type CopyTaskFormType = {
  /**
   * 任务候选人计算策略。
   *
   * @since 1.0.0
   */
  candidateStrategy: CandidateStrategy
  /**
   * 角色。
   *
   * @since 1.0.0
   */
  roleIds?: EntityId[]
  /**
   * 部门。
   *
   * @since 1.0.0
   */
  deptIds?: EntityId[]
  /**
   * 部门层级。
   *
   * @since 1.0.0
   */
  deptLevel?: number
  /**
   * 用户。
   *
   * @since 1.0.0
   */
  userIds?: EntityId[]
  /**
   * 用户组。
   *
   * @since 1.0.0
   */
  userGroups?: EntityId[]
  /**
   * 岗位。
   *
   * @since 1.0.0
   */
  postIds?: EntityId[]
  /**
   * 表单内用户字段。
   *
   * @since 1.0.0
   */
  formUser?: string
  /**
   * 表单内部门字段。
   *
   * @since 1.0.0
   */
  formDept?: string
  /**
   * 流程表达式。
   *
   * @since 1.0.0
   */
  expression?: string
}

/**
 * 提供节点表单。
 *
 * @param nodeType - 流程节点类型
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useNodeForm(nodeType: NodeType) {
  const roleOptions = inject<Ref<RoleApi.RoleVO[]>>('roleList', ref([])) // 角色列表
  const postOptions = inject<Ref<PostApi.PostVO[]>>('postList', ref([])) // 岗位列表
  const userOptions = inject<Ref<UserApi.UserVO[]>>('userList', ref([])) // 用户列表
  const deptOptions = inject<Ref<DeptApi.DeptVO[]>>('deptList', ref([])) // 部门列表
  const userGroupOptions = inject<Ref<UserGroupApi.UserGroupVO[]>>('userGroupList', ref([])) // 用户组列表
  const deptTreeOptions = inject('deptTree', ref()) // 部门树
  const formFields = inject<Ref<string[]>>('formFields', ref([])) // 流程表单字段
  const configForm = ref<UserTaskFormType | CopyTaskFormType>()
  if (nodeType === NodeType.USER_TASK_NODE || nodeType === NodeType.TRANSACTOR_NODE) {
    configForm.value = {
      candidateStrategy: CandidateStrategy.USER,
      approveMethod: ApproveMethodType.SEQUENTIAL_APPROVE,
      approveRatio: 100,
      rejectHandlerType: RejectHandlerType.FINISH_PROCESS,
      returnApproveMode: ReturnApproveMode.RESTART,
      assignStartUserHandlerType: AssignStartUserHandlerType.START_USER_AUDIT,
      returnNodeId: '',
      timeoutHandlerEnable: false,
      timeoutHandlerType: 1,
      timeDuration: 6, // 默认 6小时
      maxRemindCount: 1, // 默认 提醒 1次
      buttonsSetting: []
    }
  } else {
    configForm.value = {
      candidateStrategy: CandidateStrategy.USER
    }
  }

  const getShowText = (): string => {
    let showText = ''
    // 指定成员
    if (configForm.value?.candidateStrategy === CandidateStrategy.USER) {
      if (configForm.value?.userIds!.length > 0) {
        const candidateNames: string[] = []
        userOptions?.value.forEach((item) => {
          if (configForm.value?.userIds!.includes(item.id)) {
            candidateNames.push(item.nickname)
          }
        })
        showText = `指定成员：${candidateNames.join(',')}`
      }
    }
    // 指定角色
    if (configForm.value?.candidateStrategy === CandidateStrategy.ROLE) {
      if (configForm.value.roleIds!.length > 0) {
        const candidateNames: string[] = []
        roleOptions?.value.forEach((item) => {
          if (configForm.value?.roleIds!.includes(item.id)) {
            candidateNames.push(item.name)
          }
        })
        showText = `指定角色：${candidateNames.join(',')}`
      }
    }
    // 指定部门
    if (
      configForm.value?.candidateStrategy === CandidateStrategy.DEPT_MEMBER ||
      configForm.value?.candidateStrategy === CandidateStrategy.DEPT_LEADER ||
      configForm.value?.candidateStrategy === CandidateStrategy.MULTI_LEVEL_DEPT_LEADER
    ) {
      if (configForm.value?.deptIds!.length > 0) {
        const candidateNames: string[] = []
        deptOptions?.value.forEach((item) => {
          if (configForm.value?.deptIds!.includes(item.id!)) {
            candidateNames.push(item.name)
          }
        })
        if (configForm.value.candidateStrategy === CandidateStrategy.DEPT_MEMBER) {
          showText = `部门成员：${candidateNames.join(',')}`
        } else if (configForm.value.candidateStrategy === CandidateStrategy.DEPT_LEADER) {
          showText = `部门的负责人：${candidateNames.join(',')}`
        } else {
          showText = `多级部门的负责人：${candidateNames.join(',')}`
        }
      }
    }

    // 指定岗位
    if (configForm.value?.candidateStrategy === CandidateStrategy.POST) {
      if (configForm.value.postIds!.length > 0) {
        const candidateNames: string[] = []
        postOptions?.value.forEach((item) => {
          if (configForm.value?.postIds!.includes(item.id!)) {
            candidateNames.push(item.name)
          }
        })
        showText = `指定岗位: ${candidateNames.join(',')}`
      }
    }
    // 指定用户组
    if (configForm.value?.candidateStrategy === CandidateStrategy.USER_GROUP) {
      if (configForm.value?.userGroups!.length > 0) {
        const candidateNames: string[] = []
        userGroupOptions?.value.forEach((item) => {
          if (configForm.value?.userGroups!.includes(item.id)) {
            candidateNames.push(item.name)
          }
        })
        showText = `指定用户组: ${candidateNames.join(',')}`
      }
    }

    // 表单内用户字段
    if (configForm.value?.candidateStrategy === CandidateStrategy.FORM_USER) {
      const formFieldOptions = parseFormCreateFields(unref(formFields))
      const item = formFieldOptions.find((item) => item.field === configForm.value?.formUser)
      showText = `表单用户：${item?.title}`
    }

    // 表单内部门负责人
    if (configForm.value?.candidateStrategy === CandidateStrategy.FORM_DEPT_LEADER) {
      showText = `表单内部门负责人`
    }

    // 审批人自选
    if (configForm.value?.candidateStrategy === CandidateStrategy.APPROVE_USER_SELECT) {
      showText = `审批人自选`
    }

    // 发起人自选
    if (configForm.value?.candidateStrategy === CandidateStrategy.START_USER_SELECT) {
      showText = `发起人自选`
    }
    // 发起人自己
    if (configForm.value?.candidateStrategy === CandidateStrategy.START_USER) {
      showText = `发起人自己`
    }
    // 发起人的部门负责人
    if (configForm.value?.candidateStrategy === CandidateStrategy.START_USER_DEPT_LEADER) {
      showText = `发起人的部门负责人`
    }
    // 发起人的部门负责人
    if (
      configForm.value?.candidateStrategy === CandidateStrategy.START_USER_MULTI_LEVEL_DEPT_LEADER
    ) {
      showText = `发起人连续部门负责人`
    }
    // 流程表达式
    if (configForm.value?.candidateStrategy === CandidateStrategy.EXPRESSION) {
      showText = `流程表达式：${configForm.value.expression}`
    }
    return showText
  }

  /**
   *  处理候选人参数的赋值
   */
  const handleCandidateParam = () => {
    let candidateParam: undefined | string = undefined
    if (!configForm.value) {
      return candidateParam
    }
    switch (configForm.value.candidateStrategy) {
      case CandidateStrategy.USER:
        candidateParam = configForm.value.userIds!.join(',')
        break
      case CandidateStrategy.ROLE:
        candidateParam = configForm.value.roleIds!.join(',')
        break
      case CandidateStrategy.POST:
        candidateParam = configForm.value.postIds!.join(',')
        break
      case CandidateStrategy.USER_GROUP:
        candidateParam = configForm.value.userGroups!.join(',')
        break
      case CandidateStrategy.FORM_USER:
        candidateParam = configForm.value.formUser!
        break
      case CandidateStrategy.EXPRESSION:
        candidateParam = configForm.value.expression!
        break
      case CandidateStrategy.DEPT_MEMBER:
      case CandidateStrategy.DEPT_LEADER:
        candidateParam = configForm.value.deptIds!.join(',')
        break
      // 发起人部门负责人
      case CandidateStrategy.START_USER_DEPT_LEADER:
      case CandidateStrategy.START_USER_MULTI_LEVEL_DEPT_LEADER:
        candidateParam = configForm.value.deptLevel + ''
        break
      // 指定连续多级部门的负责人
      case CandidateStrategy.MULTI_LEVEL_DEPT_LEADER: {
        // 候选人参数格式: | 分隔 。左边为部门（多个部门用 , 分隔）。 右边为部门层级
        const deptIds = configForm.value.deptIds!.join(',')
        candidateParam = deptIds.concat('|' + configForm.value.deptLevel + '')
        break
      }
      // 表单内部门的负责人
      case CandidateStrategy.FORM_DEPT_LEADER: {
        // 候选人参数格式: | 分隔 。左边为表单内部门字段。 右边为部门层级
        const deptFieldOnForm = configForm.value.formDept!
        candidateParam = deptFieldOnForm.concat('|' + configForm.value.deptLevel + '')
        break
      }
      default:
        break
    }
    return candidateParam
  }
  /**
   *  解析候选人参数
   */
  const parseCandidateParam = (
    candidateStrategy: CandidateStrategy,
    candidateParam: string | undefined
  ) => {
    if (!configForm.value || !candidateParam) {
      return
    }
    switch (candidateStrategy) {
      case CandidateStrategy.USER: {
        configForm.value.userIds = candidateParam.split(',').map((item) => +item)
        break
      }
      case CandidateStrategy.ROLE:
        configForm.value.roleIds = candidateParam.split(',').map((item) => +item)
        break
      case CandidateStrategy.POST:
        configForm.value.postIds = candidateParam.split(',').map((item) => +item)
        break
      case CandidateStrategy.USER_GROUP:
        configForm.value.userGroups = candidateParam.split(',').map((item) => +item)
        break
      case CandidateStrategy.FORM_USER:
        configForm.value.formUser = candidateParam
        break
      case CandidateStrategy.EXPRESSION:
        configForm.value.expression = candidateParam
        break
      case CandidateStrategy.DEPT_MEMBER:
      case CandidateStrategy.DEPT_LEADER:
        configForm.value.deptIds = candidateParam.split(',').map((item) => +item)
        break
      // 发起人部门负责人
      case CandidateStrategy.START_USER_DEPT_LEADER:
      case CandidateStrategy.START_USER_MULTI_LEVEL_DEPT_LEADER:
        configForm.value.deptLevel = +candidateParam
        break
      // 指定连续多级部门的负责人
      case CandidateStrategy.MULTI_LEVEL_DEPT_LEADER: {
        // 候选人参数格式: | 分隔 。左边为部门（多个部门用 , 分隔）。 右边为部门层级
        const paramArray = candidateParam.split('|')
        configForm.value.deptIds = paramArray[0].split(',').map((item) => +item)
        configForm.value.deptLevel = +paramArray[1]
        break
      }
      // 表单内的部门负责人
      case CandidateStrategy.FORM_DEPT_LEADER: {
        // 候选人参数格式: | 分隔 。左边为表单内的部门字段。 右边为部门层级
        const paramArray = candidateParam.split('|')
        configForm.value.formDept = paramArray[0]
        configForm.value.deptLevel = +paramArray[1]
        break
      }
      default:
        break
    }
  }
  return {
    configForm,
    roleOptions,
    postOptions,
    userOptions,
    userGroupOptions,
    deptTreeOptions,
    handleCandidateParam,
    parseCandidateParam,
    getShowText
  }
}

/**
 * 提供 Drawer 的状态与操作。
 *
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useDrawer() {
  // 抽屉配置是否可见
  const settingVisible = ref(false)
  // 关闭配置抽屉
  const closeDrawer = () => {
    settingVisible.value = false
  }
  // 打开配置抽屉
  const openDrawer = () => {
    settingVisible.value = true
  }
  return {
    settingVisible,
    closeDrawer,
    openDrawer
  }
}

/**
 * 提供节点名称。
 *
 * @param nodeType - 流程节点类型
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useNodeName(nodeType: NodeType) {
  // 节点名称
  const nodeName = ref<string>()
  // 节点名称输入框
  const showInput = ref(false)
  // 点击节点名称编辑图标
  const clickIcon = () => {
    showInput.value = true
  }
  // 节点名称输入框失去焦点
  const blurEvent = () => {
    showInput.value = false
    nodeName.value = nodeName.value || (NODE_DEFAULT_NAME.get(nodeType) as string)
  }
  return {
    nodeName,
    showInput,
    clickIcon,
    blurEvent
  }
}

/**
 * 提供节点名称2。
 *
 * @param node - 当前节点
 * @param nodeType - 流程节点类型
 * @returns 供组件使用的状态和操作方法
 * @since 1.0.0
 */
export function useNodeName2(node: Ref<SimpleFlowNode>, nodeType: NodeType) {
  // 显示节点名称输入框
  const showInput = ref(false)
  // 节点名称输入框失去焦点
  const blurEvent = () => {
    showInput.value = false
    node.value.name = node.value.name || (NODE_DEFAULT_NAME.get(nodeType) as string)
  }
  // 点击节点标题进行输入
  const clickTitle = () => {
    showInput.value = true
  }
  return {
    showInput,
    clickTitle,
    blurEvent
  }
}

/**
 * 提供任务状态类。
 *
 * @param taskStatus - 任务状态
 * @returns 处理后的文本
 * @since 1.0.0
 */
export function useTaskStatusClass(taskStatus: TaskStatusEnum | undefined): string {
  if (!taskStatus) {
    return ''
  }
  if (taskStatus === TaskStatusEnum.APPROVE) {
    return 'status-pass'
  }
  if (taskStatus === TaskStatusEnum.RUNNING) {
    return 'status-running'
  }
  if (taskStatus === TaskStatusEnum.REJECT) {
    return 'status-reject'
  }
  if (taskStatus === TaskStatusEnum.CANCEL) {
    return 'status-cancel'
  }
  return ''
}

/**
 * 条件组件文字展示。
 *
 * @param conditionType - 条件类型
 * @param conditionExpression - 条件表达式
 * @param conditionGroups - 条件组
 * @param fieldOptions - 字段选项
 * @returns 条件组件文字展示
 * @since 1.0.0
 */
export function getConditionShowText(
  conditionType: ConditionType | undefined,
  conditionExpression: string | undefined,
  conditionGroups: ConditionGroup | undefined,
  fieldOptions: Array<Record<string, any>>
) {
  let showText = ''
  if (conditionType === ConditionType.EXPRESSION) {
    if (conditionExpression) {
      showText = `表达式：${conditionExpression}`
    }
  }
  if (conditionType === ConditionType.RULE) {
    // 条件组是否为与关系
    const groupAnd = conditionGroups?.and
    let warningMessage: undefined | string = undefined
    const conditionGroup = conditionGroups?.conditions.map((item) => {
      return (
        '(' +
        item.rules
          .map((rule) => {
            if (rule.leftSide && rule.rightSide) {
              return (
                getFormFieldTitle(fieldOptions, rule.leftSide) +
                ' ' +
                getOpName(rule.opCode) +
                ' ' +
                rule.rightSide
              )
            } else {
              // 有一条规则不完善。提示错误
              warningMessage = '请完善条件规则'
              return ''
            }
          })
          .join(item.and ? ' 且 ' : ' 或 ') +
        ' ) '
      )
    })
    if (warningMessage) {
      showText = ''
    } else {
      showText = conditionGroup!.join(groupAnd ? ' 且 ' : ' 或 ')
    }
  }
  return showText
}

/**
 * 获取表单字段名称。找不到时（例如业务表单手工输入的字段），直接返回字段标识。
 *
 * @param fieldOptions - 字段选项
 * @param field - 绑定的数据字段
 * @returns 表单字段名称。找不到时（例如业务表单手工输入的字段），直接返回字段标识
 * @since 1.0.0
 */
const getFormFieldTitle = (fieldOptions: Array<Record<string, any>>, field: string) => {
  const item = fieldOptions.find((item) => item.field === field)
  return item?.title ?? field
}

/**
 * 获取操作符名称。
 *
 * @param opCode - 操作类型标识
 * @returns 处理后的文本
 * @since 1.0.0
 */
const getOpName = (opCode: string): string => {
  const opName = COMPARISON_OPERATORS.find((item: any) => item.value === opCode)
  return opName?.label
}
