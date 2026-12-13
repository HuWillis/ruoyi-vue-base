package com.ruoyi.workflow.message.service;

import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenProcessInstanceApproveReqDTO;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenProcessInstanceRejectReqDTO;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenTaskTimeoutReqDTO;
import jakarta.validation.Valid;

/**
 * BPM 消息服务接口。
 * <p>
 * TODO 芋艿：未来支持消息的可配置；不同的流程，在什么场景下，需要发送什么消息，消息的内容是什么；（这个 todo 还是留着）
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmMessageService {

    /**
     * 发送流程实例被通过的消息。
     *
     * @param reqDTO 发送信息
     * @since 1.0.0
     */
    void sendMessageWhenProcessInstanceApprove(@Valid BpmMessageSendWhenProcessInstanceApproveReqDTO reqDTO);

    /**
     * 发送流程实例被不通过的消息。
     *
     * @param reqDTO 发送信息
     * @since 1.0.0
     */
    void sendMessageWhenProcessInstanceReject(@Valid BpmMessageSendWhenProcessInstanceRejectReqDTO reqDTO);

    /**
     * 发送任务被分配的消息。
     *
     * @param reqDTO 发送信息
     * @since 1.0.0
     */
    void sendMessageWhenTaskAssigned(@Valid BpmMessageSendWhenTaskCreatedReqDTO reqDTO);

    /**
     * 发送任务审批超时的消息。
     *
     * @param reqDTO 发送信息
     * @since 1.0.0
     */
    void sendMessageWhenTaskTimeout(@Valid BpmMessageSendWhenTaskTimeoutReqDTO reqDTO);

}
