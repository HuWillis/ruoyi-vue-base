/**
 * 数据字典工具类
 */
import { useDictStoreWithOut } from '@/store/modules/dict'
import { ElementPlusInfoType } from '@/types/elementPlus'

const dictStore = useDictStoreWithOut()

/**
 * 获取 dictType 对应的数据字典数组。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface DictDataType {
  /**
   * 字典类型。
   *
   * @since 1.0.0
   */
  dictType: string
  /**
   * 界面显示的标签。
   *
   * @since 1.0.0
   */
  label: string
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string | number | boolean
  /**
   * 颜色类型。
   *
   * @since 1.0.0
   */
  colorType: ElementPlusInfoType | ''
  /**
   * 附加的样式类名。
   *
   * @since 1.0.0
   */
  cssClass: string
}

/**
 * 值为数字的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface NumberDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: number
}

/**
 * 值为字符串的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface StringDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: string
}

/**
 * 值为布尔值的字典选项。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export interface BooleanDictDataType extends DictDataType {
  /**
   * 当前取值。
   *
   * @since 1.0.0
   */
  value: boolean
}

/**
 * 按字典类型获取可选项。
 *
 * @param dictType - 字典类型
 * @returns 按字典类型获取可选项
 * @since 1.0.0
 */
export const getDictOptions = (dictType: string) => {
  return dictStore.getDictByType(dictType) || []
}

/**
 * 读取 IntDictOptions 信息。
 *
 * @param dictType - 字典类型
 * @returns  IntDictOptions 信息
 * @since 1.0.0
 */
export const getIntDictOptions = (dictType: string): NumberDictDataType[] => {
  // 获得通用的 DictDataType 列表
  const dictOptions: DictDataType[] = getDictOptions(dictType)
  // 转换成 number 类型的 NumberDictDataType 类型
  // why 需要特殊转换：避免 IDEA 在 v-for="dict in getIntDictOptions(...)" 时，el-option 的 key 会告警
  const dictOption: NumberDictDataType[] = []
  dictOptions.forEach((dict: DictDataType) => {
    dictOption.push({
      ...dict,
      value: parseInt(dict.value + '')
    })
  })
  return dictOption
}

/**
 * 获取字符串字典选项。
 *
 * @param dictType - 字典类型
 * @returns 字符串字典选项
 * @since 1.0.0
 */
export const getStrDictOptions = (dictType: string) => {
  // 获得通用的 DictDataType 列表
  const dictOptions: DictDataType[] = getDictOptions(dictType)
  // 转换成 string 类型的 StringDictDataType 类型
  // why 需要特殊转换：避免 IDEA 在 v-for="dict in getStrDictOptions(...)" 时，el-option 的 key 会告警
  const dictOption: StringDictDataType[] = []
  dictOptions.forEach((dict: DictDataType) => {
    dictOption.push({
      ...dict,
      value: dict.value + ''
    })
  })
  return dictOption
}

/**
 * 读取 BoolDictOptions 信息。
 *
 * @param dictType - 字典类型
 * @returns  BoolDictOptions 信息
 * @since 1.0.0
 */
export const getBoolDictOptions = (dictType: string): BooleanDictDataType[] => {
  const dictOption: BooleanDictDataType[] = []
  const dictOptions: DictDataType[] = getDictOptions(dictType)
  dictOptions.forEach((dict: DictDataType) => {
    dictOption.push({
      ...dict,
      value: dict.value + '' === 'true'
    })
  })
  return dictOption
}

/**
 * 获取指定字典类型的指定值对应的字典对象。
 *
 * @param dictType - 字典类型
 * @param value - 字典值
 * @returns DictDataType 字典对象
 * @since 1.0.0
 */
export const getDictObj = (dictType: string, value: any): DictDataType | undefined => {
  const dictOptions: DictDataType[] = getDictOptions(dictType)
  for (const dict of dictOptions) {
    if (dict.value === value + '') {
      return dict
    }
  }
}

/**
 * 获得字典数据的文本展示。
 *
 * @param dictType - 字典类型
 * @param value - 字典数据的值
 * @returns 字典名称
 * @since 1.0.0
 */
export const getDictLabel = (dictType: string, value: any): string => {
  const dictOptions: DictDataType[] = getDictOptions(dictType)
  const dictLabel = ref('')
  dictOptions.forEach((dict: DictDataType) => {
    if (dict.value === value + '') {
      dictLabel.value = dict.label
    }
  })
  return dictLabel.value
}

/**
 * 页面查询字典时使用的类型标识。
 *
 * @author HuWillis
 * @since 1.0.0
 */
export enum DICT_TYPE {
  /**
   * 报销单状态字典。
   *
   * @since 1.0.0
   */
  OA_REIMBURSE_STATUS = 'oa_reimburse_status',
  /**
   * 付款状态字典。
   *
   * @since 1.0.0
   */
  OA_PAY_STATUS = 'oa_pay_status',
  /**
   * 交通方式字典。
   *
   * @since 1.0.0
   */
  OA_TRANSPORT_TYPE = 'oa_transport_type',
  /**
   * 费用类型字典。
   *
   * @since 1.0.0
   */
  OA_EXPENSE_TYPE = 'oa_expense_type',
  /**
   * 申请紧急程度字典。
   *
   * @since 1.0.0
   */
  OA_APPLY_URGENCY = 'oa_apply_urgency',
  /**
   * 报销支付方式字典。
   *
   * @since 1.0.0
   */
  OA_REIMBURSEMENT_PAYMENT_METHOD = 'oa_reimbursement_payment_method',
  /**
   * 加班类型字典。
   *
   * @since 1.0.0
   */
  OA_OVERTIME_TYPE = 'oa_overtime_type',
  /**
   * 请假类型字典。
   *
   * @since 1.0.0
   */
  OA_LEAVE_TYPE = 'oa_leave_type',
  /**
   * 车辆状态字典。
   *
   * @since 1.0.0
   */
  OA_VEHICLE_STATUS = 'oa_vehicle_status',
  /**
   * 办公文件分类字典。
   *
   * @since 1.0.0
   */
  OA_FILE_CATEGORY = 'oa_file_category',
  /**
   * 文件权限级别字典。
   *
   * @since 1.0.0
   */
  OA_FILE_PERMISSION_LEVEL = 'oa_file_permission_level',
  /**
   * 文件主体类型字典。
   *
   * @since 1.0.0
   */
  OA_FILE_SUBJECT_TYPE = 'oa_file_subject_type',
  /**
   * 车辆归还状态字典。
   *
   * @since 1.0.0
   */
  OA_VEHICLE_RETURN_STATUS = 'oa_vehicle_return_status',
  /**
   * 会议室类型字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_TYPE = 'oa_meeting_room_type',
  /**
   * 办公用品分类。
   *
   * @since 1.0.0
   */
  OA_SUPPLY_CATEGORY = 'oa_supply_category',
  /**
   * 办公用品管理类型。
   *
   * @since 1.0.0
   */
  OA_SUPPLY_MANAGE_TYPE = 'oa_supply_manage_type',
  /**
   * 办公用品使用类型。
   *
   * @since 1.0.0
   */
  OA_SUPPLY_USE_TYPE = 'oa_supply_use_type',
  /**
   * 办公用品领取方式。
   *
   * @since 1.0.0
   */
  OA_SUPPLY_PICKUP_METHOD = 'oa_supply_pickup_method',
  /**
   * 办公用品明细状态。
   *
   * @since 1.0.0
   */
  OA_SUPPLY_ITEM_STATUS = 'oa_supply_item_status',
  /**
   * 会议室状态字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_STATUS = 'oa_meeting_room_status',
  /**
   * 会议室设备字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_EQUIPMENT = 'oa_meeting_room_equipment',
  /**
   * 会议室预订范围字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_BOOKING_SCOPE = 'oa_meeting_room_booking_scope',
  /**
   * 会议提醒方式字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_REMINDER_TYPE = 'oa_meeting_room_reminder_type',
  /**
   * 会议室使用状态字典。
   *
   * @since 1.0.0
   */
  OA_MEETING_ROOM_USE_STATUS = 'oa_meeting_room_use_status',
  /**
   * 车辆分类字典。
   *
   * @since 1.0.0
   */
  OA_VEHICLE_CATEGORY = 'oa_vehicle_category',
  /**
   * 印章类型字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_TYPE = 'oa_seal_type',
  /**
   * 印章分类字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_CATEGORY = 'oa_seal_category',
  /**
   * 印章状态字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_STATUS = 'oa_seal_status',
  /**
   * 用印申请类型字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_APPLY_TYPE = 'oa_seal_apply_type',
  /**
   * 用印方式字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_USE_MODE = 'oa_seal_use_mode',
  /**
   * 印章使用状态字典。
   *
   * @since 1.0.0
   */
  OA_SEAL_USE_STATUS = 'oa_seal_use_status',
  /**
   * 用户类型。
   *
   * @since 1.0.0
   */
  USER_TYPE = 'user_type',
  /**
   * 通用状态。
   *
   * @since 1.0.0
   */
  COMMON_STATUS = 'common_status',
  /**
   * 终端。
   *
   * @since 1.0.0
   */
  TERMINAL = 'terminal',
  /**
   * 数据间隔。
   *
   * @since 1.0.0
   */
  DATE_INTERVAL = 'date_interval',

  /**
   * ========== SYSTEM 模块 ==========。
   *
   * @since 1.0.0
   */
  SYSTEM_USER_SEX = 'system_user_sex',
  /**
   * 系统菜单类型。
   *
   * @since 1.0.0
   */
  SYSTEM_MENU_TYPE = 'system_menu_type',
  /**
   * 系统角色类型。
   *
   * @since 1.0.0
   */
  SYSTEM_ROLE_TYPE = 'system_role_type',
  /**
   * 系统数据范围。
   *
   * @since 1.0.0
   */
  SYSTEM_DATA_SCOPE = 'system_data_scope',
  /**
   * 系统公告类型。
   *
   * @since 1.0.0
   */
  SYSTEM_NOTICE_TYPE = 'system_notice_type',
  /**
   * 系统登录类型。
   *
   * @since 1.0.0
   */
  SYSTEM_LOGIN_TYPE = 'system_login_type',
  /**
   * 系统登录结果。
   *
   * @since 1.0.0
   */
  SYSTEM_LOGIN_RESULT = 'system_login_result',
  /**
   * 系统短信渠道编码。
   *
   * @since 1.0.0
   */
  SYSTEM_SMS_CHANNEL_CODE = 'system_sms_channel_code',
  /**
   * 系统短信模板类型。
   *
   * @since 1.0.0
   */
  SYSTEM_SMS_TEMPLATE_TYPE = 'system_sms_template_type',
  /**
   * 系统短信发送状态。
   *
   * @since 1.0.0
   */
  SYSTEM_SMS_SEND_STATUS = 'system_sms_send_status',
  /**
   * 系统短信接收状态。
   *
   * @since 1.0.0
   */
  SYSTEM_SMS_RECEIVE_STATUS = 'system_sms_receive_status',
  /**
   * 系统OAuth2授权类型。
   *
   * @since 1.0.0
   */
  SYSTEM_OAUTH2_GRANT_TYPE = 'system_oauth2_grant_type',
  /**
   * 系统邮件发送状态。
   *
   * @since 1.0.0
   */
  SYSTEM_MAIL_SEND_STATUS = 'system_mail_send_status',
  /**
   * 系统站内信模板类型。
   *
   * @since 1.0.0
   */
  SYSTEM_NOTIFY_TEMPLATE_TYPE = 'system_notify_template_type',
  /**
   * 系统社交类型。
   *
   * @since 1.0.0
   */
  SYSTEM_SOCIAL_TYPE = 'system_social_type',

  /**
   * ========== INFRA 模块 ==========。
   *
   * @since 1.0.0
   */
  INFRA_BOOLEAN_STRING = 'infra_boolean_string',
  /**
   * 基础设施定时任务状态。
   *
   * @since 1.0.0
   */
  INFRA_JOB_STATUS = 'infra_job_status',
  /**
   * 基础设施任务日志状态。
   *
   * @since 1.0.0
   */
  INFRA_JOB_LOG_STATUS = 'infra_job_log_status',
  /**
   * 基础设施接口异常日志流程状态。
   *
   * @since 1.0.0
   */
  INFRA_API_ERROR_LOG_PROCESS_STATUS = 'infra_api_error_log_process_status',
  /**
   * 基础设施配置类型。
   *
   * @since 1.0.0
   */
  INFRA_CONFIG_TYPE = 'infra_config_type',
  /**
   * 基础设施代码生成模板类型。
   *
   * @since 1.0.0
   */
  INFRA_CODEGEN_TEMPLATE_TYPE = 'infra_codegen_template_type',
  /**
   * 代码生成器前端模板类型。
   *
   * @since 1.0.0
   */
  INFRA_CODEGEN_FRONT_TYPE = 'infra_codegen_front_type',
  /**
   * 代码生成适用场景。
   *
   * @since 1.0.0
   */
  INFRA_CODEGEN_SCENE = 'infra_codegen_scene',
  /**
   * 基础设施文件存储。
   *
   * @since 1.0.0
   */
  INFRA_FILE_STORAGE = 'infra_file_storage',
  /**
   * 基础设施操作类型。
   *
   * @since 1.0.0
   */
  INFRA_OPERATE_TYPE = 'infra_operate_type',

  /**
   * ========== BPM 模块 ==========。
   *
   * @since 1.0.0
   */
  BPM_MODEL_TYPE = 'bpm_model_type',
  /**
   * 流程模型表单类型。
   *
   * @since 1.0.0
   */
  BPM_MODEL_FORM_TYPE = 'bpm_model_form_type',
  /**
   * 流程任务候选人策略。
   *
   * @since 1.0.0
   */
  BPM_TASK_CANDIDATE_STRATEGY = 'bpm_task_candidate_strategy',
  /**
   * 流程实例状态。
   *
   * @since 1.0.0
   */
  BPM_PROCESS_INSTANCE_STATUS = 'bpm_process_instance_status',
  /**
   * 流程任务状态。
   *
   * @since 1.0.0
   */
  BPM_TASK_STATUS = 'bpm_task_status',
  /**
   * 流程审批意见类型。
   *
   * @since 1.0.0
   */
  BPM_COMMENT_TYPE = 'bpm_comment_type',
  /**
   * 流程请假类型字典。
   *
   * @since 1.0.0
   */
  BPM_OA_LEAVE_TYPE = 'bpm_oa_leave_type',
  /**
   * 流程监听器类型。
   *
   * @since 1.0.0
   */
  BPM_PROCESS_LISTENER_TYPE = 'bpm_process_listener_type',
  /**
   * 流程监听器值类型。
   *
   * @since 1.0.0
   */
  BPM_PROCESS_LISTENER_VALUE_TYPE = 'bpm_process_listener_value_type',

  /**
   * ========== PAY 模块 ==========。
   *
   * @since 1.0.0
   */
  PAY_CHANNEL_CODE = 'pay_channel_code', // 支付渠道编码类型
  /**
   * 商户支付订单状态。
   *
   * @since 1.0.0
   */
  PAY_ORDER_STATUS = 'pay_order_status',
  /**
   * 退款订单状态。
   *
   * @since 1.0.0
   */
  PAY_REFUND_STATUS = 'pay_refund_status',
  /**
   * 商户支付回调状态。
   *
   * @since 1.0.0
   */
  PAY_NOTIFY_STATUS = 'pay_notify_status',
  /**
   * 商户支付回调状态。
   *
   * @since 1.0.0
   */
  PAY_NOTIFY_TYPE = 'pay_notify_type',
  /**
   * 转账订单类型。
   *
   * @since 1.0.0
   */
  PAY_TRANSFER_TYPE = 'pay_transfer_type',
  /**
   * 转账订单状态。
   *
   * @since 1.0.0
   */
  PAY_TRANSFER_STATUS = 'pay_transfer_status',

  /**
   * ========== MP 模块 ==========。
   *
   * @since 1.0.0
   */
  MP_AUTO_REPLY_REQUEST_MATCH = 'mp_auto_reply_request_match', // 自动回复请求匹配类型
  /**
   * 消息类型。
   *
   * @since 1.0.0
   */
  MP_MESSAGE_TYPE = 'mp_message_type',

  /**
   * ========== Member 会员模块 ==========。
   *
   * @since 1.0.0
   */
  MEMBER_POINT_BIZ_TYPE = 'member_point_biz_type', // 积分的业务类型
  /**
   * 会员经验业务类型。
   *
   * @since 1.0.0
   */
  MEMBER_EXPERIENCE_BIZ_TYPE = 'member_experience_biz_type',

  /**
   * ========== MALL - 商品模块 ==========。
   *
   * @since 1.0.0
   */
  PRODUCT_SPU_STATUS = 'product_spu_status', //商品状态

  /**
   * ========== MALL - 交易模块 ==========。
   *
   * @since 1.0.0
   */
  EXPRESS_CHARGE_MODE = 'trade_delivery_express_charge_mode', //快递的计费方式
  /**
   * 售后 - 状态。
   *
   * @since 1.0.0
   */
  TRADE_AFTER_SALE_STATUS = 'trade_after_sale_status',
  /**
   * 售后 - 方式。
   *
   * @since 1.0.0
   */
  TRADE_AFTER_SALE_WAY = 'trade_after_sale_way',
  /**
   * 售后 - 类型。
   *
   * @since 1.0.0
   */
  TRADE_AFTER_SALE_TYPE = 'trade_after_sale_type',
  /**
   * 订单 - 类型。
   *
   * @since 1.0.0
   */
  TRADE_ORDER_TYPE = 'trade_order_type',
  /**
   * 订单 - 状态。
   *
   * @since 1.0.0
   */
  TRADE_ORDER_STATUS = 'trade_order_status',
  /**
   * 订单项 - 售后状态。
   *
   * @since 1.0.0
   */
  TRADE_ORDER_ITEM_AFTER_SALE_STATUS = 'trade_order_item_after_sale_status',
  /**
   * 配送方式。
   *
   * @since 1.0.0
   */
  TRADE_DELIVERY_TYPE = 'trade_delivery_type',
  /**
   * 分佣模式。
   *
   * @since 1.0.0
   */
  BROKERAGE_ENABLED_CONDITION = 'brokerage_enabled_condition',
  /**
   * 分销关系绑定模式。
   *
   * @since 1.0.0
   */
  BROKERAGE_BIND_MODE = 'brokerage_bind_mode',
  /**
   * 佣金提现银行。
   *
   * @since 1.0.0
   */
  BROKERAGE_BANK_NAME = 'brokerage_bank_name',
  /**
   * 佣金提现类型。
   *
   * @since 1.0.0
   */
  BROKERAGE_WITHDRAW_TYPE = 'brokerage_withdraw_type',
  /**
   * 佣金业务类型。
   *
   * @since 1.0.0
   */
  BROKERAGE_RECORD_BIZ_TYPE = 'brokerage_record_biz_type',
  /**
   * 佣金状态。
   *
   * @since 1.0.0
   */
  BROKERAGE_RECORD_STATUS = 'brokerage_record_status',
  /**
   * 佣金提现状态。
   *
   * @since 1.0.0
   */
  BROKERAGE_WITHDRAW_STATUS = 'brokerage_withdraw_status',

  /**
   * ========== MALL - 营销模块 ==========。
   *
   * @since 1.0.0
   */
  PROMOTION_DISCOUNT_TYPE = 'promotion_discount_type', // 优惠类型
  /**
   * 营销的商品范围。
   *
   * @since 1.0.0
   */
  PROMOTION_PRODUCT_SCOPE = 'promotion_product_scope',
  /**
   * 优惠劵模板的有限期类型。
   *
   * @since 1.0.0
   */
  PROMOTION_COUPON_TEMPLATE_VALIDITY_TYPE = 'promotion_coupon_template_validity_type',
  /**
   * 优惠劵的状态。
   *
   * @since 1.0.0
   */
  PROMOTION_COUPON_STATUS = 'promotion_coupon_status',
  /**
   * 优惠劵的领取方式。
   *
   * @since 1.0.0
   */
  PROMOTION_COUPON_TAKE_TYPE = 'promotion_coupon_take_type',
  /**
   * 营销的条件类型枚举。
   *
   * @since 1.0.0
   */
  PROMOTION_CONDITION_TYPE = 'promotion_condition_type',
  /**
   * 砍价记录的状态。
   *
   * @since 1.0.0
   */
  PROMOTION_BARGAIN_RECORD_STATUS = 'promotion_bargain_record_status',
  /**
   * 拼团记录的状态。
   *
   * @since 1.0.0
   */
  PROMOTION_COMBINATION_RECORD_STATUS = 'promotion_combination_record_status',
  /**
   * banner 定位。
   *
   * @since 1.0.0
   */
  PROMOTION_BANNER_POSITION = 'promotion_banner_position',

  /**
   * ========== CRM - 客户管理模块 ==========。
   *
   * @since 1.0.0
   */
  CRM_AUDIT_STATUS = 'crm_audit_status', // CRM 审批状态
  /**
   * CRM 业务类型。
   *
   * @since 1.0.0
   */
  CRM_BIZ_TYPE = 'crm_biz_type',
  /**
   * CRM 商机结束状态类型。
   *
   * @since 1.0.0
   */
  CRM_BUSINESS_END_STATUS_TYPE = 'crm_business_end_status_type',
  /**
   * CRM 回款的还款方式。
   *
   * @since 1.0.0
   */
  CRM_RECEIVABLE_RETURN_TYPE = 'crm_receivable_return_type',
  /**
   * CRM 客户所属行业。
   *
   * @since 1.0.0
   */
  CRM_CUSTOMER_INDUSTRY = 'crm_customer_industry',
  /**
   * CRM 客户级别。
   *
   * @since 1.0.0
   */
  CRM_CUSTOMER_LEVEL = 'crm_customer_level',
  /**
   * CRM 客户来源。
   *
   * @since 1.0.0
   */
  CRM_CUSTOMER_SOURCE = 'crm_customer_source',
  /**
   * CRM 商品状态。
   *
   * @since 1.0.0
   */
  CRM_PRODUCT_STATUS = 'crm_product_status',
  /**
   * CRM 数据权限的级别。
   *
   * @since 1.0.0
   */
  CRM_PERMISSION_LEVEL = 'crm_permission_level',
  /**
   * CRM 产品单位。
   *
   * @since 1.0.0
   */
  CRM_PRODUCT_UNIT = 'crm_product_unit',
  /**
   * CRM 跟进方式。
   *
   * @since 1.0.0
   */
  CRM_FOLLOW_UP_TYPE = 'crm_follow_up_type',

  /**
   * ========== PMS - 项目管理模块 ==========。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_TYPE = 'pms_project_type', // PMS 项目类型
  /**
   * PMS 项目状态。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_STATUS = 'pms_project_status',
  /**
   * PMS 项目优先级。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_LEVEL = 'pms_project_level',
  /**
   * PMS 项目分组类型。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_GROUP_TYPE = 'pms_project_group_type',
  /**
   * PMS 项目列表场景。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_SCENE_TYPE = 'pms_project_scene_type',
  /**
   * PMS 项目排序类型。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_SORT_TYPE = 'pms_project_sort_type',
  /**
   * PMS 项目成员权限级别。
   *
   * @since 1.0.0
   */
  PMS_PROJECT_MEMBER_LEVEL = 'pms_project_member_level',
  /**
   * PMS 迭代状态。
   *
   * @since 1.0.0
   */
  PMS_ITERATION_STATUS = 'pms_iteration_status',
  /**
   * PMS 工作项类型。
   *
   * @since 1.0.0
   */
  PMS_WORK_ITEM_TYPE = 'pms_work_item_type',
  /**
   * PMS 工作项语义状态。
   *
   * @since 1.0.0
   */
  PMS_WORK_ITEM_STATUS_TYPE = 'pms_work_item_status_type',
  /**
   * PMS 工作项生命周期状态。
   *
   * @since 1.0.0
   */
  PMS_WORK_ITEM_LIFECYCLE_STATUS = 'pms_work_item_lifecycle_status',
  /**
   * PMS 工作项优先级。
   *
   * @since 1.0.0
   */
  PMS_WORK_ITEM_PRIORITY = 'pms_work_item_priority',
  /**
   * PMS 工作项缺陷类型。
   *
   * @since 1.0.0
   */
  PMS_WORK_ITEM_DEFECT_TYPE = 'pms_work_item_defect_type',
  /**
   * PMS 知识对象类型。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_OBJECT_TYPE = 'pms_knowledge_object_type',
  /**
   * PMS 知识文档类型。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_DOCUMENT_TYPE = 'pms_knowledge_document_type',
  /**
   * PMS 知识文档状态。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_DOCUMENT_STATUS = 'pms_knowledge_document_status',
  /**
   * PMS 知识内容协作等级。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_CONTENT_LEVEL = 'pms_knowledge_content_level',
  /**
   * PMS 知识库分组类型。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_GROUP_TYPE = 'pms_knowledge_group_type',
  /**
   * PMS 知识库成员等级。
   *
   * @since 1.0.0
   */
  PMS_KNOWLEDGE_LIBRARY_MEMBER_LEVEL = 'pms_knowledge_library_member_level',

  /**
   * ========== OA - 办公自动化模块 ==========。
   *
   * @since 1.0.0
   */
  OA_PRIORITY = 'oa_priority', // OA 优先级
  /**
   * OA 日程类型。
   *
   * @since 1.0.0
   */
  OA_SCHEDULE_TYPE = 'oa_schedule_type',
  /**
   * OA 计划类型。
   *
   * @since 1.0.0
   */
  OA_PLAN_TYPE = 'oa_plan_type',
  /**
   * OA 计划状态。
   *
   * @since 1.0.0
   */
  OA_PLAN_STATUS = 'oa_plan_status',
  /**
   * OA 工作汇报类型。
   *
   * @since 1.0.0
   */
  OA_WORK_REPORT_TYPE = 'oa_work_report_type',
  /**
   * OA 工作汇报状态。
   *
   * @since 1.0.0
   */
  OA_WORK_REPORT_STATUS = 'oa_work_report_status',
  /**
   * OA 笔记类型。
   *
   * @since 1.0.0
   */
  OA_NOTE_TYPE = 'oa_note_type',
  /**
   * OA 讨论类型。
   *
   * @since 1.0.0
   */
  OA_DISCUSSION_TYPE = 'oa_discussion_type',
  /**
   * OA 任务类型。
   *
   * @since 1.0.0
   */
  OA_TASK_TYPE = 'oa_task_type',
  /**
   * OA 任务状态。
   *
   * @since 1.0.0
   */
  OA_TASK_STATUS = 'oa_task_status',
  /**
   * OA 公告类型。
   *
   * @since 1.0.0
   */
  OA_ANNOUNCEMENT_TYPE = 'oa_announcement_type',
  /**
   * OA 考勤类型。
   *
   * @since 1.0.0
   */
  OA_ATTENDANCE_TYPE = 'oa_attendance_type',
  /**
   * OA 考勤状态。
   *
   * @since 1.0.0
   */
  OA_ATTENDANCE_STATUS = 'oa_attendance_status',

  /**
   * ========== FMS - 财务管理模块 ==========。
   *
   * @since 1.0.0
   */
  FMS_ACCOUNT_USER_LEVEL = 'fms_account_user_level', // FMS 账套用户权限级别
  /**
   * FMS 科目类别。
   *
   * @since 1.0.0
   */
  FMS_SUBJECT_CATEGORY = 'fms_subject_category',
  /**
   * FMS 借贷方向。
   *
   * @since 1.0.0
   */
  FMS_DEBIT_CREDIT_DIRECTION = 'fms_debit_credit_direction',
  /**
   * FMS 财务指标取数报表类型。
   *
   * @since 1.0.0
   */
  FMS_FINANCE_INDICATOR_TYPE = 'fms_finance_indicator_type',
  /**
   * FMS 科目类型。
   *
   * @since 1.0.0
   */
  FMS_SUBJECT_TYPE = 'fms_subject_type',
  /**
   * FMS 辅助核算类别。
   *
   * @since 1.0.0
   */
  FMS_AUXILIARY_TYPE = 'fms_auxiliary_type',
  /**
   * FMS 凭证状态。
   *
   * @since 1.0.0
   */
  FMS_VOUCHER_STATUS = 'fms_voucher_status',
  /**
   * FMS 凭证整理方式。
   *
   * @since 1.0.0
   */
  FMS_VOUCHER_TIDY_TYPE = 'fms_voucher_tidy_type',
  /**
   * FMS 报表公式取数规则。
   *
   * @since 1.0.0
   */
  FMS_FORMULA_RULE = 'fms_formula_rule',
  /**
   * FMS 财务报表类型。
   *
   * @since 1.0.0
   */
  FMS_REPORT_TYPE = 'fms_report_type',
  /**
   * FMS 财务报表期间类型。
   *
   * @since 1.0.0
   */
  FMS_REPORT_PERIOD_TYPE = 'fms_report_period_type',
  /**
   * FMS 账簿余额方向模式。
   *
   * @since 1.0.0
   */
  FMS_LEDGER_BALANCE_MODE = 'fms_ledger_balance_mode',
  /**
   * FMS 会计制度。
   *
   * @since 1.0.0
   */
  FMS_ACCOUNTING_STANDARD = 'fms_accounting_standard',
  /**
   * FMS 结账方案类型。
   *
   * @since 1.0.0
   */
  FMS_CLOSING_TYPE = 'fms_closing_type',
  /**
   * FMS 结账取数期间。
   *
   * @since 1.0.0
   */
  FMS_CLOSING_TIME_TYPE = 'fms_closing_time_type',
  /**
   * FMS 结账凭证类型。
   *
   * @since 1.0.0
   */
  FMS_CLOSING_VOUCHER_TYPE = 'fms_closing_voucher_type',
  /**
   * FMS 结账模板分类。
   *
   * @since 1.0.0
   */
  FMS_CLOSING_TEMPLATE_CATEGORY = 'fms_closing_template_category',

  /**
   * ========== HRM - 人力资源模块 ==========。
   *
   * @since 1.0.0
   */
  HRM_EMPLOYEE_ENTRY_STATUS = 'hrm_employee_entry_status', // HRM 员工入职状态
  /**
   * HRM 员工状态。
   *
   * @since 1.0.0
   */
  HRM_EMPLOYEE_STATUS = 'hrm_employee_status',
  /**
   * HRM 聘用形式。
   *
   * @since 1.0.0
   */
  HRM_EMPLOYEE_TYPE = 'hrm_employee_type',
  /**
   * HRM 员工学历。
   *
   * @since 1.0.0
   */
  HRM_EMPLOYEE_EDUCATION = 'hrm_employee_education',
  /**
   * HRM 招聘职位状态。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_POST_STATUS = 'hrm_recruit_post_status',
  /**
   * HRM 招聘工作性质。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_JOB_NATURE = 'hrm_recruit_job_nature',
  /**
   * HRM 招聘工作经验。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_WORK_TIME = 'hrm_recruit_work_time',
  /**
   * HRM 招聘职位学历要求。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_POST_EDUCATION = 'hrm_recruit_post_education',
  /**
   * HRM 招聘薪资单位。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_SALARY_UNIT = 'hrm_recruit_salary_unit',
  /**
   * HRM 招聘紧急程度。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_EMERGENCY_LEVEL = 'hrm_recruit_emergency_level',
  /**
   * HRM 招聘候选人状态。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_CANDIDATE_STATUS = 'hrm_recruit_candidate_status',
  /**
   * HRM 招聘候选人学历。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_CANDIDATE_EDUCATION = 'hrm_recruit_candidate_education',
  /**
   * HRM 招聘面试方式。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_INTERVIEW_TYPE = 'hrm_recruit_interview_type',
  /**
   * HRM 招聘面试结果。
   *
   * @since 1.0.0
   */
  HRM_RECRUIT_INTERVIEW_RESULT = 'hrm_recruit_interview_result',
  /**
   * HRM 打卡类型。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_CLOCK_TYPE = 'hrm_attendance_clock_type',
  /**
   * HRM 打卡来源。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_CLOCK_SOURCE = 'hrm_attendance_clock_source',
  /**
   * HRM 打卡状态。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_CLOCK_STATUS = 'hrm_attendance_clock_status',
  /**
   * HRM 考勤节假日类型。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_HOLIDAY_TYPE = 'hrm_attendance_holiday_type',
  /**
   * HRM 请假类型。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_LEAVE_TYPE = 'hrm_attendance_leave_type',
  /**
   * HRM 考勤是否。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_YES_NO = 'hrm_attendance_yes_no',
  /**
   * HRM 迟到早退扣款方式。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_LATE_EARLY_DEDUCT_METHOD = 'hrm_attendance_late_early_deduct_method',
  /**
   * HRM 旷工扣款方式。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_ABSENTEEISM_DEDUCT_METHOD = 'hrm_attendance_absenteeism_deduct_method',
  /**
   * HRM 缺卡扣款方式。
   *
   * @since 1.0.0
   */
  HRM_ATTENDANCE_MISSCARD_DEDUCT_METHOD = 'hrm_attendance_misscard_deduct_method',
  /**
   * HRM 薪资调整原因。
   *
   * @since 1.0.0
   */
  HRM_SALARY_CHANGE_REASON = 'hrm_salary_change_reason',
  /**
   * HRM 薪资档案状态。
   *
   * @since 1.0.0
   */
  HRM_SALARY_CHANGE_TYPE = 'hrm_salary_change_type',
  /**
   * HRM 薪资调整记录状态。
   *
   * @since 1.0.0
   */
  HRM_SALARY_CHANGE_RECORD_STATUS = 'hrm_salary_change_record_status',
  /**
   * HRM 工资表状态。
   *
   * @since 1.0.0
   */
  HRM_SALARY_MONTH_STATUS = 'hrm_salary_month_status',
  /**
   * HRM 薪资计税类型。
   *
   * @since 1.0.0
   */
  HRM_SALARY_TAX_TYPE = 'hrm_salary_tax_type',
  /**
   * HRM 薪资项类型。
   *
   * @since 1.0.0
   */
  HRM_SALARY_OPTION_TYPE = 'hrm_salary_option_type',
  /**
   * HRM 工资条阅读状态。
   *
   * @since 1.0.0
   */
  HRM_SALARY_SLIP_READ_STATUS = 'hrm_salary_slip_read_status',
  /**
   * HRM 薪资是否。
   *
   * @since 1.0.0
   */
  HRM_SALARY_YES_NO = 'hrm_salary_yes_no',
  /**
   * HRM 社保方案类型。
   *
   * @since 1.0.0
   */
  HRM_INSURANCE_SCHEME_TYPE = 'hrm_insurance_scheme_type',
  /**
   * HRM 社保项目类型。
   *
   * @since 1.0.0
   */
  HRM_INSURANCE_PROJECT_TYPE = 'hrm_insurance_project_type',
  /**
   * HRM 社保表状态。
   *
   * @since 1.0.0
   */
  HRM_INSURANCE_MONTH_STATUS = 'hrm_insurance_month_status',
  /**
   * HRM 参保状态。
   *
   * @since 1.0.0
   */
  HRM_INSURANCE_EMP_STATUS = 'hrm_insurance_emp_status',
  /**
   * HRM 绩效计划状态。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_PLAN_STATUS = 'hrm_performance_plan_status',
  /**
   * HRM 绩效阶段状态。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_STAGE_STATUS = 'hrm_performance_stage_status',
  /**
   * HRM 绩效考核阶段处理状态。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_ASSESSMENT_STAGE_STATUS = 'hrm_performance_assessment_stage_status',
  /**
   * HRM 绩效申诉状态。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_APPEAL_STATUS = 'hrm_performance_appeal_status',
  /**
   * HRM 绩效计分方式。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_SCORE_CALCULATION = 'hrm_performance_score_calculation',
  /**
   * HRM 绩效上限类型。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_UPPER_LIMIT_TYPE = 'hrm_performance_upper_limit_type',
  /**
   * HRM 绩效是否。
   *
   * @since 1.0.0
   */
  HRM_PERFORMANCE_YES_NO = 'hrm_performance_yes_no',

  /**
   * ========== ERP - 企业资源计划模块  ==========。
   *
   * @since 1.0.0
   */
  ERP_AUDIT_STATUS = 'erp_audit_status', // ERP 审批状态
  /**
   * 库存明细的业务类型。
   *
   * @since 1.0.0
   */
  ERP_STOCK_RECORD_BIZ_TYPE = 'erp_stock_record_biz_type',

  /**
   * ========== WMS - 仓库管理模块 ==========。
   *
   * @since 1.0.0
   */
  WMS_MERCHANT_TYPE = 'merchant_type', // WMS 往来企业类型
  /**
   * WMS 单据类型。
   *
   * @since 1.0.0
   */
  WMS_ORDER_TYPE = 'wms_order_type',
  /**
   * WMS 单据状态。
   *
   * @since 1.0.0
   */
  WMS_ORDER_STATUS = 'wms_order_status',
  /**
   * WMS 入库单类型。
   *
   * @since 1.0.0
   */
  WMS_RECEIPT_ORDER_TYPE = 'wms_receipt_order_type',
  /**
   * WMS 出库单类型。
   *
   * @since 1.0.0
   */
  WMS_SHIPMENT_ORDER_TYPE = 'wms_shipment_order_type',

  /**
   * ========== AI - 人工智能模块  ==========。
   *
   * @since 1.0.0
   */
  AI_PLATFORM = 'ai1_platform', // AI 平台
  /**
   * AI 模型类型。
   *
   * @since 1.0.0
   */
  AI_MODEL_TYPE = 'ai1_model_type',
  /**
   * AI 图片状态。
   *
   * @since 1.0.0
   */
  AI_IMAGE_STATUS = 'ai1_image_status',
  /**
   * AI 绘图生成方式。
   *
   * @since 1.0.0
   */
  AI_IMAGE_MODE = 'ai1_image_mode',
  /**
   * AI 音乐状态。
   *
   * @since 1.0.0
   */
  AI_MUSIC_STATUS = 'ai1_music_status',
  /**
   * AI 视频状态。
   *
   * @since 1.0.0
   */
  AI_VIDEO_STATUS = 'ai1_video_status',
  /**
   * AI 视频创作类型。
   *
   * @since 1.0.0
   */
  AI_VIDEO_TYPE = 'ai1_video_type',
  /**
   * AI 短剧生成状态。
   *
   * @since 1.0.0
   */
  AI_DRAMA_STATUS = 'ai1_drama_status',
  /**
   * AI 短剧项目状态。
   *
   * @since 1.0.0
   */
  AI_DRAMA_PROJECT_STATUS = 'ai1_drama_project_status',
  /**
   * AI 短剧画风。
   *
   * @since 1.0.0
   */
  AI_DRAMA_STYLE = 'ai1_drama_style',
  /**
   * AI 短剧角色等级。
   *
   * @since 1.0.0
   */
  AI_DRAMA_CHARACTER_ROLE_LEVEL = 'ai1_drama_character_role_level',
  /**
   * AI 短剧角色服装华丽度。
   *
   * @since 1.0.0
   */
  AI_DRAMA_CHARACTER_COSTUME_TIER = 'ai1_drama_character_costume_tier',
  /**
   * AI 短剧镜头场景类型。
   *
   * @since 1.0.0
   */
  AI_DRAMA_SCENE_TYPE = 'ai1_drama_scene_type',
  /**
   * AI 短剧生成任务类型。
   *
   * @since 1.0.0
   */
  AI_DRAMA_TASK_TYPE = 'ai1_drama_task_type',
  /**
   * AI PPT 状态。
   *
   * @since 1.0.0
   */
  AI_PPT_STATUS = 'ai1_ppt_status',
  /**
   * AI 生成模式。
   *
   * @since 1.0.0
   */
  AI_GENERATE_MODE = 'ai1_generate_mode',
  /**
   * AI 写作类型。
   *
   * @since 1.0.0
   */
  AI_WRITE_TYPE = 'ai1_write_type',
  /**
   * AI 写作长度。
   *
   * @since 1.0.0
   */
  AI_WRITE_LENGTH = 'ai1_write_length',
  /**
   * AI 写作格式。
   *
   * @since 1.0.0
   */
  AI_WRITE_FORMAT = 'ai1_write_format',
  /**
   * AI 写作语气。
   *
   * @since 1.0.0
   */
  AI_WRITE_TONE = 'ai1_write_tone',
  /**
   * AI 写作语言。
   *
   * @since 1.0.0
   */
  AI_WRITE_LANGUAGE = 'ai1_write_language',
  /**
   * AI MCP Client 名字。
   *
   * @since 1.0.0
   */
  AI_MCP_CLIENT_NAME = 'ai1_mcp_client_name',
  /**
   * AI 请求日志业务类型。
   *
   * @since 1.0.0
   */
  AI_REQUEST_LOG_BIZ_TYPE = 'ai1_request_log_biz_type',
  /**
   * AI 请求日志状态。
   *
   * @since 1.0.0
   */
  AI_REQUEST_LOG_STATUS = 'ai1_request_log_status',
  /**
   * AI Agent 分类。
   *
   * @since 1.0.0
   */
  AI_AGENT_CATEGORY = 'ai1_agent_category',
  /**
   * AI 会话消息角色。
   *
   * @since 1.0.0
   */
  AI_SESSION_MESSAGE_ROLE = 'ai1_session_message_role',
  /**
   * AI 会话消息状态。
   *
   * @since 1.0.0
   */
  AI_SESSION_MESSAGE_STATUS = 'ai1_session_message_status',
  /**
   * AI 会话消息片段类型。
   *
   * @since 1.0.0
   */
  AI_SESSION_MESSAGE_PART_TYPE = 'ai1_session_message_part_type',
  /**
   * AI 知识库文档处理状态。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_PROCESS_STATUS = 'ai1_knowledge_process_status',
  /**
   * AI 知识库文档分段方式。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_CHUNK_STRATEGY = 'ai1_knowledge_chunk_strategy',
  /**
   * AI 知识库检索模式。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_RETRIEVAL_MODE = 'ai1_knowledge_retrieval_mode',
  /**
   * AI 知识库全文索引状态。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_SEARCH_INDEX_STATUS = 'ai1_knowledge_search_index_status',
  /**
   * AI 知识库融合策略。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_FUSION_STRATEGY = 'ai1_knowledge_fusion_strategy',
  /**
   * AI 知识库解析引擎。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_PARSE_ENGINE = 'ai1_knowledge_parse_engine',
  /**
   * AI 知识库去重策略。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_DEDUP_STRATEGY = 'ai1_knowledge_dedup_strategy',
  /**
   * AI 知识库冲突动作。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_DEDUP_ACTION = 'ai1_knowledge_dedup_action',
  /**
   * AI 知识库分段来源。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_CHUNK_SOURCE = 'ai1_knowledge_chunk_source',
  /**
   * AI 知识库文档来源。
   *
   * @since 1.0.0
   */
  AI_KNOWLEDGE_DOCUMENT_SOURCE = 'ai1_knowledge_document_source',

  /**
   * ========== IOT - 物联网模块  ==========。
   *
   * @since 1.0.0
   */
  IOT_NET_TYPE = 'iot_net_type', // IOT 联网方式
  /**
   * IOT 产品状态。
   *
   * @since 1.0.0
   */
  IOT_PRODUCT_STATUS = 'iot_product_status',
  /**
   * IOT 产品设备类型。
   *
   * @since 1.0.0
   */
  IOT_PRODUCT_DEVICE_TYPE = 'iot_product_device_type',
  /**
   * IOT 协议类型。
   *
   * @since 1.0.0
   */
  IOT_PROTOCOL_TYPE = 'iot_protocol_type',
  /**
   * IOT 序列化类型。
   *
   * @since 1.0.0
   */
  IOT_SERIALIZE_TYPE = 'iot_serialize_type',
  /**
   * IOT 定位类型。
   *
   * @since 1.0.0
   */
  IOT_LOCATION_TYPE = 'iot_location_type',
  /**
   * IOT 设备状态。
   *
   * @since 1.0.0
   */
  IOT_DEVICE_STATE = 'iot_device_state',
  /**
   * IOT 产品功能类型。
   *
   * @since 1.0.0
   */
  IOT_THING_MODEL_TYPE = 'iot_thing_model_type',
  /**
   * IOT 物模型单位。
   *
   * @since 1.0.0
   */
  IOT_THING_MODEL_UNIT = 'iot_thing_model_unit',
  /**
   * IOT 读写类型。
   *
   * @since 1.0.0
   */
  IOT_RW_TYPE = 'iot_rw_type',
  /**
   * IoT 数据流转目的类型。
   *
   * @since 1.0.0
   */
  IOT_DATA_SINK_TYPE_ENUM = 'iot_data_sink_type_enum',
  /**
   * IoT 场景流转的触发类型枚举。
   *
   * @since 1.0.0
   */
  IOT_RULE_SCENE_TRIGGER_TYPE_ENUM = 'iot_rule_scene_trigger_type_enum',
  /**
   * IoT 规则场景的触发类型枚举。
   *
   * @since 1.0.0
   */
  IOT_RULE_SCENE_ACTION_TYPE_ENUM = 'iot_rule_scene_action_type_enum',
  /**
   * IoT 告警级别。
   *
   * @since 1.0.0
   */
  IOT_ALERT_LEVEL = 'iot_alert_level',
  /**
   * IoT 告警接收类型。
   *
   * @since 1.0.0
   */
  IOT_ALERT_RECEIVE_TYPE = 'iot_alert_receive_type',
  /**
   * IoT OTA任务设备范围。
   *
   * @since 1.0.0
   */
  IOT_OTA_TASK_DEVICE_SCOPE = 'iot_ota_task_device_scope',
  /**
   * IoT OTA 任务状态。
   *
   * @since 1.0.0
   */
  IOT_OTA_TASK_STATUS = 'iot_ota_task_status',
  /**
   * IoT OTA 记录状态。
   *
   * @since 1.0.0
   */
  IOT_OTA_TASK_RECORD_STATUS = 'iot_ota_task_record_status',
  /**
   * IoT Modbus 工作模式。
   *
   * @since 1.0.0
   */
  IOT_MODBUS_MODE = 'iot_modbus_mode',
  /**
   * IoT Modbus 帧格式。
   *
   * @since 1.0.0
   */
  IOT_MODBUS_FRAME_FORMAT = 'iot_modbus_frame_format',

  /**
   * ========== MES - 制造执行系统模块  ==========。
   *
   * @since 1.0.0
   */
  MES_MD_ITEM_OR_PRODUCT = 'mes_md_item_or_product', // MES 物料产品标识
  /**
   * MES 客户类型。
   *
   * @since 1.0.0
   */
  MES_CLIENT_TYPE = 'mes_client_type',
  /**
   * MES 供应商级别。
   *
   * @since 1.0.0
   */
  MES_VENDOR_LEVEL = 'mes_vendor_level',
  /**
   * MES 假期类型。
   *
   * @since 1.0.0
   */
  MES_CAL_HOLIDAY_TYPE = 'mes_cal_holiday_type',
  /**
   * MES 轮班方式。
   *
   * @since 1.0.0
   */
  MES_CAL_SHIFT_TYPE = 'mes_cal_shift_type',
  /**
   * MES 倒班方式。
   *
   * @since 1.0.0
   */
  MES_CAL_SHIFT_METHOD = 'mes_cal_shift_method',
  /**
   * MES 班组类型。
   *
   * @since 1.0.0
   */
  MES_CAL_CALENDAR_TYPE = 'mes_cal_calendar_type',
  /**
   * MES 排班计划状态。
   *
   * @since 1.0.0
   */
  MES_CAL_PLAN_STATUS = 'mes_cal_plan_status',
  /**
   * MES 工具状态。
   *
   * @since 1.0.0
   */
  MES_TM_TOOL_STATUS = 'mes_tm_tool_status',
  /**
   * MES 保养维护类型。
   *
   * @since 1.0.0
   */
  MES_TM_MAINTEN_TYPE = 'mes_tm_mainten_type',
  /**
   * MES 设备状态。
   *
   * @since 1.0.0
   */
  MES_DV_MACHINERY_STATUS = 'mes_dv_machinery_status',
  /**
   * MES 点检保养项目类型。
   *
   * @since 1.0.0
   */
  MES_DV_SUBJECT_TYPE = 'mes_dv_subject_type',
  /**
   * MES 检测项类型。
   *
   * @since 1.0.0
   */
  MES_INDICATOR_TYPE = 'mes_indicator_type',
  /**
   * MES 质检结果值类型。
   *
   * @since 1.0.0
   */
  MES_QC_RESULT_TYPE = 'mes_qc_result_type',
  /**
   * MES 缺陷等级。
   *
   * @since 1.0.0
   */
  MES_DEFECT_LEVEL = 'mes_defect_level',
  /**
   * MES 生产工单状态。
   *
   * @since 1.0.0
   */
  MES_PRO_WORK_ORDER_STATUS = 'mes_pro_work_order_status',
  /**
   * MES 工单来源类型。
   *
   * @since 1.0.0
   */
  MES_PRO_WORK_ORDER_SOURCE_TYPE = 'mes_pro_work_order_source_type',
  /**
   * MES 工单类型。
   *
   * @since 1.0.0
   */
  MES_PRO_WORK_ORDER_TYPE = 'mes_pro_work_order_type',
  /**
   * MES 质检方案类型。
   *
   * @since 1.0.0
   */
  MES_QC_TYPE = 'mes_qc_type',
  /**
   * MES 工序关系类型。
   *
   * @since 1.0.0
   */
  MES_PRO_LINK_TYPE = 'mes_pro_link_type',
  /**
   * MES 生产任务状态。
   *
   * @since 1.0.0
   */
  MES_PRO_TASK_STATUS = 'mes_pro_task_status',
  /**
   * MES 时间单位。
   *
   * @since 1.0.0
   */
  MES_TIME_UNIT_TYPE = 'mes_time_unit_type',
  /**
   * MES 单据状态。
   *
   * @since 1.0.0
   */
  MES_ORDER_STATUS = 'mes_order_status',
  /**
   * MES 检测结果。
   *
   * @since 1.0.0
   */
  MES_QC_CHECK_RESULT = 'mes_qc_check_result',
  /**
   * MES 来源单据类型。
   *
   * @since 1.0.0
   */
  MES_QC_SOURCE_DOC_TYPE = 'mes_qc_source_doc_type',
  /**
   * MES IPQC 检验类型。
   *
   * @since 1.0.0
   */
  MES_IPQC_TYPE = 'mes_ipqc_type',
  /**
   * MES 点检保养周期类型。
   *
   * @since 1.0.0
   */
  MES_DV_CYCLE_TYPE = 'mes_dv_cycle_type',
  /**
   * MES 点检保养方案状态。
   *
   * @since 1.0.0
   */
  MES_DV_CHECK_PLAN_STATUS = 'mes_dv_check_plan_status',
  /**
   * MES 保养记录状态。
   *
   * @since 1.0.0
   */
  MES_MAINTEN_RECORD_STATUS = 'mes_mainten_record_status',
  /**
   * MES 保养结果。
   *
   * @since 1.0.0
   */
  MES_MAINTEN_STATUS = 'mes_mainten_status',
  /**
   * MES 维修工单状态。
   *
   * @since 1.0.0
   */
  MES_DV_REPAIR_STATUS = 'mes_dv_repair_status',
  /**
   * MES 维修结果。
   *
   * @since 1.0.0
   */
  MES_DV_REPAIR_RESULT = 'mes_dv_repair_result',
  /**
   * MES 点检记录状态。
   *
   * @since 1.0.0
   */
  MES_DV_CHECK_RECORD_STATUS = 'mes_dv_check_record_status',
  /**
   * MES 点检结果。
   *
   * @since 1.0.0
   */
  MES_DV_CHECK_RESULT = 'mes_dv_check_result',
  /**
   * MES 生产报工状态。
   *
   * @since 1.0.0
   */
  MES_PRO_FEEDBACK_STATUS = 'mes_pro_feedback_status',
  /**
   * MES 生产报工类型。
   *
   * @since 1.0.0
   */
  MES_PRO_FEEDBACK_TYPE = 'mes_pro_feedback_type',
  /**
   * MES 生产报工途径。
   *
   * @since 1.0.0
   */
  MES_PRO_FEEDBACK_CHANNEL = 'mes_pro_feedback_channel',
  /**
   * MES 安灯处置状态。
   *
   * @since 1.0.0
   */
  MES_PRO_ANDON_STATUS = 'mes_pro_andon_status',
  /**
   * MES 安灯级别。
   *
   * @since 1.0.0
   */
  MES_PRO_ANDON_LEVEL = 'mes_pro_andon_level',
  /**
   * MES 上下工状态类型。
   *
   * @since 1.0.0
   */
  MES_PRO_WORK_RECORD_TYPE = 'mes_pro_work_record_type',
  /**
   * MES 退货检验类型。
   *
   * @since 1.0.0
   */
  MES_RQC_TYPE = 'mes_rqc_type',
  /**
   * MES 到货通知单状态。
   *
   * @since 1.0.0
   */
  MES_WM_ARRIVAL_NOTICE_STATUS = 'mes_wm_arrival_notice_status',
  /**
   * MES 物料接收单状态。
   *
   * @since 1.0.0
   */
  MES_WM_ITEM_RECEIPT_STATUS = 'mes_wm_item_receipt_status',
  /**
   * MES 转移单状态。
   *
   * @since 1.0.0
   */
  MES_WM_TRANSFER_STATUS = 'mes_wm_transfer_status',
  /**
   * MES 转移单类型。
   *
   * @since 1.0.0
   */
  MES_WM_TRANSFER_TYPE = 'mes_wm_transfer_type',
  /**
   * MES 盘点类型。
   *
   * @since 1.0.0
   */
  MES_WM_STOCK_TAKING_TYPE = 'mes_wm_stock_taking_type',
  /**
   * MES 盘点任务状态。
   *
   * @since 1.0.0
   */
  MES_WM_STOCK_TAKING_TASK_STATUS = 'mes_wm_stock_taking_task_status',
  /**
   * MES 盘点任务行状态。
   *
   * @since 1.0.0
   */
  MES_WM_STOCK_TAKING_LINE_STATUS = 'mes_wm_stock_taking_task_line_status',
  /**
   * MES 盘点方案参数类型。
   *
   * @since 1.0.0
   */
  MES_WM_STOCK_TAKING_PLAN_PARAM_TYPE = 'mes_wm_stock_taking_plan_param_type',
  /**
   * MES 外协入库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_OUTSOURCE_RECPT_STATUS = 'mes_wm_outsource_recpt_status',
  /**
   * MES 领料出库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_PRODUCT_ISSUE_STATUS = 'mes_wm_product_issue_status',
  /**
   * MES 生产入库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_PRODUCT_PRODUCE_STATUS = 'mes_wm_product_produce_status',
  /**
   * MES 供应商退货单状态。
   *
   * @since 1.0.0
   */
  MES_WM_RETURN_VENDOR_STATUS = 'mes_wm_return_vendor_status',
  /**
   * MES 质量状态。
   *
   * @since 1.0.0
   */
  MES_WM_QUALITY_STATUS = 'mes_wm_quality_status',
  /**
   * MES 生产退料单状态。
   *
   * @since 1.0.0
   */
  MES_WM_RETURN_ISSUE_STATUS = 'mes_wm_return_issue_status',
  /**
   * MES 退料类型。
   *
   * @since 1.0.0
   */
  MES_WM_RETURN_ISSUE_TYPE = 'mes_wm_return_issue_type',
  /**
   * MES 成品入库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_PRODUCT_RECPT_STATUS = 'mes_wm_product_receipt_status',
  /**
   * MES 销售退货单状态。
   *
   * @since 1.0.0
   */
  MES_WM_RETURN_SALES_STATUS = 'mes_wm_return_sales_status',
  /**
   * MES 销售出库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_PRODUCT_SALES_STATUS = 'mes_wm_product_sales_status',
  /**
   * MES 发货通知单状态。
   *
   * @since 1.0.0
   */
  MES_WM_SALES_NOTICE_STATUS = 'mes_wm_sales_notice_status',
  /**
   * MES 杂项出库类型。
   *
   * @since 1.0.0
   */
  MES_WM_MISC_ISSUE_TYPE = 'mes_wm_misc_issue_type',
  /**
   * MES 杂项出库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_MISC_ISSUE_STATUS = 'mes_wm_misc_issue_status',
  /**
   * MES 杂项单类型。
   *
   * @since 1.0.0
   */
  MES_WM_MISC_RECEIPT_TYPE = 'mes_wm_misc_receipt_type',
  /**
   * MES 杂项入库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_MISC_RECEIPT_STATUS = 'mes_wm_misc_receipt_status',
  /**
   * MES 外协入库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_OUTSOURCE_RECEIPT_STATUS = 'mes_wm_outsource_receipt_status',
  /**
   * MES 外协出库单状态。
   *
   * @since 1.0.0
   */
  MES_WM_OUTSOURCE_ISSUE_STATUS = 'mes_wm_outsource_issue_status',
  /**
   * MES 编码规则分段类型。
   *
   * @since 1.0.0
   */
  MES_MD_AUTO_CODE_PART_TYPE = 'mes_md_auto_code_part_type',
  /**
   * MES 编码规则补齐方式。
   *
   * @since 1.0.0
   */
  MES_MD_AUTO_CODE_PADDED_METHOD = 'mes_md_auto_code_padded_method',
  /**
   * MES 编码规则循环方式。
   *
   * @since 1.0.0
   */
  MES_MD_AUTO_CODE_CYCLE_METHOD = 'mes_md_auto_code_cycle_method',
  /**
   * MES 条码格式。
   *
   * @since 1.0.0
   */
  MES_WM_BARCODE_FORMAT = 'mes_wm_barcode_format',
  /**
   * MES 条码业务类型。
   *
   * @since 1.0.0
   */
  MES_WM_BARCODE_BIZ_TYPE = 'mes_wm_barcode_biz_type',
  /**
   * MES 装箱单状态。
   *
   * @since 1.0.0
   */
  MES_WM_PACKAGE_STATUS = 'mes_wm_package_status',

  /**
   * ========== OA - 公文管理 ==========。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_SECRET_LEVEL = 'oa_official_doc_secret_level', // 公文密级
  /**
   * 紧急程度。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_URGENCY_LEVEL = 'oa_official_doc_urgency_level',
  /**
   * 公开类别。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_PUBLIC_CATEGORY = 'oa_official_doc_public_category',
  /**
   * 模板分隔线。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_SEPARATOR_TYPE = 'oa_official_doc_separator_type',
  /**
   * 收文办理状态。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_HANDLE_STATUS = 'oa_official_doc_handle_status',
  /**
   * 收文类型。
   *
   * @since 1.0.0
   */
  OA_OFFICIAL_DOC_RECEIVE_TYPE = 'oa_official_doc_receive_type',

  /**
   * ========== REPORT - 报表模块 ==========。
   *
   * @since 1.0.0
   */
  REPORT_AJ_DATA_SOURCE_TYPE = 'report_aj_data_source_type', // AJ 报表数据源类型
  /**
   * AJ 报表数据集类型。
   *
   * @since 1.0.0
   */
  REPORT_AJ_DATA_SET_TYPE = 'report_aj_data_set_type',
  /**
   * AJ 报表数据转换类型。
   *
   * @since 1.0.0
   */
  REPORT_AJ_DATA_SET_TRANSFORM_TYPE = 'report_aj_data_set_transform_type',
  /**
   * AJ 报表类型。
   *
   * @since 1.0.0
   */
  REPORT_AJ_REPORT_TYPE = 'report_aj_report_type',
  /**
   * AJ 报表分享有效期。
   *
   * @since 1.0.0
   */
  REPORT_AJ_SHARE_VALID_DAYS = 'report_aj_share_valid_days',

  /**
   * ========== IM - 即时通讯模块  ==========。
   *
   * @since 1.0.0
   */
  IM_CONTENT_TYPE = 'im_content_type', // IM 内容类型
  /**
   * IM 消息状态：0=正常 / 2=已撤回（私聊 / 群聊共用）
   *
   * @since 1.0.0
   */
  IM_MESSAGE_STATUS = 'im_message_status',
  /**
   * IM 消息回执状态：0=不需要 / 1=待完成 / 2=已完成。
   *
   * @since 1.0.0
   */
  IM_MESSAGE_RECEIPT_STATUS = 'im_message_receipt_status',
  /**
   * IM 好友状态。
   *
   * @since 1.0.0
   */
  IM_FRIEND_STATUS = 'im_friend_status',
  /**
   * IM 好友添加来源。
   *
   * @since 1.0.0
   */
  IM_FRIEND_ADD_SOURCE = 'im_friend_add_source',
  /**
   * IM 好友申请处理结果。
   *
   * @since 1.0.0
   */
  IM_FRIEND_REQUEST_HANDLE_RESULT = 'im_friend_request_handle_result',
  /**
   * IM 群状态。
   *
   * @since 1.0.0
   */
  IM_GROUP_STATUS = 'im_group_status',
  /**
   * IM 群成员角色。
   *
   * @since 1.0.0
   */
  IM_GROUP_MEMBER_ROLE = 'im_group_member_role',
  /**
   * IM 加群来源。
   *
   * @since 1.0.0
   */
  IM_GROUP_ADD_SOURCE = 'im_group_add_source',
  /**
   * IM 加群申请处理结果。
   *
   * @since 1.0.0
   */
  IM_GROUP_REQUEST_HANDLE_RESULT = 'im_group_request_handle_result',
  /**
   * IM 通话媒体类型：1=语音 / 2=视频。
   *
   * @since 1.0.0
   */
  IM_RTC_CALL_MEDIA_TYPE = 'im_rtc_call_media_type',
  /**
   * IM 通话会话类型：1=私聊 / 2=群聊。
   *
   * @since 1.0.0
   */
  IM_RTC_CALL_CONVERSATION_TYPE = 'im_rtc_call_conversation_type',
  /**
   * IM 通话状态：10=创建 / 20=进行中 / 30=已结束。
   *
   * @since 1.0.0
   */
  IM_RTC_CALL_STATUS = 'im_rtc_call_status',
  /**
   * IM 通话结束原因：1=通话结束 / 2=已拒绝 / 3=已取消 / 4=无人接听 / 5=对方正忙 / 9=通话异常。
   *
   * @since 1.0.0
   */
  IM_RTC_CALL_END_REASON = 'im_rtc_call_end_reason',
  /**
   * IM 通话参与角色：1=发起人 / 2=被邀请者 / 3=主动加入者。
   *
   * @since 1.0.0
   */
  IM_RTC_PARTICIPANT_ROLE = 'im_rtc_participant_role',
  /**
   * IM 通话参与状态：10=邀请中 / 20=已加入 / 30=已拒绝 / 40=未应答 / 50=已离开。
   *
   * @since 1.0.0
   */
  IM_RTC_PARTICIPANT_STATUS = 'im_rtc_participant_status',
  /**
   * IM 频道素材内容类型：1=富文本 / 2=外链。
   *
   * @since 1.0.0
   */
  IM_CHANNEL_MATERIAL_TYPE = 'im_channel_material_type'
}
