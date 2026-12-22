/**
 * 工作流标准字典，与后端注册的类型编码一致。
 *
 * @since 1.0.0
 */
export const WORKFLOW_DICT = {
  /** 流程评论类型。 */
  BPM_COMMENT_TYPE: 'bpm_comment_type',
  /** 流程表单类型。 */
  BPM_MODEL_FORM_TYPE: 'bpm_model_form_type',
  /** BPM 流程模型类型。 */
  BPM_MODEL_TYPE: 'bpm_model_type',
  /** 流程实例状态。 */
  BPM_PROCESS_INSTANCE_STATUS: 'bpm_process_instance_status',
  /** BPM 监听器类型。 */
  BPM_PROCESS_LISTENER_TYPE: 'bpm_process_listener_type',
  /** BPM 监听器值类型。 */
  BPM_PROCESS_LISTENER_VALUE_TYPE: 'bpm_process_listener_value_type',
  /** 任务分配规则类型。 */
  BPM_TASK_CANDIDATE_STRATEGY: 'bpm_task_candidate_strategy',
  /** 流程任务状态。 */
  BPM_TASK_STATUS: 'bpm_task_status'
} as const
