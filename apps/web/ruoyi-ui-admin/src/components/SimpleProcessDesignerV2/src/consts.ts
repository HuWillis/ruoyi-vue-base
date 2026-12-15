// @ts-ignore
import { DictDataVO } from '@/api/system/dict/types'
import { TaskStatusEnum } from '@/api/bpm/task'
/**
 * 节点类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum NodeType {
  /**
   * 结束节点。
   *
   * @since 1.0.0
   */
  END_EVENT_NODE = 1,
  /**
   * 发起人节点。
   *
   * @since 1.0.0
   */
  START_USER_NODE = 10,
  /**
   * 审批人节点。
   *
   * @since 1.0.0
   */
  USER_TASK_NODE = 11,

  /**
   * 抄送人节点。
   *
   * @since 1.0.0
   */
  COPY_TASK_NODE = 12,

  /**
   * 办理人节点。
   *
   * @since 1.0.0
   */
  TRANSACTOR_NODE = 13,

  /**
   * 延迟器节点。
   *
   * @since 1.0.0
   */
  DELAY_TIMER_NODE = 14,

  /**
   * 触发器节点。
   *
   * @since 1.0.0
   */
  TRIGGER_NODE = 15,

  /**
   * 子流程节点。
   *
   * @since 1.0.0
   */
  CHILD_PROCESS_NODE = 20,

  /**
   * 条件节点。
   *
   * @since 1.0.0
   */
  CONDITION_NODE = 50,
  /**
   * 条件分支节点 (对应排他网关)
   *
   * @since 1.0.0
   */
  CONDITION_BRANCH_NODE = 51,
  /**
   * 并行分支节点 (对应并行网关)
   *
   * @since 1.0.0
   */
  PARALLEL_BRANCH_NODE = 52,

  /**
   * 包容分支节点 (对应包容网关)
   *
   * @since 1.0.0
   */
  INCLUSIVE_BRANCH_NODE = 53,
  /**
   * 路由分支节点。
   *
   * @since 1.0.0
   */
  ROUTER_BRANCH_NODE = 54
}

/**
 * 节点编号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum NodeId {
  /**
   * 发起人节点 Id。
   *
   * @since 1.0.0
   */
  START_USER_NODE_ID = 'StartUserNode',

  /**
   * 发起人节点 Id。
   *
   * @since 1.0.0
   */
  END_EVENT_NODE_ID = 'EndEvent'
}

/**
 * 节点结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface SimpleFlowNode {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: NodeType
  /**
   * 名称。
   *
   * @since 1.0.0
   */
  name: string
  /**
   * 是否显示提示文字。
   *
   * @since 1.0.0
   */
  showText?: string
  /**
   * 孩子节点。
   *
   * @since 1.0.0
   */
  childNode?: SimpleFlowNode
  /**
   * 条件节点。
   *
   * @since 1.0.0
   */
  conditionNodes?: SimpleFlowNode[]
  /**
   * 审批类型。
   *
   * @since 1.0.0
   */
  approveType?: ApproveType
  /**
   * 候选人策略。
   *
   * @since 1.0.0
   */
  candidateStrategy?: number
  /**
   * 候选人参数。
   *
   * @since 1.0.0
   */
  candidateParam?: string
  /**
   * 多人审批方式。
   *
   * @since 1.0.0
   */
  approveMethod?: ApproveMethodType
  /**
   * 通过比例。
   *
   * @since 1.0.0
   */
  approveRatio?: number
  /**
   * 审批按钮设置。
   *
   * @since 1.0.0
   */
  buttonsSetting?: any[]
  /**
   * 表单权限。
   *
   * @since 1.0.0
   */
  fieldsPermission?: Array<Record<string, any>>
  /**
   * 审批任务超时处理。
   *
   * @since 1.0.0
   */
  timeoutHandler?: TimeoutHandler
  /**
   * 审批任务拒绝处理。
   *
   * @since 1.0.0
   */
  rejectHandler?: RejectHandler
  /**
   * 退回后的审批方式。
   *
   * @since 1.0.0
   */
  returnApproveMode?: ReturnApproveMode
  /**
   * 审批人为空的处理。
   *
   * @since 1.0.0
   */
  assignEmptyHandler?: AssignEmptyHandler
  /**
   * 审批节点的审批人与发起人相同时，对应的处理类型。
   *
   * @since 1.0.0
   */
  assignStartUserHandlerType?: number
  /**
   * 创建任务监听器。
   *
   * @since 1.0.0
   */
  taskCreateListener?: ListenerHandler
  /**
   * 创建任务监听器。
   *
   * @since 1.0.0
   */
  taskAssignListener?: ListenerHandler
  /**
   * 创建任务监听器。
   *
   * @since 1.0.0
   */
  taskCompleteListener?: ListenerHandler
  /**
   * 条件设置。
   *
   * @since 1.0.0
   */
  conditionSetting?: ConditionSetting
  /**
   * 活动的状态，用于前端节点状态展示。
   *
   * @since 1.0.0
   */
  activityStatus?: TaskStatusEnum
  /**
   * 延迟设置。
   *
   * @since 1.0.0
   */
  delaySetting?: DelaySetting
  /**
   * 路由分支。
   *
   * @since 1.0.0
   */
  routerGroups?: RouterSetting[]
  /**
   * 默认连线编号。
   *
   * @since 1.0.0
   */
  defaultFlowId?: string
  /**
   * 签名。
   *
   * @since 1.0.0
   */
  signEnable?: boolean
  /**
   * 审批意见。
   *
   * @since 1.0.0
   */
  reasonRequire?: boolean
  /**
   * 跳过表达式。
   *
   * @since 1.0.0
   */
  skipExpression?: string
  /**
   * 触发器设置。
   *
   * @since 1.0.0
   */
  triggerSetting?: TriggerSetting
  /**
   * 子流程。
   *
   * @since 1.0.0
   */
  childProcessSetting?: ChildProcessSetting
}
/**
 * 候选人策略枚举 （ 用于审批节点。抄送节点 )
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum CandidateStrategy {
  /**
   * 指定角色。
   *
   * @since 1.0.0
   */
  ROLE = 10,
  /**
   * 部门成员。
   *
   * @since 1.0.0
   */
  DEPT_MEMBER = 20,
  /**
   * 部门的负责人。
   *
   * @since 1.0.0
   */
  DEPT_LEADER = 21,
  /**
   * 连续多级部门的负责人。
   *
   * @since 1.0.0
   */
  MULTI_LEVEL_DEPT_LEADER = 23,
  /**
   * 指定岗位。
   *
   * @since 1.0.0
   */
  POST = 22,
  /**
   * 指定用户。
   *
   * @since 1.0.0
   */
  USER = 30,
  /**
   * 审批人自选。
   *
   * @since 1.0.0
   */
  APPROVE_USER_SELECT = 34,
  /**
   * 发起人自选。
   *
   * @since 1.0.0
   */
  START_USER_SELECT = 35,
  /**
   * 发起人自己。
   *
   * @since 1.0.0
   */
  START_USER = 36,
  /**
   * 发起人部门负责人。
   *
   * @since 1.0.0
   */
  START_USER_DEPT_LEADER = 37,
  /**
   * 发起人连续多级部门的负责人。
   *
   * @since 1.0.0
   */
  START_USER_MULTI_LEVEL_DEPT_LEADER = 38,
  /**
   * 指定用户组。
   *
   * @since 1.0.0
   */
  USER_GROUP = 40,
  /**
   * 表单内用户字段。
   *
   * @since 1.0.0
   */
  FORM_USER = 50,
  /**
   * 表单内部门负责人。
   *
   * @since 1.0.0
   */
  FORM_DEPT_LEADER = 51,
  /**
   * 流程表达式。
   *
   * @since 1.0.0
   */
  EXPRESSION = 60
}

/**
 * 多人审批方式类型枚举 （ 用于审批节点 ）
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ApproveMethodType {
  /**
   * 随机挑选一人审批。
   *
   * @since 1.0.0
   */
  RANDOM_SELECT_ONE_APPROVE = 1,

  /**
   * 多人会签(按通过比例)
   *
   * @since 1.0.0
   */
  APPROVE_BY_RATIO = 2,

  /**
   * 多人或签(通过只需一人，拒绝只需一人)
   *
   * @since 1.0.0
   */
  ANY_APPROVE = 3,
  /**
   * 多人依次审批。
   *
   * @since 1.0.0
   */
  SEQUENTIAL_APPROVE = 4
}

/**
 * 审批拒绝结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type RejectHandler = {
  /**
   * 审批拒绝类型。
   *
   * @since 1.0.0
   */
  type: RejectHandlerType
  /**
   * 退回节点 Id。
   *
   * @since 1.0.0
   */
  returnNodeId?: string
}

/**
 * 审批超时结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TimeoutHandler = {
  /**
   * 是否开启超时处理。
   *
   * @since 1.0.0
   */
  enable: boolean
  /**
   * 超时执行的动作。
   *
   * @since 1.0.0
   */
  type?: number
  /**
   * 超时时间设置。
   *
   * @since 1.0.0
   */
  timeDuration?: string
  /**
   * 执行动作是自动提醒, 最大提醒次数。
   *
   * @since 1.0.0
   */
  maxRemindCount?: number
  /**
   * 执行动作是自动跳转, 跳转的目标节点 Id。
   *
   * @since 1.0.0
   */
  jumpNodeId?: string
}

/**
 * 审批人为空的结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type AssignEmptyHandler = {
  /**
   * 审批人为空的处理类型。
   *
   * @since 1.0.0
   */
  type: AssignEmptyHandlerType
  /**
   * 指定用户的编号数组。
   *
   * @since 1.0.0
   */
  userIds?: EntityId[]
}

/**
 * 监听器的结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ListenerHandler = {
  /**
   * 是否启用。
   *
   * @since 1.0.0
   */
  enable: boolean
  /**
   * 访问路径。
   *
   * @since 1.0.0
   */
  path?: string
  /**
   * 表头内容。
   *
   * @since 1.0.0
   */
  header?: HttpRequestParam[]
  /**
   * 响应内容。
   *
   * @since 1.0.0
   */
  body?: HttpRequestParam[]
}
/**
 * HTTP 请求参数设置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type HttpRequestParam = {
  /**
   * 唯一键。
   *
   * @since 1.0.0
   */
  key: string
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: number
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string
}
/**
 * 流程HTTP请求参数类型Enum。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum BpmHttpRequestParamTypeEnum {
  /**
   * 固定值。
   *
   * @since 1.0.0
   */
  FIXED_VALUE = 1,
  /**
   * 表单。
   *
   * @since 1.0.0
   */
  FROM_FORM = 2
}
export const BPM_HTTP_REQUEST_PARAM_TYPES = [
  {
    value: 1,
    label: '固定值'
  },
  {
    value: 2,
    label: '表单'
  }
]

/**
 * 审批拒绝类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum RejectHandlerType {
  /**
   * 结束流程。
   *
   * @since 1.0.0
   */
  FINISH_PROCESS = 1,
  /**
   * 驳回到指定节点。
   *
   * @since 1.0.0
   */
  RETURN_USER_TASK = 2
}
/**
 * 退回后的审批方式。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ReturnApproveMode {
  /**
   * 重新依次审批：从退回的目标节点开始，重新依次审批（默认，与旧流程一致）
   *
   * @since 1.0.0
   */
  RESTART = 1,
  /**
   * 从当前节点审批：退回的目标节点审批人修改表单并重新提交后，回到当前节点审批。
   * 仅当前节点只有一位审批人时生效，否则仍重新依次审批
   *
   * @since 1.0.0
   */
  RESUME_SOURCE = 2
}
/**
 * 用户任务超时处理类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum TimeoutHandlerType {
  /**
   * 自动提醒。
   *
   * @since 1.0.0
   */
  REMINDER = 1,
  /**
   * 自动同意。
   *
   * @since 1.0.0
   */
  APPROVE = 2,
  /**
   * 自动拒绝。
   *
   * @since 1.0.0
   */
  REJECT = 3,
  /**
   * 自动跳转：跳转到指定的审批节点，仅仿钉钉设计器支持。
   *
   * @since 1.0.0
   */
  AUTO_JUMP = 4
}
/**
 * 用户任务的审批人为空时，处理类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum AssignEmptyHandlerType {
  /**
   * 自动通过。
   *
   * @since 1.0.0
   */
  APPROVE = 1,
  /**
   * 自动拒绝。
   *
   * @since 1.0.0
   */
  REJECT = 2,
  /**
   * 指定人员审批。
   *
   * @since 1.0.0
   */
  ASSIGN_USER,
  /**
   * 转交给流程管理员。
   *
   * @since 1.0.0
   */
  ASSIGN_ADMIN = 4
}
/**
 * 用户任务的审批人与发起人相同时，处理类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum AssignStartUserHandlerType {
  /**
   * 由发起人对自己审批。
   *
   * @since 1.0.0
   */
  START_USER_AUDIT = 1,
  /**
   * 自动跳过【参考飞书】：1）如果当前节点还有其他审批人，则交由其他审批人进行审批；2）如果当前节点没有其他审批人，则该节点自动通过。
   *
   * @since 1.0.0
   */
  SKIP = 2,
  /**
   * 转交给部门负责人审批。
   *
   * @since 1.0.0
   */
  ASSIGN_DEPT_LEADER = 3
}

/**
 * 用户任务的审批类型。 【参考飞书】。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ApproveType {
  /**
   * 人工审批。
   *
   * @since 1.0.0
   */
  USER = 1,
  /**
   * 自动通过。
   *
   * @since 1.0.0
   */
  AUTO_APPROVE = 2,
  /**
   * 自动拒绝。
   *
   * @since 1.0.0
   */
  AUTO_REJECT = 3
}

/**
 * 时间单位枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum TimeUnitType {
  /**
   * 分钟。
   *
   * @since 1.0.0
   */
  MINUTE = 1,
  /**
   * 小时。
   *
   * @since 1.0.0
   */
  HOUR = 2,
  /**
   * 天。
   *
   * @since 1.0.0
   */
  DAY = 3
}

/**
 * 条件节点设置结构定义，用于条件节点。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ConditionSetting = {
  /**
   * 条件类型。
   *
   * @since 1.0.0
   */
  conditionType?: ConditionType
  /**
   * 条件表达式。
   *
   * @since 1.0.0
   */
  conditionExpression?: string
  /**
   * 条件组。
   *
   * @since 1.0.0
   */
  conditionGroups?: ConditionGroup
  /**
   * 是否默认的条件。
   *
   * @since 1.0.0
   */
  defaultFlow?: boolean
}

/**
 * 条件配置类型 （ 用于条件节点配置 ）
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ConditionType {
  /**
   * 条件表达式。
   *
   * @since 1.0.0
   */
  EXPRESSION = 1,

  /**
   * 条件规则。
   *
   * @since 1.0.0
   */
  RULE = 2
}
/**
 * 表单权限的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum FieldPermissionType {
  /**
   * 只读。
   *
   * @since 1.0.0
   */
  READ = '1',
  /**
   * 编辑。
   *
   * @since 1.0.0
   */
  WRITE = '2',
  /**
   * 隐藏。
   *
   * @since 1.0.0
   */
  NONE = '3'
}
/**
 * 操作按钮权限结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ButtonSetting = {
  /**
   * 记录编号。
   *
   * @since 1.0.0
   */
  id: OperationButtonType
  /**
   * 显示名称。
   *
   * @since 1.0.0
   */
  displayName: string
  /**
   * 是否启用。
   *
   * @since 1.0.0
   */
  enable: boolean
}

/**
 * 操作按钮类型枚举 (用于审批节点)
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum OperationButtonType {
  /**
   * 通过。
   *
   * @since 1.0.0
   */
  APPROVE = 1,
  /**
   * 拒绝。
   *
   * @since 1.0.0
   */
  REJECT = 2,
  /**
   * 转办。
   *
   * @since 1.0.0
   */
  TRANSFER = 3,
  /**
   * 委派。
   *
   * @since 1.0.0
   */
  DELEGATE = 4,
  /**
   * 加签。
   *
   * @since 1.0.0
   */
  ADD_SIGN = 5,
  /**
   * 退回。
   *
   * @since 1.0.0
   */
  RETURN = 6,
  /**
   * 抄送。
   *
   * @since 1.0.0
   */
  COPY = 7
}

/**
 * 条件规则结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ConditionRule = {
  /**
   * 操作类型标识。
   *
   * @since 1.0.0
   */
  opCode: string
  /**
   * 左侧区域。
   *
   * @since 1.0.0
   */
  leftSide: string
  /**
   * 右侧区域的展示内容。
   *
   * @since 1.0.0
   */
  rightSide: string
}

/**
 * 条件组结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ConditionGroup = {
  /**
   * 条件组的逻辑关系是否为且。
   *
   * @since 1.0.0
   */
  and: boolean
  /**
   * 条件数组。
   *
   * @since 1.0.0
   */
  conditions: Condition[]
}
/**
 * 条件组默认值
 */
export const DEFAULT_CONDITION_GROUP_VALUE = {
  and: true,
  conditions: [
    {
      and: true,
      rules: [
        {
          opCode: '==',
          leftSide: '',
          rightSide: ''
        }
      ]
    }
  ]
}

/**
 * 条件结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type Condition = {
  /**
   * 条件规则的逻辑关系是否为且。
   *
   * @since 1.0.0
   */
  and: boolean
  /**
   * 校验规则。
   *
   * @since 1.0.0
   */
  rules: ConditionRule[]
}

export const NODE_DEFAULT_TEXT = new Map<number, string>()
NODE_DEFAULT_TEXT.set(NodeType.USER_TASK_NODE, '请配置审批人')
NODE_DEFAULT_TEXT.set(NodeType.COPY_TASK_NODE, '请配置抄送人')
NODE_DEFAULT_TEXT.set(NodeType.CONDITION_NODE, '请设置条件')
NODE_DEFAULT_TEXT.set(NodeType.START_USER_NODE, '请设置发起人')
NODE_DEFAULT_TEXT.set(NodeType.DELAY_TIMER_NODE, '请设置延迟器')
NODE_DEFAULT_TEXT.set(NodeType.ROUTER_BRANCH_NODE, '请设置路由节点')
NODE_DEFAULT_TEXT.set(NodeType.TRIGGER_NODE, '请设置触发器')
NODE_DEFAULT_TEXT.set(NodeType.TRANSACTOR_NODE, '请设置办理人')
NODE_DEFAULT_TEXT.set(NodeType.CHILD_PROCESS_NODE, '请设置子流程')

export const NODE_DEFAULT_NAME = new Map<number, string>()
NODE_DEFAULT_NAME.set(NodeType.USER_TASK_NODE, '审批人')
NODE_DEFAULT_NAME.set(NodeType.COPY_TASK_NODE, '抄送人')
NODE_DEFAULT_NAME.set(NodeType.CONDITION_NODE, '条件')
NODE_DEFAULT_NAME.set(NodeType.START_USER_NODE, '发起人')
NODE_DEFAULT_NAME.set(NodeType.DELAY_TIMER_NODE, '延迟器')
NODE_DEFAULT_NAME.set(NodeType.ROUTER_BRANCH_NODE, '路由分支')
NODE_DEFAULT_NAME.set(NodeType.TRIGGER_NODE, '触发器')
NODE_DEFAULT_NAME.set(NodeType.TRANSACTOR_NODE, '办理人')
NODE_DEFAULT_NAME.set(NodeType.CHILD_PROCESS_NODE, '子流程')

// 候选人策略。暂时不从字典中取。 后续可能调整。控制显示顺序
export const CANDIDATE_STRATEGY: DictDataVO[] = [
  { label: '指定成员', value: CandidateStrategy.USER },
  { label: '指定角色', value: CandidateStrategy.ROLE },
  { label: '指定岗位', value: CandidateStrategy.POST },
  { label: '部门成员', value: CandidateStrategy.DEPT_MEMBER },
  { label: '部门负责人', value: CandidateStrategy.DEPT_LEADER },
  { label: '连续多级部门负责人', value: CandidateStrategy.MULTI_LEVEL_DEPT_LEADER },
  { label: '发起人自选', value: CandidateStrategy.START_USER_SELECT },
  { label: '审批人自选', value: CandidateStrategy.APPROVE_USER_SELECT },
  { label: '发起人本人', value: CandidateStrategy.START_USER },
  { label: '发起人部门负责人', value: CandidateStrategy.START_USER_DEPT_LEADER },
  { label: '发起人连续部门负责人', value: CandidateStrategy.START_USER_MULTI_LEVEL_DEPT_LEADER },
  { label: '用户组', value: CandidateStrategy.USER_GROUP },
  { label: '表单内用户字段', value: CandidateStrategy.FORM_USER },
  { label: '表单内部门负责人', value: CandidateStrategy.FORM_DEPT_LEADER },
  { label: '流程表达式', value: CandidateStrategy.EXPRESSION }
]
// 审批节点 的审批类型
export const APPROVE_TYPE: DictDataVO[] = [
  { label: '人工审批', value: ApproveType.USER },
  { label: '自动通过', value: ApproveType.AUTO_APPROVE },
  { label: '自动拒绝', value: ApproveType.AUTO_REJECT }
]

export const APPROVE_METHODS: DictDataVO[] = [
  { label: '按顺序依次审批', value: ApproveMethodType.SEQUENTIAL_APPROVE },
  { label: '会签（可同时审批，至少 % 人必须审批通过）', value: ApproveMethodType.APPROVE_BY_RATIO },
  { label: '或签(可同时审批，有一人通过即可)', value: ApproveMethodType.ANY_APPROVE },
  { label: '随机挑选一人审批', value: ApproveMethodType.RANDOM_SELECT_ONE_APPROVE }
]

export const CONDITION_CONFIG_TYPES: DictDataVO[] = [
  { label: '条件规则', value: ConditionType.RULE },
  { label: '条件表达式', value: ConditionType.EXPRESSION }
]

// 时间单位类型
export const TIME_UNIT_TYPES: DictDataVO[] = [
  { label: '分钟', value: TimeUnitType.MINUTE },
  { label: '小时', value: TimeUnitType.HOUR },
  { label: '天', value: TimeUnitType.DAY }
]
// 超时处理执行动作类型
export const TIMEOUT_HANDLER_TYPES: DictDataVO[] = [
  { label: '自动提醒', value: 1 },
  { label: '自动同意', value: 2 },
  { label: '自动拒绝', value: 3 }
]
// 仿钉钉设计器的超时处理执行动作类型，比 BPMN 设计器多了【自动跳转】
export const SIMPLE_TIMEOUT_HANDLER_TYPES: DictDataVO[] = [
  ...TIMEOUT_HANDLER_TYPES,
  { label: '自动跳转', value: TimeoutHandlerType.AUTO_JUMP }
]
export const REJECT_HANDLER_TYPES: DictDataVO[] = [
  { label: '终止流程', value: RejectHandlerType.FINISH_PROCESS },
  { label: '驳回到指定节点', value: RejectHandlerType.RETURN_USER_TASK }
  // { label: '结束任务', value: RejectHandlerType.FINISH_TASK }
]
export const RETURN_APPROVE_MODES: DictDataVO[] = [
  { label: '重新依次审批', value: ReturnApproveMode.RESTART },
  { label: '从当前节点审批', value: ReturnApproveMode.RESUME_SOURCE }
]
export const ASSIGN_EMPTY_HANDLER_TYPES: DictDataVO[] = [
  { label: '自动通过', value: 1 },
  { label: '自动拒绝', value: 2 },
  { label: '指定成员审批', value: 3 },
  { label: '转交给流程管理员', value: 4 }
]
export const ASSIGN_START_USER_HANDLER_TYPES: DictDataVO[] = [
  { label: '由发起人对自己审批', value: 1 },
  { label: '自动跳过', value: 2 },
  { label: '转交给部门负责人审批', value: 3 }
]

// 比较运算符
export const COMPARISON_OPERATORS: DictDataVO = [
  {
    value: '==',
    label: '等于'
  },
  {
    value: '!=',
    label: '不等于'
  },
  {
    value: '>',
    label: '大于'
  },
  {
    value: '>=',
    label: '大于等于'
  },
  {
    value: '<',
    label: '小于'
  },
  {
    value: '<=',
    label: '小于等于'
  },
  {
    value: 'contain',
    label: '包含'
  },
  {
    value: '!contain',
    label: '不包含'
  }
]
// 审批操作按钮名称
export const OPERATION_BUTTON_NAME = new Map<number, string>()
OPERATION_BUTTON_NAME.set(OperationButtonType.APPROVE, '通过')
OPERATION_BUTTON_NAME.set(OperationButtonType.REJECT, '拒绝')
OPERATION_BUTTON_NAME.set(OperationButtonType.TRANSFER, '转办')
OPERATION_BUTTON_NAME.set(OperationButtonType.DELEGATE, '委派')
OPERATION_BUTTON_NAME.set(OperationButtonType.ADD_SIGN, '加签')
OPERATION_BUTTON_NAME.set(OperationButtonType.RETURN, '退回')
OPERATION_BUTTON_NAME.set(OperationButtonType.COPY, '抄送')

// 默认的按钮权限设置
export const DEFAULT_BUTTON_SETTING: ButtonSetting[] = [
  { id: OperationButtonType.APPROVE, displayName: '通过', enable: true },
  { id: OperationButtonType.REJECT, displayName: '拒绝', enable: true },
  { id: OperationButtonType.TRANSFER, displayName: '转办', enable: true },
  { id: OperationButtonType.DELEGATE, displayName: '委派', enable: true },
  { id: OperationButtonType.ADD_SIGN, displayName: '加签', enable: true },
  { id: OperationButtonType.RETURN, displayName: '退回', enable: true }
]

// 办理人默认的按钮权限设置
export const TRANSACTOR_DEFAULT_BUTTON_SETTING: ButtonSetting[] = [
  { id: OperationButtonType.APPROVE, displayName: '办理', enable: true },
  { id: OperationButtonType.REJECT, displayName: '拒绝', enable: false },
  { id: OperationButtonType.TRANSFER, displayName: '转办', enable: false },
  { id: OperationButtonType.DELEGATE, displayName: '委派', enable: false },
  { id: OperationButtonType.ADD_SIGN, displayName: '加签', enable: false },
  { id: OperationButtonType.RETURN, displayName: '退回', enable: false }
]

// 发起人的按钮权限。暂时定死，不可以编辑
export const START_USER_BUTTON_SETTING: ButtonSetting[] = [
  { id: OperationButtonType.APPROVE, displayName: '提交', enable: true },
  { id: OperationButtonType.REJECT, displayName: '拒绝', enable: false },
  { id: OperationButtonType.TRANSFER, displayName: '转办', enable: false },
  { id: OperationButtonType.DELEGATE, displayName: '委派', enable: false },
  { id: OperationButtonType.ADD_SIGN, displayName: '加签', enable: false },
  { id: OperationButtonType.RETURN, displayName: '退回', enable: false }
]

export const MULTI_LEVEL_DEPT: DictDataVO = [
  { label: '第 1 级部门', value: 1 },
  { label: '第 2 级部门', value: 2 },
  { label: '第 3 级部门', value: 3 },
  { label: '第 4 级部门', value: 4 },
  { label: '第 5 级部门', value: 5 },
  { label: '第 6 级部门', value: 6 },
  { label: '第 7 级部门', value: 7 },
  { label: '第 8 级部门', value: 8 },
  { label: '第 9 级部门', value: 9 },
  { label: '第 10 级部门', value: 10 },
  { label: '第 11 级部门', value: 11 },
  { label: '第 12 级部门', value: 12 },
  { label: '第 13 级部门', value: 13 },
  { label: '第 14 级部门', value: 14 },
  { label: '第 15 级部门', value: 15 }
]

/**
 * 流程实例的变量枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ProcessVariableEnum {
  /**
   * 发起用户 ID。
   *
   * @since 1.0.0
   */
  START_USER_ID = 'PROCESS_START_USER_ID',
  /**
   * 发起时间。
   *
   * @since 1.0.0
   */
  START_TIME = 'PROCESS_START_TIME',
  /**
   * 流程定义名称。
   *
   * @since 1.0.0
   */
  PROCESS_DEFINITION_NAME = 'PROCESS_DEFINITION_NAME'
}

/**
 * 延迟设置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type DelaySetting = {
  /**
   * 延迟类型。
   *
   * @since 1.0.0
   */
  delayType: number
  /**
   * 延迟时间表达式。
   *
   * @since 1.0.0
   */
  delayTime: string
}
/**
 * 延迟类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum DelayTypeEnum {
  /**
   * 固定时长。
   *
   * @since 1.0.0
   */
  FIXED_TIME_DURATION = 1,
  /**
   * 固定日期时间。
   *
   * @since 1.0.0
   */
  FIXED_DATE_TIME = 2
}
export const DELAY_TYPE = [
  { label: '固定时长', value: DelayTypeEnum.FIXED_TIME_DURATION },
  { label: '固定日期', value: DelayTypeEnum.FIXED_DATE_TIME }
]

/**
 * 路由分支结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type RouterSetting = {
  /**
   * 流程节点标识。
   *
   * @since 1.0.0
   */
  nodeId: string
  /**
   * 条件类型。
   *
   * @since 1.0.0
   */
  conditionType: ConditionType
  /**
   * 条件表达式。
   *
   * @since 1.0.0
   */
  conditionExpression: string
  /**
   * 条件组。
   *
   * @since 1.0.0
   */
  conditionGroups: ConditionGroup
}

// ==================== 触发器相关定义 ====================
/**
 * 触发器节点结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TriggerSetting = {
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: TriggerTypeEnum
  /**
   * 流程节点发起HTTP请求的配置。
   *
   * @since 1.0.0
   */
  httpRequestSetting?: HttpRequestTriggerSetting
  /**
   * 节点表单配置。
   *
   * @since 1.0.0
   */
  formSettings?: FormTriggerSetting[]
}

/**
 * 触发器类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum TriggerTypeEnum {
  /**
   * 发送 HTTP 请求触发器。
   *
   * @since 1.0.0
   */
  HTTP_REQUEST = 1,
  /**
   * 接收 HTTP 回调请求触发器。
   *
   * @since 1.0.0
   */
  HTTP_CALLBACK = 2,
  /**
   * 表单数据更新触发器。
   *
   * @since 1.0.0
   */
  FORM_UPDATE = 10,
  /**
   * 表单数据删除触发器。
   *
   * @since 1.0.0
   */
  FORM_DELETE = 11
}

/**
 * HTTP 请求触发器结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type HttpRequestTriggerSetting = {
  /**
   * 请求 URL。
   *
   * @since 1.0.0
   */
  url: string
  /**
   * 请求头参数设置。
   *
   * @since 1.0.0
   */
  header?: HttpRequestParam[]
  /**
   * 请求体参数设置。
   *
   * @since 1.0.0
   */
  body?: HttpRequestParam[]
  /**
   * 请求响应设置。
   *
   * @since 1.0.0
   */
  response?: Record<string, string>[]
}

/**
 * 流程表单触发器配置结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type FormTriggerSetting = {
  /**
   * 条件类型。
   *
   * @since 1.0.0
   */
  conditionType?: ConditionType
  /**
   * 条件表达式。
   *
   * @since 1.0.0
   */
  conditionExpression?: string
  /**
   * 条件组。
   *
   * @since 1.0.0
   */
  conditionGroups?: ConditionGroup
  /**
   * 更新表单字段配置。
   *
   * @since 1.0.0
   */
  updateFormFields?: Record<string, any>
  /**
   * 删除表单字段配置。
   *
   * @since 1.0.0
   */
  deleteFields?: string[]
}

export const TRIGGER_TYPES: DictDataVO[] = [
  { label: '发送 HTTP 请求', value: TriggerTypeEnum.HTTP_REQUEST },
  { label: '接收 HTTP 回调', value: TriggerTypeEnum.HTTP_CALLBACK },
  { label: '修改表单数据', value: TriggerTypeEnum.FORM_UPDATE },
  { label: '删除表单数据', value: TriggerTypeEnum.FORM_DELETE }
]

/**
 * 子流程节点结构定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type ChildProcessSetting = {
  /**
   * 被调用流程定义的标识。
   *
   * @since 1.0.0
   */
  calledProcessDefinitionKey: string
  /**
   * 被调用流程的名称。
   *
   * @since 1.0.0
   */
  calledProcessDefinitionName: string
  /**
   * 异步。
   *
   * @since 1.0.0
   */
  async: boolean
  /**
   * 子流程输入变量。
   *
   * @since 1.0.0
   */
  inVariables?: IOParameter[]
  /**
   * 子流程输出变量。
   *
   * @since 1.0.0
   */
  outVariables?: IOParameter[]
  /**
   * 是否启用 skipStartUserNode。
   *
   * @since 1.0.0
   */
  skipStartUserNode: boolean
  /**
   * 子流程发起人设置。
   *
   * @since 1.0.0
   */
  startUserSetting: StartUserSetting
  /**
   * 节点超时处理规则。
   *
   * @since 1.0.0
   */
  timeoutSetting: TimeoutSetting
  /**
   * 多实例任务的执行规则。
   *
   * @since 1.0.0
   */
  multiInstanceSetting: MultiInstanceSetting
}
/**
 * 输入输出参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type IOParameter = {
  /**
   * 来源对象。
   *
   * @since 1.0.0
   */
  source: string
  /**
   * 目标对象。
   *
   * @since 1.0.0
   */
  target: string
}
/**
 * 子流程发起人配置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type StartUserSetting = {
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type: ChildProcessStartUserTypeEnum
  /**
   * 表单字段。
   *
   * @since 1.0.0
   */
  formField?: string
  /**
   * 空值类型。
   *
   * @since 1.0.0
   */
  emptyType?: ChildProcessStartUserEmptyTypeEnum
}
/**
 * 超时设置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type TimeoutSetting = {
  /**
   * 是否启用。
   *
   * @since 1.0.0
   */
  enable: boolean
  /**
   * 类型标识。
   *
   * @since 1.0.0
   */
  type?: DelayTypeEnum
  /**
   * 时间表达式。
   *
   * @since 1.0.0
   */
  timeExpression?: string
}
/**
 * 多实例设置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export type MultiInstanceSetting = {
  /**
   * 是否启用。
   *
   * @since 1.0.0
   */
  enable: boolean
  /**
   * 是否启用 sequential。
   *
   * @since 1.0.0
   */
  sequential?: boolean
  /**
   * 审批通过比例。
   *
   * @since 1.0.0
   */
  approveRatio?: number
  /**
   * 来源类型。
   *
   * @since 1.0.0
   */
  sourceType?: ChildProcessMultiInstanceSourceTypeEnum
  /**
   * 来源对象。
   *
   * @since 1.0.0
   */
  source?: string
}
/**
 * 子流程发起人来源。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ChildProcessStartUserTypeEnum {
  /**
   * 同主流程发起人。
   *
   * @since 1.0.0
   */
  MAIN_PROCESS_START_USER = 1,
  /**
   * 表单。
   *
   * @since 1.0.0
   */
  FROM_FORM = 2
}
export const CHILD_PROCESS_START_USER_TYPE = [
  { label: '同主流程发起人', value: ChildProcessStartUserTypeEnum.MAIN_PROCESS_START_USER },
  { label: '表单', value: ChildProcessStartUserTypeEnum.FROM_FORM }
]
/**
 * 子流程找不到发起人时的处理方式。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ChildProcessStartUserEmptyTypeEnum {
  /**
   * 同主流程发起人。
   *
   * @since 1.0.0
   */
  MAIN_PROCESS_START_USER = 1,
  /**
   * 子流程管理员。
   *
   * @since 1.0.0
   */
  CHILD_PROCESS_ADMIN = 2,
  /**
   * 主流程管理员。
   *
   * @since 1.0.0
   */
  MAIN_PROCESS_ADMIN = 3
}
export const CHILD_PROCESS_START_USER_EMPTY_TYPE = [
  { label: '同主流程发起人', value: ChildProcessStartUserEmptyTypeEnum.MAIN_PROCESS_START_USER },
  { label: '子流程管理员', value: ChildProcessStartUserEmptyTypeEnum.CHILD_PROCESS_ADMIN },
  { label: '主流程管理员', value: ChildProcessStartUserEmptyTypeEnum.MAIN_PROCESS_ADMIN }
]
/**
 * 子流程多实例数据来源。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum ChildProcessMultiInstanceSourceTypeEnum {
  /**
   * 固定数量。
   *
   * @since 1.0.0
   */
  FIXED_QUANTITY = 1,
  /**
   * 数字表单。
   *
   * @since 1.0.0
   */
  NUMBER_FORM = 2,
  /**
   * 多选表单。
   *
   * @since 1.0.0
   */
  MULTIPLE_FORM = 3
}
export const CHILD_PROCESS_MULTI_INSTANCE_SOURCE_TYPE = [
  { label: '固定数量', value: ChildProcessMultiInstanceSourceTypeEnum.FIXED_QUANTITY },
  { label: '数字表单', value: ChildProcessMultiInstanceSourceTypeEnum.NUMBER_FORM },
  { label: '多选表单', value: ChildProcessMultiInstanceSourceTypeEnum.MULTIPLE_FORM }
]
