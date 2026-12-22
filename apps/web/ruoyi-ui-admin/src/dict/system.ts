/**
 * 系统管理及公共标准字典，与后端注册的类型编码一致。
 *
 * @since 1.0.0
 */
export const SYSTEM_DICT = {
  /** 系统状态。 */
  COMMON_STATUS: 'common_status',
  /** 数据范围。 */
  SYSTEM_DATA_SCOPE: 'system_data_scope',
  /** 登录结果。 */
  SYSTEM_LOGIN_RESULT: 'system_login_result',
  /** 登录日志的类型。 */
  SYSTEM_LOGIN_TYPE: 'system_login_type',
  /** 邮件发送状态。 */
  SYSTEM_MAIL_SEND_STATUS: 'system_mail_send_status',
  /** 菜单类型。 */
  SYSTEM_MENU_TYPE: 'system_menu_type',
  /** 通知类型。 */
  SYSTEM_NOTICE_TYPE: 'system_notice_type',
  /** 站内信模板类型。 */
  SYSTEM_NOTIFY_TEMPLATE_TYPE: 'system_notify_template_type',
  /** OAuth 2.0 授权类型。 */
  SYSTEM_OAUTH2_GRANT_TYPE: 'system_oauth2_grant_type',
  /** 角色类型。 */
  SYSTEM_ROLE_TYPE: 'system_role_type',
  /** 短信渠道编码。 */
  SYSTEM_SMS_CHANNEL_CODE: 'system_sms_channel_code',
  /** 短信接收状态。 */
  SYSTEM_SMS_RECEIVE_STATUS: 'system_sms_receive_status',
  /** 短信发送状态。 */
  SYSTEM_SMS_SEND_STATUS: 'system_sms_send_status',
  /** 短信模板类型。 */
  SYSTEM_SMS_TEMPLATE_TYPE: 'system_sms_template_type',
  /** 社交类型。 */
  SYSTEM_SOCIAL_TYPE: 'system_social_type',
  /** 用户性别。 */
  SYSTEM_USER_SEX: 'system_user_sex',
  /** 用户类型。 */
  USER_TYPE: 'user_type'
} as const
