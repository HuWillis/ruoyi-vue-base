package com.ruoyi.module.bpm.service.message;

import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.module.bpm.service.message.dto.BpmMessageSendWhenProcessInstanceRejectReqDTO;
import com.ruoyi.module.bpm.service.message.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import com.ruoyi.module.system.api.notify.NotifyMessageSendApi;
import com.ruoyi.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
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

@ExtendWith(MockitoExtension.class)
class BpmMessageServiceImplTest {

    @InjectMocks
    private BpmMessageServiceImpl service;
    @Mock
    private NotifyMessageSendApi notifyMessageSendApi;
    @Spy
    private WebProperties webProperties = new WebProperties();

    @BeforeEach
    void configureUi() {
        webProperties.setAdminUi(new WebProperties.Ui().setUrl("http://localhost:15173"));
    }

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
