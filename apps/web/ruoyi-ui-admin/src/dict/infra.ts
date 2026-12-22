/**
 * 基础设施标准字典，与后端注册的类型编码一致。
 *
 * @since 1.0.0
 */
export const INFRA_DICT = {
  /** API 异常处理状态。 */
  INFRA_API_ERROR_LOG_PROCESS_STATUS: 'infra_api_error_log_process_status',
  /** 布尔选项。 */
  INFRA_BOOLEAN_STRING: 'infra_boolean_string',
  /** 代码生成前端类型。 */
  INFRA_CODEGEN_FRONT_TYPE: 'infra_codegen_front_type',
  /** 代码生成场景。 */
  INFRA_CODEGEN_SCENE: 'infra_codegen_scene',
  /** 代码生成模板类型。 */
  INFRA_CODEGEN_TEMPLATE_TYPE: 'infra_codegen_template_type',
  /** 参数类型。 */
  INFRA_CONFIG_TYPE: 'infra_config_type',
  /** 文件存储器。 */
  INFRA_FILE_STORAGE: 'infra_file_storage',
  /** 定时任务日志状态。 */
  INFRA_JOB_LOG_STATUS: 'infra_job_log_status',
  /** 定时任务状态。 */
  INFRA_JOB_STATUS: 'infra_job_status',
  /** 操作类型。 */
  INFRA_OPERATE_TYPE: 'infra_operate_type'
} as const
