package com.ruoyi.workflow.message.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Bpm 消息的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum BpmMessageEnum {

    /**
     * 流程任务被审批通过时，发送给申请人。
     *
     * @since 1.0.0
     */
    PROCESS_INSTANCE_APPROVE("bpm_process_instance_approve"),
    /**
     * 流程任务被审批不通过时，发送给申请人。
     *
     * @since 1.0.0
     */
    PROCESS_INSTANCE_REJECT("bpm_process_instance_reject"),
    /**
     * 任务被分配时，发送给审批人。
     *
     * @since 1.0.0
     */
    TASK_ASSIGNED("bpm_task_assigned"),
    /**
     * 任务审批超时时，发送给审批人。
     *
     * @since 1.0.0
     */
    TASK_TIMEOUT("bpm_task_timeout");

    /**
     * 站内信模板的标识。
     * <p>
     * 关联 NotifyTemplateDO 的 code 属性
     *
     * @since 1.0.0
     */
    private final String templateCode;

}
