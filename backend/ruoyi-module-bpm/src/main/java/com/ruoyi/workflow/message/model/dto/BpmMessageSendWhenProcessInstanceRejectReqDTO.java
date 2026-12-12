package com.ruoyi.workflow.message.model.dto;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * BPM 发送流程实例被不通过 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class BpmMessageSendWhenProcessInstanceRejectReqDTO {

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
     * 发起人编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "发起人的用户编号")
    private Long startUserId;

    /**
     * 不通过理由。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "不通过理由不能为空")
    private String reason;

}
