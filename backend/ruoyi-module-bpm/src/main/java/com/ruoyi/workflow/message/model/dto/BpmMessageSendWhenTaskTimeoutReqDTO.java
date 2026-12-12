package com.ruoyi.workflow.message.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * BPM 发送任务审批超时 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class BpmMessageSendWhenTaskTimeoutReqDTO {

    /**
     * 流程实例的编号。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "流程实例的编号不能为空")
    private String processInstanceId;
    /**
     * 流程实例的名字。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "流程实例的名字不能为空")
    private String processInstanceName;

    /**
     * 流程任务的编号。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "流程任务的编号不能为空")
    private String taskId;
    /**
     * 流程任务的名字。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "流程任务的名字不能为空")
    private String taskName;

    /**
     * 审批人的用户编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "审批人的用户编号不能为空")
    private Long assigneeUserId;

}
