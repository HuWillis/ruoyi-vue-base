package com.ruoyi.workflow.task.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceCopyService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.form.service.BpmFormService;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskSignDeleteReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskDelegateReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskRejectReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskTransferReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskReturnReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskApproveReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskSignCreateReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskCopyReqVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.model.enums.BpmUserTaskTimeoutHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignEmptyHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskApproveTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignStartUserHandlerTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmAttachmentTypeEnum;
import com.ruoyi.workflow.comment.model.enums.BpmCommentTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmReasonEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskSignTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.ruoyi.workflow.engine.enums.BpmnModelConstants;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.comment.service.BpmCommentService;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.message.service.BpmMessageService;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_DATA_NOT_EXISTS;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link BpmTaskUpdateServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskUpdateServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 任务服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskUpdateServiceImpl taskService;

    /** 任务节点关联的表单。 */
    @Mock
    private BpmFormService formService;
    /** 字典校验跨模块边界。 */
    @Mock
    private DictDataApi dictDataApi;

    /**
     * 操作 Flowable 运行时任务。
     *
     * @since 1.0.0
     */
    @Mock
    private TaskService flowableTaskService;
    /**
     * 任务信息。
     *
     * @since 1.0.0
     */
    @Mock
    private Task task;
    /**
     * 查询历史流程实例和任务记录。
     *
     * @since 1.0.0
     */
    @Mock
    private HistoryService historyService;
    /**
     * 查询和操作运行中的流程实例。
     *
     * @since 1.0.0
     */
    @Mock
    private RuntimeService runtimeService;
    /**
     * 模拟流程任务实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskQueryService taskQueryService;
    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 模拟流程实例变更服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceUpdateService processInstanceUpdateService;
    /**
     * 模拟流程定义接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessDefinitionService processDefinitionService;
    /**
     * 模拟流程抄送服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceCopyService processInstanceCopyService;
    /**
     * 模拟流程评论服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmCommentService commentService;
    /**
     * 模拟流程模型接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmModelService modelService;
    /**
     * 模拟BPM 消息服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmMessageService messageService;
    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserApi adminUserApi;
    /**
     * 模拟部门跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private DeptApi deptApi;
    /**
     * 流程实例。
     *
     * @since 1.0.0
     */
    @Mock
    private ProcessInstance processInstance;

    /**
     * 自身代理对象，用于验证 getSelf() 发起的自动审批、自动拒绝、转办。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskUpdateServiceImpl selfService;

    /**
     * Spring工具MockedStatic。
     *
     * @since 1.0.0
     */
    private MockedStatic<SpringUtil> springUtilMockedStatic;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        springUtilMockedStatic = mockStatic(SpringUtil.class);
        springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmTaskUpdateServiceImpl.class)).thenReturn(selfService);
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        springUtilMockedStatic.close();
    }

    // ========== Update 写入相关方法 ==========

    /**
     * 验证 approveTask 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_processInstanceNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");

        assertServiceException(() -> spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1")),
                PROCESS_INSTANCE_NOT_EXISTS);
    }

    /**
     * 验证 approveTask 在 signatureNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_signatureNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockApproveTask(spyService, BpmnModelConstants.SIGN_ENABLE);

        assertServiceException(() -> spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1")
                .setReason("同意")), TASK_SIGNATURE_NOT_EXISTS);
    }

    /**
     * 验证 approveTask 在 reasonRequire 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_reasonRequire() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockApproveTask(spyService, BpmnModelConstants.REASON_REQUIRE);

        assertServiceException(() -> spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1")),
                TASK_REASON_REQUIRE);
    }

    /**
     * 验证 approveTask 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_success() {
        // 准备参数：task1 开启签名，下一个节点 task2 为审批人自选；task1 曾被退回过
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        BpmnModel bpmnModel = mockApproveTaskSuccess(spyService, BpmTaskCandidateStrategyEnum.APPROVE_USER_SELECT,
                ImmutableMap.of("reason", "事假"));
        BpmnModelUtils.addExtensionElement(bpmnModel.getFlowElement("task1"), BpmnModelConstants.SIGN_ENABLE, "true");
        when(runtimeService.getVariable("process-instance-1",
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_NEED_SIMULATE_TASK_IDS))
                .thenReturn(new HashSet<>(ImmutableSet.of("task1", "task2")));
        String returnFlagKey = String.format(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_RETURN_FLAG, "task1");
        when(runtimeService.hasVariable("process-instance-1", returnFlagKey)).thenReturn(true);
        BpmTaskApproveReqVO reqVO = new BpmTaskApproveReqVO().setId("task-1").setReason("同意")
                .setSignPicUrl("https://www.iocoder.cn/sign.png")
                .setAttachments(ImmutableList.of("https://www.iocoder.cn/files/a.pdf"))
                .setVariables(Collections.singletonMap("day", 3))
                .setNextAssignees(ImmutableMap.of("task2", Collections.singletonList(2L)));

        spyService.approveTask(1L, reqVO);
        // 断言：任务状态、签名、评论、附件
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.APPROVE.getStatus());
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_VARIABLE_REASON, "同意");
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_SIGN_PIC_URL,
                "https://www.iocoder.cn/sign.png");
        verify(commentService).createComment("task-1", "process-instance-1", BpmCommentTypeEnum.APPROVE, "同意");
        verify(flowableTaskService).createAttachment(BpmAttachmentTypeEnum.TASK_ATTACHMENT.getType(), "task-1",
                "process-instance-1", "a.pdf", null, "https://www.iocoder.cn/files/a.pdf");
        // 断言：流程变量合并历史变量与前端变量，并记录下一个节点的审批人
        Map<String, Object> processVariables = captureProcessVariables();
        assertEquals("事假", processVariables.get("reason"));
        assertEquals(3, processVariables.get("day"));
        assertEquals(ImmutableMap.of("task2", Collections.singletonList(2L)), processVariables.get(
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_APPROVE_USER_SELECT_ASSIGNEES));
        // 断言：移除预测节点、清理退回标记，并完成任务
        verify(runtimeService).setVariable("process-instance-1",
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_NEED_SIMULATE_TASK_IDS, Collections.singleton("task2"));
        verify(runtimeService).removeVariable("process-instance-1", returnFlagKey);
        verify(flowableTaskService).complete("task-1", Collections.singletonMap("day", 3), true);
    }

    /**
     * 核对 approveTask 在 approveUserSelectNotConfig 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_approveUserSelectNotConfig() {
        // 准备参数：下一个节点 task2 为审批人自选，但未选择审批人
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockApproveTaskSuccess(spyService, BpmTaskCandidateStrategyEnum.APPROVE_USER_SELECT, Collections.emptyMap());

        assertServiceException(() -> spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1")
                .setReason("同意")), PROCESS_INSTANCE_APPROVE_USER_SELECT_ASSIGNEES_NOT_CONFIG, "二级审批");
        verify(flowableTaskService, never()).complete(anyString(), anyMap(), anyBoolean());
    }

    /**
     * 验证 approveTask 在 startUserSelectNotConfig 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_startUserSelectNotConfig() {
        // 准备参数：下一个节点 task2 为发起人自选，但发起时、审批时都未选择审批人
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockApproveTaskSuccess(spyService, BpmTaskCandidateStrategyEnum.START_USER_SELECT, Collections.emptyMap());

        assertServiceException(() -> spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1")
                .setReason("同意")), PROCESS_INSTANCE_START_USER_SELECT_ASSIGNEES_NOT_CONFIG, "二级审批");
    }

    /**
     * 核对 approveTask 在 startUserSelectAlreadyConfig 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveTask_startUserSelectAlreadyConfig() {
        // 准备参数：下一个节点 task2 为发起人自选，发起时已经选择审批人
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        Map<String, List<Long>> startUserSelectAssignees = ImmutableMap.of("task2", Collections.singletonList(2L));
        mockApproveTaskSuccess(spyService, BpmTaskCandidateStrategyEnum.START_USER_SELECT, ImmutableMap.of(
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES, startUserSelectAssignees));

        // 调用：审批时传入的审批人，不允许覆盖发起时选择的审批人
        spyService.approveTask(1L, new BpmTaskApproveReqVO().setId("task-1").setReason("同意")
                .setNextAssignees(ImmutableMap.of("task2", Collections.singletonList(3L))));
        assertEquals(startUserSelectAssignees, captureProcessVariables().get(
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES));
        verify(flowableTaskService).complete("task-1", Collections.emptyMap(), true);
        verify(runtimeService, never()).removeVariable(anyString(), anyString());
    }

    /**
     * 验证 moveTaskToEnd 在 noRunningTask 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testMoveTaskToEnd_noRunningTask() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(Collections.emptyList()).when(taskQueryService).getRunningTaskListByProcessInstanceId("process-instance-1", null, null);

        spyService.moveTaskToEnd("process-instance-1", "结束流程");
        verifyNoInteractions(runtimeService, modelService);
    }

    /**
     * 验证 rejectTask 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testRejectTask_processInstanceNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");

        assertServiceException(() -> spyService.rejectTask(1L, new BpmTaskRejectReqVO().setId("task-1")
                .setReason("不同意")), PROCESS_INSTANCE_NOT_EXISTS);
    }

    /**
     * 验证 returnTask 在 pending 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testReturnTask_pending() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.isSuspended()).thenReturn(true);

        assertServiceException(() -> spyService.returnTask(1L, new BpmTaskReturnReqVO().setId("task-1")
                .setTargetTaskDefinitionKey("task1").setReason("退回")), TASK_IS_PENDING);
    }

    /**
     * 验证 delegateTask 在 userNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDelegateTask_userNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getAssignee()).thenReturn("1");

        assertServiceException(() -> spyService.delegateTask(1L, new BpmTaskDelegateReqVO().setId("task-1")
                .setDelegateUserId(2L).setReason("委派")), TASK_DELEGATE_FAIL_USER_NOT_EXISTS);
    }

    /**
     * 验证 delegateTask 在 emptyAssignee_userNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDelegateTask_emptyAssignee_userNotExists() {
        // 准备参数：自动审批或审批人为空时，任务可能没有 assignee
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getAssignee()).thenReturn(null);

        // 调用，并断言：不应因 assignee 为空触发空指针
        assertServiceException(() -> spyService.delegateTask(1L, new BpmTaskDelegateReqVO().setId("task-1")
                .setDelegateUserId(2L).setReason("委派")), TASK_DELEGATE_FAIL_USER_NOT_EXISTS);
    }

    /**
     * 验证 transferTask 在 userRepeat 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testTransferTask_userRepeat() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getAssignee()).thenReturn("1");

        assertServiceException(() -> spyService.transferTask(1L, new BpmTaskTransferReqVO().setId("task-1")
                .setAssigneeUserId(1L).setReason("转办")), TASK_TRANSFER_FAIL_USER_REPEAT);
    }

    /**
     * 验证 transferTask 在 userNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testTransferTask_userNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getAssignee()).thenReturn("1");

        assertServiceException(() -> spyService.transferTask(1L, new BpmTaskTransferReqVO().setId("task-1")
                .setAssigneeUserId(2L).setReason("转办")), TASK_TRANSFER_FAIL_USER_NOT_EXISTS);
    }

    /**
     * 核对 transferTask 在 alreadyHasOwner 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testTransferTask_alreadyHasOwner() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getAssignee()).thenReturn("1");
        when(task.getOwner()).thenReturn("3");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(adminUserApi.getUser(2L)).thenReturn(new AdminUserRespDTO().setId(2L).setNickname("李四"));
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("张三"));

        spyService.transferTask(1L, new BpmTaskTransferReqVO().setId("task-1").setAssigneeUserId(2L).setReason("转办"));
        // 断言：已经存在 owner 时，不覆盖 owner
        verify(flowableTaskService, never()).setOwner(anyString(), anyString());
        verify(flowableTaskService).setAssignee("task-1", "2");
        verify(commentService).createComment(eq("task-1"), eq("process-instance-1"),
                eq(BpmCommentTypeEnum.TRANSFER), eq("张三"), eq("李四"), eq("转办"));
    }

    /**
     * 验证 createSignTask 在 userNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateSignTask_userNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        TaskEntityImpl taskEntity = buildTaskEntity("task-1", null);
        taskEntity.setProcessInstanceId("process-instance-1");
        taskEntity.setTaskDefinitionKey("task1");
        doReturn(taskEntity).when(taskQueryService).validateTask(1L, "task-1");
        TaskQuery taskQuery = mock(TaskQuery.class, RETURNS_SELF);
        when(flowableTaskService.createTaskQuery()).thenReturn(taskQuery);
        when(taskQuery.list()).thenReturn(Collections.emptyList());

        assertServiceException(() -> spyService.createSignTask(1L, new BpmTaskSignCreateReqVO().setId("task-1")
                        .setType(BpmTaskSignTypeEnum.BEFORE.getType()).setUserIds(Collections.singleton(2L)).setReason("加签")),
                TASK_SIGN_CREATE_USER_NOT_EXIST);
    }

    /**
     * 验证 createSignTask 在 typeNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateSignTask_typeNotExists() {
        assertServiceException(() -> taskService.createSignTask(1L, new BpmTaskSignCreateReqVO().setId("task-1")
                        .setType("unknown").setUserIds(Collections.singleton(2L)).setReason("加签")),
                TASK_SIGN_CREATE_TYPE_NOT_EXISTS, "unknown");
    }

    /**
     * 验证 deleteSignTask 在 parentNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSignTask_parentNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTaskExists("task-1");
        when(task.getParentTaskId()).thenReturn("parent-1");
        doReturn(null).when(taskQueryService).getTask("parent-1");

        assertServiceException(() -> spyService.deleteSignTask(1L, new BpmTaskSignDeleteReqVO().setId("task-1")
                .setReason("减签")), TASK_SIGN_DELETE_NO_PARENT);
    }

    /**
     * 验证 deleteSignTask 在 parentNotSign 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSignTask_parentNotSign() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).validateTaskExists("task-1");
        when(task.getParentTaskId()).thenReturn("parent-1");
        doReturn(buildTaskEntity("parent-1", null)).when(taskQueryService).getTask("parent-1");

        assertServiceException(() -> spyService.deleteSignTask(1L, new BpmTaskSignDeleteReqVO().setId("task-1")
                .setReason("减签")), TASK_SIGN_DELETE_NO_PARENT);
    }

    /**
     * 验证 copyTask 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCopyTask_success() {
        BpmTaskCopyReqVO reqVO = new BpmTaskCopyReqVO().setId("task-1").setCopyUserIds(Collections.singleton(2L)).setReason("抄送");

        taskService.copyTask(1L, reqVO);
        verify(processInstanceCopyService).createProcessInstanceCopy(Collections.singleton(2L), "抄送", "task-1");
    }

    /**
     * 验证 withdrawTask 在 processNotRunning 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testWithdrawTask_processNotRunning() {
        HistoricTaskInstance historicTask = mockWithdrawHistoricTask("task1");
        when(historicTask.getProcessInstanceId()).thenReturn("process-instance-1");

        assertServiceException(() -> taskService.withdrawTask(1L, "task-1"), TASK_WITHDRAW_FAIL_PROCESS_NOT_RUNNING);
    }

    /**
     * 验证 withdrawTask 在 noNextUserTask 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testWithdrawTask_noNextUserTask() {
        // 准备参数：task2 已经是最后一个审批节点
        HistoricTaskInstance historicTask = mockWithdrawHistoricTask("task2");
        when(historicTask.getProcessInstanceId()).thenReturn("process-instance-1");
        when(historicTask.getProcessDefinitionId()).thenReturn("definition-1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO().setAllowWithdrawTask(true));
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(buildTwoStepBpmnModel());

        assertServiceException(() -> taskService.withdrawTask(1L, "task-1"), TASK_WITHDRAW_FAIL_NEXT_TASK_NOT_ALLOW);
    }

    // ========== Event 事件相关方法 ==========

    /**
     * 核对 processTaskCreated 在 statusExists 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_statusExists() {
        when(task.getTaskLocalVariables()).thenReturn(ImmutableMap.of(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.RUNNING.getStatus()));

        taskService.processTaskCreated(task);
        verify(flowableTaskService, never()).setVariableLocal(any(), any(), any());
        verifyNoInteractions(processInstanceQueryService, processInstanceUpdateService);
    }

    /**
     * 核对 processTaskCreated 在 processInstanceNotExists 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_processInstanceNotExists() {
        mockTask("1");

        taskService.processTaskCreated(task);
        // 断言：状态更新为审批中，但不再处理后续逻辑
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.RUNNING.getStatus());
        verifyNoInteractions(processDefinitionService, modelService);
    }

    /**
     * 核对 processTaskCreated 在 processDefinitionNotExists 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_processDefinitionNotExists() {
        mockTask("1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");

        taskService.processTaskCreated(task);
        verify(processDefinitionService).getProcessDefinitionInfo("definition-1");
        verifyNoInteractions(modelService);
    }

    /**
     * 验证 processTaskCreated 在 userApproveHasAssignee 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_userApproveHasAssignee() {
        // 准备参数：人工审批且已有审批人，不自动处理
        mockProcessTaskCreated("1", ImmutableMap.of(BpmnModelConstants.USER_TASK_APPROVE_TYPE,
                BpmUserTaskApproveTypeEnum.USER.getType(), BpmnModelConstants.USER_TASK_ASSIGN_EMPTY_HANDLER_TYPE,
                BpmUserTaskAssignEmptyHandlerTypeEnum.APPROVE.getType()));

        executeWithSynchronization(() -> taskService.processTaskCreated(task),
                TransactionSynchronization.STATUS_COMMITTED);
        verifyNoInteractions(selfService);
    }

    /**
     * 验证 processTaskCreated 在 rolledBack 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_rolledBack() {
        mockProcessTaskCreated("1", ImmutableMap.of(BpmnModelConstants.USER_TASK_APPROVE_TYPE,
                BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType()));

        executeWithSynchronization(() -> taskService.processTaskCreated(task),
                TransactionSynchronization.STATUS_ROLLED_BACK);
        verifyNoInteractions(selfService);
    }

    /**
     * 核对 processTaskCreated 在 taskBeforeTrigger 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_taskBeforeTrigger() {
        // 准备参数：配置任务前置通知
        BpmModelMetaInfoVO.HttpRequestSetting setting = new BpmModelMetaInfoVO.HttpRequestSetting()
                .setUrl("http://127.0.0.1/task-before");
        mockProcessTaskCreated("1", ImmutableMap.of(BpmnModelConstants.USER_TASK_APPROVE_TYPE,
                BpmUserTaskApproveTypeEnum.USER.getType()),
                new BpmProcessDefinitionInfoDO().setTaskBeforeTriggerSetting(setting));

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            executeWithSynchronization(() -> taskService.processTaskCreated(task),
                    TransactionSynchronization.STATUS_COMMITTED);
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                    "http://127.0.0.1/task-before", null, null, true, null));
        }
        verifyNoInteractions(selfService);
    }

    /**
     * 验证 processTaskCreated 在 unknownStatusTaskNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_unknownStatusTaskNotExists() {
        // 准备参数：事务状态未知，且任务已经不存在（例如说，已被自动审批）
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockProcessTaskCreated("1", ImmutableMap.of(BpmnModelConstants.USER_TASK_APPROVE_TYPE,
                BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType()));
        doReturn(null).when(taskQueryService).getTask("task-1");

        executeWithSynchronization(() -> spyService.processTaskCreated(task),
                TransactionSynchronization.STATUS_UNKNOWN);
        verifyNoInteractions(selfService);
    }

    /**
     * 核对 processTaskCreated 在 unknownStatusTaskExists 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_unknownStatusTaskExists() {
        // 准备参数：事务状态未知，但任务仍然存在
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        mockProcessTaskCreated("1", ImmutableMap.of(BpmnModelConstants.USER_TASK_APPROVE_TYPE,
                BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType()));
        doReturn(task).when(taskQueryService).getTask("task-1");

        executeWithSynchronization(() -> spyService.processTaskCreated(task),
                TransactionSynchronization.STATUS_UNKNOWN);
        // 断言：仍然执行自动审批
        assertEquals(BpmReasonEnum.APPROVE_TYPE_AUTO_APPROVE.getReason(), captureApproveTaskInternal(null).getReason());
    }

    /**
     * 验证 processTaskCanceled 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCanceled_notExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(null).when(taskQueryService).getTask("task-1");

        spyService.processTaskCanceled("task-1");
        verify(flowableTaskService, never()).setVariableLocal(any(), any(), any());
    }

    /**
     * 核对 processTaskCanceled 在 endStatus 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCanceled_endStatus() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).getTask("task-1");
        when(task.getTaskLocalVariables()).thenReturn(ImmutableMap.of(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.APPROVE.getStatus()));

        spyService.processTaskCanceled("task-1");
        verify(flowableTaskService, never()).setVariableLocal(any(), any(), any());
    }

    /**
     * 验证 processTaskCanceled 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCanceled_success() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        doReturn(task).when(taskQueryService).getTask("task-1");
        when(task.getTaskLocalVariables()).thenReturn(ImmutableMap.of(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.RUNNING.getStatus()));

        spyService.processTaskCanceled("task-1");
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.CANCEL.getStatus());
        verify(flowableTaskService).setVariableLocal("task-1", BpmnVariableConstants.TASK_VARIABLE_REASON,
                BpmReasonEnum.CANCEL_BY_SYSTEM.getReason());
    }

    /**
     * 验证 processTaskAssigned 在 noAssignee 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_noAssignee() {
        when(task.getAssignee()).thenReturn(null);

        executeWithSynchronization(() -> taskService.processTaskAssigned(task),
                TransactionSynchronization.STATUS_COMMITTED);
        verifyNoInteractions(processInstanceQueryService, processInstanceUpdateService, messageService, selfService);
    }

    /**
     * 验证 processTaskAssigned 在 rolledBack 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_rolledBack() {
        executeWithSynchronization(() -> taskService.processTaskAssigned(task),
                TransactionSynchronization.STATUS_ROLLED_BACK);
        verifyNoInteractions(task, processInstanceQueryService, processInstanceUpdateService, messageService, selfService);
    }

    /**
     * 验证 processTaskAssigned 在 unknownStatusTaskNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_unknownStatusTaskNotExists() {
        // 准备参数：事务状态未知，且任务已经不存在
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        when(task.getId()).thenReturn("task-1");
        doReturn(null).when(taskQueryService).getTask("task-1");

        executeWithSynchronization(() -> spyService.processTaskAssigned(task),
                TransactionSynchronization.STATUS_UNKNOWN);
        verifyNoInteractions(processInstanceQueryService, processInstanceUpdateService, messageService, selfService);
    }

    /**
     * 验证 processTaskAssigned 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_processInstanceNotExists() {
        when(task.getAssignee()).thenReturn("1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");

        executeWithSynchronization(() -> taskService.processTaskAssigned(task),
                TransactionSynchronization.STATUS_COMMITTED);
        verifyNoInteractions(processDefinitionService, messageService, selfService);
    }

    /**
     * 核对 processTaskAssigned 在 startUserSkipWhenReturn 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_startUserSkipWhenReturn() {
        // 准备参数：退回到该节点时，不自动跳过，而是发送通知
        mockProcessTaskAssigned("task2", "1", null);
        when(processInstance.getStartUserId()).thenReturn("1");
        when(processInstance.getProcessInstanceId()).thenReturn("process-instance-1");
        when(runtimeService.getVariable("process-instance-1",
                String.format(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_RETURN_FLAG, "task2"), Boolean.class))
                .thenReturn(true);
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(buildBpmnModel("task2",
                ImmutableMap.of(BpmnModelConstants.USER_TASK_ASSIGN_START_USER_HANDLER_TYPE,
                        BpmUserTaskAssignStartUserHandlerTypeEnum.SKIP.getType())));
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("张三"));

        executeWithSynchronization(() -> taskService.processTaskAssigned(task),
                TransactionSynchronization.STATUS_COMMITTED);
        verifyNoInteractions(selfService);
        verify(messageService).sendMessageWhenTaskAssigned(any(BpmMessageSendWhenTaskCreatedReqDTO.class));
    }

    /**
     * 验证 processTaskCompleted 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCompleted_processInstanceNotExists() {
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");

        taskService.processTaskCompleted(task);
        verifyNoInteractions(processDefinitionService);
    }

    /**
     * 核对 processTaskCompleted 在 noTriggerSetting 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCompleted_noTriggerSetting() {
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO());

        taskService.processTaskCompleted(task);
        verify(processDefinitionService).getProcessDefinitionInfo("definition-1");
    }

    /**
     * 核对 processTaskCompleted 在 taskAfterTrigger 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCompleted_taskAfterTrigger() {
        // 准备参数：配置任务后置通知
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        BpmModelMetaInfoVO.HttpRequestSetting setting = new BpmModelMetaInfoVO.HttpRequestSetting()
                .setUrl("http://127.0.0.1/task-after");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO().setTaskAfterTriggerSetting(setting));

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            taskService.processTaskCompleted(task);
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                    "http://127.0.0.1/task-after", null, null, true, null));
        }
    }

    /**
     * 验证 processTaskTimeout 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskTimeout_processInstanceNotExists() {
        taskService.processTaskTimeout("process-instance-1", "task1",
                BpmUserTaskTimeoutHandlerTypeEnum.REMINDER.getType());
        verifyNoInteractions(flowableTaskService, messageService);
    }

    /**
     * 验证 processTaskTimeout 在 taskNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskTimeout_taskNotExists() {
        BpmTaskUpdateServiceImpl spyService = spy(taskService);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        doReturn(Collections.emptyList()).when(taskQueryService).getRunningTaskListByProcessInstanceId("process-instance-1", true, "task1");

        spyService.processTaskTimeout("process-instance-1", "task1",
                BpmUserTaskTimeoutHandlerTypeEnum.REMINDER.getType());
        verifyNoInteractions(messageService);
    }

    // ========== 私有方法 ==========

    /**
     * 构建任务实体。
     *
     * @param id 编号
     * @param parentTaskId 父级任务编号
     * @return 任务实体
     * @since 1.0.0
     */
    private static TaskEntityImpl buildTaskEntity(String id, String parentTaskId) {
        TaskEntityImpl taskEntity = new TaskEntityImpl();
        taskEntity.setId(id);
        taskEntity.setParentTaskId(parentTaskId);
        return taskEntity;
    }

    /**
     * 构建 task1 -> task2 的两级审批流程模型。
     *
     * @return task1 -> task2 的两级审批流程模型
     * @since 1.0.0
     */
    private static BpmnModel buildTwoStepBpmnModel() {
        return BpmnModelUtils.getBpmnModel(ResourceUtil.readBytes("bpmn/two-step-approve.bpmn20.xml"));
    }

    /**
     * 构建只有一个 UserTask 的流程模型。
     *
     * @param userTaskId 用户任务编号
     * @param extensions 按键组织的映射数据
     * @return 只有一个 UserTask 的流程模型
     * @since 1.0.0
     */
    private static BpmnModel buildBpmnModel(String userTaskId, Map<String, Integer> extensions) {
        UserTask userTask = new UserTask();
        userTask.setId(userTaskId);
        extensions.forEach((name, value) -> BpmnModelUtils.addExtensionElement(userTask, name, value));
        Process process = new Process();
        process.setId("process");
        process.addFlowElement(userTask);
        BpmnModel bpmnModel = new BpmnModel();
        bpmnModel.addProcess(process);
        return bpmnModel;
    }

    /**
     * 模拟审批任务。
     *
     * @param spyService 流程任务实例【写】Service 实现类
     * @param extensionName 扩展名称
     * @since 1.0.0
     */
    private void mockApproveTask(BpmTaskUpdateServiceImpl spyService, String extensionName) {
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(task.getProcessDefinitionId()).thenReturn("definition-1");
        when(task.getTaskDefinitionKey()).thenReturn("task1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        BpmnModel bpmnModel = buildTwoStepBpmnModel();
        BpmnModelUtils.addExtensionElement(bpmnModel.getFlowElement("task1"), extensionName, "true");
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(bpmnModel);
    }

    /**
     * 模拟审批 task1：下一个节点 task2 使用指定的审批人策略。
     *
     * @param spyService 流程任务实例【写】Service 实现类
     * @param task2Strategy BPM 任务的候选人策略枚举
     * @param processVariables 流程变量
     * @return 按当前测试场景配置的 BpmnModel 模拟对象
     * @since 1.0.0
     */
    private BpmnModel mockApproveTaskSuccess(BpmTaskUpdateServiceImpl spyService, BpmTaskCandidateStrategyEnum task2Strategy,
                                             Map<String, Object> processVariables) {
        doReturn(task).when(taskQueryService).validateTask(1L, "task-1");
        when(task.getId()).thenReturn("task-1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(task.getProcessDefinitionId()).thenReturn("definition-1");
        when(task.getTaskDefinitionKey()).thenReturn("task1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessVariables()).thenReturn(processVariables);
        BpmnModel bpmnModel = buildTwoStepBpmnModel();
        FlowElement task2 = bpmnModel.getFlowElement("task2");
        task2.getExtensionElements().remove(BpmnModelConstants.USER_TASK_CANDIDATE_STRATEGY);
        BpmnModelUtils.addExtensionElement(task2, BpmnModelConstants.USER_TASK_CANDIDATE_STRATEGY,
                task2Strategy.getStrategy());
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(bpmnModel);
        return bpmnModel;
    }

    /**
     * 捕获流程变量。
     *
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> captureProcessVariables() {
        ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);
        verify(runtimeService).setVariables(eq("process-instance-1"), variablesCaptor.capture());
        return variablesCaptor.getValue();
    }

    /**
     * 模拟撤回操作涉及的历史任务。
     *
     * @param taskDefinitionKey 任务节点标识
     * @return 按当前测试场景配置的 HistoricTaskInstance 模拟对象
     * @since 1.0.0
     */
    private HistoricTaskInstance mockWithdrawHistoricTask(String taskDefinitionKey) {
        HistoricTaskInstanceQuery historicTaskQuery = mockHistoricTaskQuery();
        HistoricTaskInstance historicTask = mock(HistoricTaskInstance.class);
        lenient().when(historicTask.getTaskDefinitionKey()).thenReturn(taskDefinitionKey);
        when(historicTaskQuery.singleResult()).thenReturn(historicTask);
        return historicTask;
    }

    /**
     * 模拟历史任务查询。
     *
     * @return 按当前测试场景配置的 HistoricTaskInstanceQuery 模拟对象
     * @since 1.0.0
     */
    private HistoricTaskInstanceQuery mockHistoricTaskQuery() {
        HistoricTaskInstanceQuery historicTaskQuery = mock(HistoricTaskInstanceQuery.class, RETURNS_SELF);
        when(historyService.createHistoricTaskInstanceQuery()).thenReturn(historicTaskQuery);
        return historicTaskQuery;
    }

    /**
     * 模拟任务信息。
     *
     * @param assignee 任务办理人
     * @since 1.0.0
     */
    private void mockTask(String assignee) {
        when(task.getId()).thenReturn("task-1");
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(task.getTaskLocalVariables()).thenReturn(new HashMap<>());
        lenient().when(task.getAssignee()).thenReturn(assignee);
    }

    /**
     * 模拟任务创建事件。
     *
     * @param assignee 任务办理人
     * @param extensions 按键组织的映射数据
     * @since 1.0.0
     */
    private void mockProcessTaskCreated(String assignee, Map<String, Integer> extensions) {
        mockProcessTaskCreated(assignee, extensions, new BpmProcessDefinitionInfoDO());
    }

    /**
     * 模拟任务创建事件。
     *
     * @param assignee 任务办理人
     * @param extensions 按键组织的映射数据
     * @param processDefinitionInfo BPM 流程定义的扩展信息
     * @since 1.0.0
     */
    private void mockProcessTaskCreated(String assignee, Map<String, Integer> extensions,
                                        BpmProcessDefinitionInfoDO processDefinitionInfo) {
        mockTask(assignee);
        when(task.getTaskDefinitionKey()).thenReturn("task1");
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(processDefinitionInfo);
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(buildBpmnModel("task1", extensions));
    }

    /**
     * 模拟任务分配事件。
     *
     * @param taskDefinitionKey 任务节点标识
     * @param assignee 任务办理人
     * @param autoApprovalType 自动去重类型
     * @since 1.0.0
     */
    private void mockProcessTaskAssigned(String taskDefinitionKey, String assignee, Integer autoApprovalType) {
        when(task.getId()).thenReturn("task-1");
        when(task.getAssignee()).thenReturn(assignee);
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(task.getProcessDefinitionId()).thenReturn("definition-1");
        lenient().when(task.getTaskDefinitionKey()).thenReturn(taskDefinitionKey);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        lenient().when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO().setAutoApprovalType(autoApprovalType));
    }

    /**
     * 在事务同步上下文中执行，并模拟事务完成回调。
     *
     * @param runnable 待执行任务
     * @param transactionStatus 当前事务状态
     * @since 1.0.0
     */
    private static void executeWithSynchronization(Runnable runnable, int transactionStatus) {
        TransactionSynchronizationManager.initSynchronization();
        try {
            runnable.run();
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(synchronization -> synchronization.afterCompletion(transactionStatus));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    /**
     * 捕获内部审批调用的参数。
     *
     * @param userId 用户编号
     * @return 管理端通过流程任务的
     * @since 1.0.0
     */
    private BpmTaskApproveReqVO captureApproveTaskInternal(Long userId) {
        ArgumentCaptor<BpmTaskApproveReqVO> reqVOCaptor = ArgumentCaptor.forClass(BpmTaskApproveReqVO.class);
        verify(selfService).approveTaskInternal(eq(userId), reqVOCaptor.capture());
        return reqVOCaptor.getValue();
    }

    /**
     * 审批节点独立绑定的表单也要使用服务端定义校验，不能只检查发起表单。
     *
     * @since 1.0.0
     */
    @Test
    public void rejectInvalidTaskFormOption() {
        BpmTaskUpdateServiceImpl service = spy(taskService);
        mockApproveTaskSuccess(service, BpmTaskCandidateStrategyEnum.START_USER_SELECT, Collections.emptyMap());
        when(task.getFormKey()).thenReturn("23");
        String rule = "{\"type\":\"DictSelect\",\"key\":\"region\",\"dictType\":\"region\"}";
        when(formService.getForm(23L)).thenReturn(new BpmFormDO().setFields(Collections.singletonList(rule)));
        doThrow(new ServiceException(DICT_DATA_NOT_EXISTS)).when(dictDataApi)
                .validateDictDataList(eq("region"), argThat(values -> values.contains("old")));
        BpmTaskApproveReqVO request = new BpmTaskApproveReqVO().setId(task.getId()).setReason("同意")
                .setVariables(Collections.singletonMap("region", "old"));
        assertServiceException(() -> service.approveTask(1L, request), DICT_DATA_NOT_EXISTS);
        verify(flowableTaskService, never()).complete(anyString(), anyMap(), anyBoolean());
    }

    /**
     * 主表单同名输入框的值不能充当独立节点已保存的字典值。
     *
     * @since 1.0.0
     */
    @Test
    void rejectInvalidFirstSubmissionWithMatchingProcessVariable() {
        BpmTaskUpdateServiceImpl service = spy(taskService);
        mockApproveTaskSuccess(service, BpmTaskCandidateStrategyEnum.APPROVE_USER_SELECT,
                Collections.singletonMap("region", "old"));
        when(task.getFormKey()).thenReturn("23");
        String rule = "{\"type\":\"DictSelect\",\"field\":\"region\",\"props\":{\"dictType\":\"region\"}}";
        when(formService.getForm(23L)).thenReturn(new BpmFormDO().setFields(Collections.singletonList(rule)));
        doThrow(new ServiceException(DICT_DATA_NOT_EXISTS)).when(dictDataApi)
                .validateDictDataList(eq("region"), argThat(values -> values.contains("old")));
        BpmTaskApproveReqVO request = new BpmTaskApproveReqVO().setId(task.getId()).setReason("同意")
                .setVariables(Collections.singletonMap("region", "old"))
                .setNextAssignees(Collections.singletonMap("task2", Collections.singletonList(2L)));
        assertServiceException(() -> service.approveTask(1L, request), DICT_DATA_NOT_EXISTS);
        verify(flowableTaskService, never()).complete(anyString(), anyMap(), anyBoolean());
    }

    /**
     * 节点自身保存的历史值不变时，允许完成审批。
     *
     * @since 1.0.0
     */
    @Test
    void retainExistingTaskFormValue() {
        BpmTaskUpdateServiceImpl service = spy(taskService);
        mockApproveTaskSuccess(service, BpmTaskCandidateStrategyEnum.APPROVE_USER_SELECT, Collections.emptyMap());
        when(task.getFormKey()).thenReturn("23");
        when(task.getTaskLocalVariables()).thenReturn(Collections.singletonMap("region", "old"));
        String rule = "{\"type\":\"DictSelect\",\"field\":\"region\",\"props\":{\"dictType\":\"region\"}}";
        when(formService.getForm(23L)).thenReturn(new BpmFormDO().setFields(Collections.singletonList(rule)));
        BpmTaskApproveReqVO request = new BpmTaskApproveReqVO().setId(task.getId()).setReason("同意")
                .setVariables(Collections.singletonMap("region", "old"))
                .setNextAssignees(Collections.singletonMap("task2", Collections.singletonList(2L)));
        service.approveTask(1L, request);
        verify(dictDataApi, never()).validateDictDataList(anyString(), any());
        verify(flowableTaskService).complete("task-1", Collections.singletonMap("region", "old"), true);
    }
}
