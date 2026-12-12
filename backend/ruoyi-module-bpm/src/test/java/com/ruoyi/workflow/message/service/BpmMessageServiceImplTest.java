package com.ruoyi.workflow.message.service;

import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenProcessInstanceRejectReqDTO;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import com.ruoyi.system.notify.api.NotifyMessageSendApi;
import com.ruoyi.system.notify.api.dto.NotifySendSingleToUserReqDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证 BpmMessageServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class BpmMessageServiceImplTest {

    /**
     * 服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmMessageServiceImpl service;
    /**
     * 模拟站内信发送跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private NotifyMessageSendApi notifyMessageSendApi;
    /**
     * 接口路径前缀和控制器匹配规则。
     *
     * @since 1.0.0
     */
    @Spy
    private WebProperties webProperties = new WebProperties();

    /**
     * 设置测试使用的界面选项。
     *
     * @since 1.0.0
     */
    @BeforeEach
    void configureUi() {
        webProperties.setAdminUi(new WebProperties.Ui().setUrl("http://localhost:15173"));
    }

    /**
     * 核对 sendMessageWhenTaskAssigned 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    void assignedTaskNotifiesAssigneeWithoutSmsCredentials() {
        service.sendMessageWhenTaskAssigned(new BpmMessageSendWhenTaskCreatedReqDTO()
                .setProcessInstanceId("process-1").setProcessInstanceName("采购审批")
                .setTaskId("task-1").setTaskName("主管审批")
                .setStartUserId(10L).setStartUserNickname("发起人").setAssigneeUserId(20L));

        ArgumentCaptor<NotifySendSingleToUserReqDTO> message = ArgumentCaptor.forClass(NotifySendSingleToUserReqDTO.class);
        verify(notifyMessageSendApi).sendSingleMessageToAdmin(message.capture());
        assertEquals(20L, message.getValue().getUserId());
        assertEquals("bpm_task_assigned", message.getValue().getTemplateCode());
        assertEquals("主管审批", message.getValue().getTemplateParams().get("taskName"));
        assertEquals("发起人", message.getValue().getTemplateParams().get("startUserNickname"));
        assertEquals("http://localhost:15173/bpm/process-instance/detail?id=process-1",
                message.getValue().getTemplateParams().get("detailUrl"));
    }

    /**
     * 核对 sendMessageWhenProcessInstanceReject 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    void rejectionNotifiesInitiatorWithReason() {
        service.sendMessageWhenProcessInstanceReject(new BpmMessageSendWhenProcessInstanceRejectReqDTO()
                .setProcessInstanceId("process-2").setProcessInstanceName("采购审批")
                .setStartUserId(10L).setReason("请补充材料"));

        ArgumentCaptor<NotifySendSingleToUserReqDTO> message = ArgumentCaptor.forClass(NotifySendSingleToUserReqDTO.class);
        verify(notifyMessageSendApi).sendSingleMessageToAdmin(message.capture());
        assertEquals(10L, message.getValue().getUserId());
        assertEquals("bpm_process_instance_reject", message.getValue().getTemplateCode());
        assertEquals("请补充材料", message.getValue().getTemplateParams().get("reason"));
    }

    /**
     * 验证 sendSingleMessageToAdmin 在异常分支抛出 IllegalStateException。
     *
     * @since 1.0.0
     */
    @Test
    void notificationFailureIsNotReportedAsSuccess() {
        IllegalStateException failure = new IllegalStateException("notification persistence failed");
        when(notifyMessageSendApi.sendSingleMessageToAdmin(any())).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () ->
                service.sendMessageWhenProcessInstanceReject(new BpmMessageSendWhenProcessInstanceRejectReqDTO()
                        .setProcessInstanceId("process-3").setProcessInstanceName("审批")
                        .setStartUserId(10L).setReason("拒绝"))));
    }
}
