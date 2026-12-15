package com.ruoyi.workflow.instance.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.ruoyi.workflow.task.service.BpmTaskUpdateService;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.instance.api.event.BpmProcessInstanceStatusEvent;
import com.ruoyi.workflow.instance.api.dto.BpmProcessInstanceCreateReqDTO;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.instance.model.vo.BpmApprovalDetailRespVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCancelReqVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCreateReqVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.instance.cache.BpmProcessIdRedisDAO;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.instance.model.enums.BpmProcessInstanceStatusEnum;
import com.ruoyi.workflow.task.model.enums.BpmReasonEnum;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.engine.event.BpmProcessInstanceEventPublisher;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.message.service.BpmMessageService;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenProcessInstanceApproveReqDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ExecutionQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link BpmProcessInstanceUpdateServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmProcessInstanceUpdateServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 流程实例服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmProcessInstanceUpdateServiceImpl processInstanceService;

    /**
     * 查询和操作运行中的流程实例。
     *
     * @since 1.0.0
     */
    @Mock
    private RuntimeService runtimeService;
    /**
     * 模拟流程定义接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessDefinitionService processDefinitionService;
    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 模拟流程任务实例变更服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskUpdateService taskUpdateService;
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
     * 发布流程实例状态变更的事件发布器。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceEventPublisher processInstanceEventPublisher;
    /**
     * 流程编号的Redis读写操作。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessIdRedisDAO processIdRedisDAO;
    /**
     * 流程实例。
     *
     * @since 1.0.0
     */
    @Mock
    private ProcessInstance processInstance;
    /**
     * 流程定义。
     *
     * @since 1.0.0
     */
    @Mock
    private ProcessDefinition processDefinition;

    // ========== createProcessInstance 相关 ==========

    /**
     * 验证 createProcessInstance 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_success() {
        // 准备参数：动态表单必填字段已填写，开启流程编号规则、标题设置，并配置发起人自选审批人
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        BpmModelMetaInfoVO.ProcessIdRule processIdRule = new BpmModelMetaInfoVO.ProcessIdRule().setEnable(true)
                .setPrefix("QJ");
        mockCreateProcessInstance(buildProcessDefinitionInfo()
                .setFormType(BpmModelFormTypeEnum.NORMAL.getType())
                .setFormFields(ImmutableList.of(buildFormField("day", "请假天数", Collections.singletonList("required"))))
                .setProcessIdRule(processIdRule)
                .setTitleSetting(new BpmModelMetaInfoVO.TitleSetting().setEnable(true)
                        .setTitle("{" + BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID + "}的"
                                + "{" + BpmnVariableConstants.PROCESS_DEFINITION_NAME + "}，请假{day}天")));
        mockApprovalDetail(buildActivityNode("task1", "一级审批", BpmTaskCandidateStrategyEnum.USER),
                buildActivityNode("task2", "二级审批", BpmTaskCandidateStrategyEnum.START_USER_SELECT));
        when(adminUserApi.getUserMap(Collections.singletonList(2L))).thenReturn(ImmutableMap.of(2L, new AdminUserRespDTO().setId(2L)));
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("张三"));
        when(processIdRedisDAO.generate(processIdRule)).thenReturn("QJ-001");
        ProcessInstanceBuilder processInstanceBuilder = mockProcessInstanceBuilder();
        Map<String, List<Long>> startUserSelectAssignees = ImmutableMap.of("task2", Collections.singletonList(2L));
        BpmProcessInstanceCreateReqVO reqVO = new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")
                .setVariables(new HashMap<>(Collections.singletonMap("day", 3)))
                .setStartUserSelectAssignees(startUserSelectAssignees);

        String processInstanceId = spyService.createProcessInstance(1L, reqVO);
        assertEquals("process-instance-1", processInstanceId);
        verify(processInstanceBuilder).processDefinitionId("definition-1");
        verify(processInstanceBuilder).businessKey(null);
        verify(processInstanceBuilder).predefineProcessInstanceId("QJ-001");
        verify(processInstanceBuilder).name("张三的请假，请假3天");
        Map<String, Object> variables = captureVariables(processInstanceBuilder);
        assertEquals(3, variables.get("day"));
        assertEquals(1L, variables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID));
        assertEquals(BpmProcessInstanceStatusEnum.RUNNING.getStatus(),
                variables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS));
        assertEquals(true, variables.get(BpmnVariableConstants.PROCESS_INSTANCE_SKIP_EXPRESSION_ENABLED));
        assertEquals(startUserSelectAssignees,
                variables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES));
    }

    /**
     * 验证 createProcessInstance 在 dto 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_dto() {
        // 准备参数：未开启流程编号规则、标题设置
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        when(processDefinitionService.getActiveProcessDefinition("leave")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        when(processDefinition.getName()).thenReturn("请假");
        BpmProcessDefinitionInfoDO processDefinitionInfo = buildProcessDefinitionInfo();
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(processDefinitionInfo);
        when(processDefinitionService.canUserStartProcessDefinition(processDefinitionInfo, 1L)).thenReturn(true);
        mockApprovalDetail();
        ProcessInstanceBuilder processInstanceBuilder = mockProcessInstanceBuilder();
        // 发起时，需要设置 Flowable 的认证用户，作为流程发起人
        List<String> authenticatedUserIds = new ArrayList<>();
        when(processInstanceBuilder.start()).thenAnswer(invocation -> {
            authenticatedUserIds.add(Authentication.getAuthenticatedUserId());
            return processInstance;
        });

        String processInstanceId = spyService.createProcessInstance(1L, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey("leave").setBusinessKey("business-1"));
        assertEquals("process-instance-1", processInstanceId);
        assertEquals(Collections.singletonList("1"), authenticatedUserIds);
        assertNull(Authentication.getAuthenticatedUserId());
        verify(processInstanceBuilder).businessKey("business-1");
        verify(processInstanceBuilder).name("请假");
        verify(processInstanceBuilder, never()).predefineProcessInstanceId(anyString());
        Map<String, Object> variables = captureVariables(processInstanceBuilder);
        assertEquals(1L, variables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID));
        assertFalse(variables.containsKey(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES));
        verifyNoInteractions(processIdRedisDAO);
    }

    /**
     * 验证 createProcessInstance 在 definitionNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_definitionNotExists() {
        BpmProcessInstanceCreateReqVO reqVO = new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1");

        assertServiceException(() -> processInstanceService.createProcessInstance(1L, reqVO),
                PROCESS_DEFINITION_NOT_EXISTS);
        verifyNoInteractions(runtimeService);
    }

    /**
     * 验证 createProcessInstance 在异常分支抛出 RuntimeException。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_dtoDefinitionNotExists() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> processInstanceService
                .createProcessInstance(1L, new BpmProcessInstanceCreateReqDTO().setProcessDefinitionKey("leave")));
        // 断言：ServiceException 被 FlowableUtils 包装，由全局异常处理器解包；认证用户需要被清理
        ServiceException serviceException = assertInstanceOf(ServiceException.class, exception.getCause());
        assertEquals(PROCESS_DEFINITION_NOT_EXISTS.getCode(), serviceException.getCode());
        assertNull(Authentication.getAuthenticatedUserId());
    }

    /**
     * 验证 createProcessInstance 在 definitionSuspended 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_definitionSuspended() {
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        when(processDefinition.isSuspended()).thenReturn(true);

        assertServiceException(() -> processInstanceService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")), PROCESS_DEFINITION_IS_SUSPENDED);
    }

    /**
     * 验证 createProcessInstance 在 definitionInfoNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_definitionInfoNotExists() {
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");

        assertServiceException(() -> processInstanceService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")), PROCESS_DEFINITION_NOT_EXISTS);
    }

    /**
     * 验证 createProcessInstance 在 userCannotStart 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_userCannotStart() {
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(buildProcessDefinitionInfo());

        assertServiceException(() -> processInstanceService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")),
                PROCESS_INSTANCE_START_USER_CAN_START);
        verifyNoInteractions(runtimeService);
    }

    /**
     * 验证 createProcessInstance 在 formFieldRequired 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_formFieldRequired() {
        // 准备参数：必填标记为数组 ["required"]，字段未填写
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(buildProcessDefinitionInfo()
                .setFormType(BpmModelFormTypeEnum.NORMAL.getType())
                .setFormFields(ImmutableList.of(buildFormField("day", "请假天数", Collections.singletonList("required")))));

        assertServiceException(() -> processInstanceService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")),
                PROCESS_INSTANCE_START_FORM_FIELD_REQUIRED, "请假天数");
        verifyNoInteractions(runtimeService);
    }

    /**
     * 验证 createProcessInstance 在 formFieldRequiredBlank 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_formFieldRequiredBlank() {
        // 准备参数：字段标识为 key，必填标记为对象 {"required": true}，字段值为空白字符串
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        String formField = JsonUtils.toJsonString(ImmutableMap.of("key", "reason", "validate", Collections.singletonMap("required", true)));
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(buildProcessDefinitionInfo()
                .setFormType(BpmModelFormTypeEnum.NORMAL.getType()).setFormFields(Collections.singletonList(formField)));

        // 调用，并断言异常：没有 title 时，使用字段标识提示
        assertServiceException(() -> processInstanceService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")
                        .setVariables(new HashMap<>(Collections.singletonMap("reason", " ")))),
                PROCESS_INSTANCE_START_FORM_FIELD_REQUIRED, "reason");
    }

    /**
     * 验证 createProcessInstance 在 startUserSelectAssigneesNotConfig 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_startUserSelectAssigneesNotConfig() {
        // 准备参数：预测到发起人自选节点，但未选择审批人
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        mockCreateProcessInstance(buildProcessDefinitionInfo());
        mockApprovalDetail(buildActivityNode("task2", "二级审批", BpmTaskCandidateStrategyEnum.START_USER_SELECT));

        assertServiceException(() -> spyService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")),
                PROCESS_INSTANCE_START_USER_SELECT_ASSIGNEES_NOT_CONFIG, "二级审批");
        verifyNoInteractions(runtimeService);
    }

    /**
     * 验证 createProcessInstance 在 startUserSelectAssigneesNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstance_startUserSelectAssigneesNotExists() {
        // 准备参数：选择的审批人不存在
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        mockCreateProcessInstance(buildProcessDefinitionInfo());
        mockApprovalDetail(buildActivityNode("task2", "二级审批", BpmTaskCandidateStrategyEnum.START_USER_SELECT));
        when(adminUserApi.getUserMap(Collections.singletonList(2L))).thenReturn(Collections.emptyMap());

        assertServiceException(() -> spyService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqVO().setProcessDefinitionId("definition-1")
                        .setStartUserSelectAssignees(ImmutableMap.of("task2", Collections.singletonList(2L)))),
                PROCESS_INSTANCE_START_USER_SELECT_ASSIGNEES_NOT_EXISTS, "二级审批", 2L);
    }

    // ========== cancelProcessInstance 相关 ==========

    /**
     * 验证 cancelProcessInstanceByAdmin 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCancelProcessInstanceByAdmin_notExists() {
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(null);

        assertServiceException(() -> spyService.cancelProcessInstanceByAdmin(1L, buildCancelReq()),
                PROCESS_INSTANCE_CANCEL_FAIL_NOT_EXISTS);
    }

    /**
     * 验证 cancelProcessInstanceByStartUser 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCancelProcessInstanceByStartUser_notExists() {
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(null);
        BpmProcessInstanceCancelReqVO reqVO = buildCancelReq();

        assertServiceException(() -> spyService.cancelProcessInstanceByStartUser(1L, reqVO),
                PROCESS_INSTANCE_CANCEL_FAIL_NOT_EXISTS);
    }

    /**
     * 验证 cancelProcessInstanceByStartUser 在 notAllow 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCancelProcessInstanceByStartUser_notAllow() {
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getStartUserId()).thenReturn("1");
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO().setAllowCancelRunningProcess(false));
        BpmProcessInstanceCancelReqVO reqVO = buildCancelReq();

        assertServiceException(() -> spyService.cancelProcessInstanceByStartUser(1L, reqVO),
                PROCESS_INSTANCE_CANCEL_FAIL_NOT_ALLOW);
    }

    // ========== Event 事件相关方法 ==========

    /**
     * 核对 processProcessInstanceCompleted 在 approve 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessProcessInstanceCompleted_approve() {
        // 准备参数：流程结束时仍为审批中，说明审批通过；配置了流程后置通知
        mockCompletedProcessInstance(BpmProcessInstanceStatusEnum.RUNNING.getStatus(), null);
        BpmModelMetaInfoVO.HttpRequestSetting setting = new BpmModelMetaInfoVO.HttpRequestSetting()
                .setUrl("http://127.0.0.1/after");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1"))
                .thenReturn(new BpmProcessDefinitionInfoDO().setProcessAfterTriggerSetting(setting));

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            processInstanceService.processProcessInstanceCompleted(processInstance);
            // 断言：后置通知
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                    "http://127.0.0.1/after", null, null, true, null));
        }
        // 断言：状态更新为审批通过
        verify(runtimeService).setVariable("process-instance-1", BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS,
                BpmProcessInstanceStatusEnum.APPROVE.getStatus());
        // 断言：审批通过消息
        ArgumentCaptor<BpmMessageSendWhenProcessInstanceApproveReqDTO> messageCaptor =
                ArgumentCaptor.forClass(BpmMessageSendWhenProcessInstanceApproveReqDTO.class);
        verify(messageService).sendMessageWhenProcessInstanceApprove(messageCaptor.capture());
        assertEquals("process-instance-1", messageCaptor.getValue().getProcessInstanceId());
        assertEquals("请假流程", messageCaptor.getValue().getProcessInstanceName());
        assertEquals(1L, messageCaptor.getValue().getStartUserId());
        // 断言：状态事件
        BpmProcessInstanceStatusEvent event = captureStatusEvent();
        assertEquals("process-instance-1", event.getId());
        assertEquals(BpmProcessInstanceStatusEnum.APPROVE.getStatus(), event.getStatus());
        assertEquals("leave", event.getProcessDefinitionKey());
        assertEquals("business-1", event.getBusinessKey());
    }

    /**
     * 核对 processProcessInstanceCompleted 在 childRejectRolledBack 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessProcessInstanceCompleted_childRejectRolledBack() {
        BpmProcessInstanceUpdateServiceImpl spyService = spy(processInstanceService);
        ProcessInstance parentProcessInstance = mockChildRejectProcessInstance();

        // 调用：事务回滚
        executeWithSynchronization(() -> spyService.processProcessInstanceCompleted(processInstance),
                TransactionSynchronization.STATUS_ROLLED_BACK);
        // 断言：回滚时，不结束父流程
        verify(spyService).updateProcessInstanceReject(parentProcessInstance,
                BpmReasonEnum.REJECT_CHILD_PROCESS.getReason());
        verifyNoInteractions(taskUpdateService);
    }

    /**
     * 验证 processProcessInstanceCreated 在 definitionNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessProcessInstanceCreated_definitionNotExists() {
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");

        executeWithSynchronization(() -> processInstanceService.processProcessInstanceCreated(processInstance),
                TransactionSynchronization.STATUS_COMMITTED);
        verifyNoInteractions(runtimeService, adminUserApi);
    }

    /**
     * 核对 processProcessInstanceCreated 在 titleAndBeforeTrigger 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessProcessInstanceCreated_titleAndBeforeTrigger() {
        // 准备参数：开启标题设置，并配置流程前置通知
        BpmModelMetaInfoVO.HttpRequestSetting setting = new BpmModelMetaInfoVO.HttpRequestSetting()
                .setUrl("http://127.0.0.1/before");
        mockCreatedProcessInstance(buildProcessDefinitionInfo()
                .setTitleSetting(new BpmModelMetaInfoVO.TitleSetting().setEnable(true)
                        .setTitle("{" + BpmnVariableConstants.PROCESS_DEFINITION_NAME + "}-{day}天"))
                .setProcessBeforeTriggerSetting(setting));
        when(processInstance.getName()).thenReturn("请假");

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            executeWithSynchronization(() -> processInstanceService.processProcessInstanceCreated(processInstance),
                    TransactionSynchronization.STATUS_COMMITTED);
            verify(runtimeService).setProcessInstanceName("process-instance-1", "请假-3天");
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                    "http://127.0.0.1/before", null, null, true, null));
        }
    }

    /**
     * 核对 processProcessInstanceCreated 在 nameNotChanged 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessProcessInstanceCreated_nameNotChanged() {
        // 准备参数：未开启标题设置，名称与流程定义一致
        mockCreatedProcessInstance(buildProcessDefinitionInfo());
        when(processInstance.getName()).thenReturn("请假");

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            executeWithSynchronization(() -> processInstanceService.processProcessInstanceCreated(processInstance),
                    TransactionSynchronization.STATUS_COMMITTED);
            // 断言：名称未变化时，不更新；未配置前置通知时，不发起请求
            verify(runtimeService, never()).setProcessInstanceName(anyString(), anyString());
            httpRequestUtilsMockedStatic.verifyNoInteractions();
        }
    }

    // ========== 私有方法 ==========

    /**
     * 构建取消请求。
     *
     * @return 取消请求
     * @since 1.0.0
     */
    private static BpmProcessInstanceCancelReqVO buildCancelReq() {
        return new BpmProcessInstanceCancelReqVO().setId("process-instance-1").setReason("撤销申请");
    }

    /**
     * 构建流程定义信息。
     *
     * @return 流程定义信息
     * @since 1.0.0
     */
    private static BpmProcessDefinitionInfoDO buildProcessDefinitionInfo() {
        return new BpmProcessDefinitionInfoDO().setProcessDefinitionId("definition-1");
    }

    /**
     * 构建表单字段。
     *
     * @param field 字段
     * @param title 标题
     * @param validate 校验
     * @return 表单字段
     * @since 1.0.0
     */
    private static String buildFormField(String field, String title, Object validate) {
        return JsonUtils.toJsonString(ImmutableMap.of("field", field, "title", title, "validate", validate));
    }

    /**
     * 构建活动节点。
     *
     * @param id 编号
     * @param name 名称
     * @param strategy 处理策略
     * @return 活动节点
     * @since 1.0.0
     */
    private static BpmApprovalDetailRespVO.ActivityNode buildActivityNode(String id, String name,
                                                                         BpmTaskCandidateStrategyEnum strategy) {
        return new BpmApprovalDetailRespVO.ActivityNode().setId(id).setName(name)
                .setCandidateStrategy(strategy.getStrategy());
    }

    /**
     * 模拟创建流程实例。
     *
     * @param processDefinitionInfo BPM 流程定义的扩展信息
     * @since 1.0.0
     */
    private void mockCreateProcessInstance(BpmProcessDefinitionInfoDO processDefinitionInfo) {
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getId()).thenReturn("definition-1");
        lenient().when(processDefinition.getName()).thenReturn(" 请假 ");
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(processDefinitionInfo);
        when(processDefinitionService.canUserStartProcessDefinition(processDefinitionInfo, 1L)).thenReturn(true);
    }

    /**
     * 模拟发起流程时的审批节点预测结果。
     *
     * @param activityNodes 管理端审批详情
     * @since 1.0.0
     */
    private void mockApprovalDetail(BpmApprovalDetailRespVO.ActivityNode... activityNodes) {
        when(processInstanceQueryService.getApprovalDetail(eq(1L), any()))
                .thenReturn(new BpmApprovalDetailRespVO().setActivityNodes(new ArrayList<>(ImmutableList.copyOf(activityNodes))));
    }

    /**
     * 模拟流程实例构建器。
     *
     * @return 按当前测试场景配置的 ProcessInstanceBuilder 模拟对象
     * @since 1.0.0
     */
    private ProcessInstanceBuilder mockProcessInstanceBuilder() {
        ProcessInstanceBuilder processInstanceBuilder = mock(ProcessInstanceBuilder.class, RETURNS_SELF);
        when(runtimeService.createProcessInstanceBuilder()).thenReturn(processInstanceBuilder);
        lenient().when(processInstanceBuilder.start()).thenReturn(processInstance);
        when(processInstance.getId()).thenReturn("process-instance-1");
        return processInstanceBuilder;
    }

    /**
     * 捕获流程变量。
     *
     * @param processInstanceBuilder 流程实例构建器
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> captureVariables(ProcessInstanceBuilder processInstanceBuilder) {
        ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);
        verify(processInstanceBuilder).variables(variablesCaptor.capture());
        return variablesCaptor.getValue();
    }

    /**
     * 模拟已完成的流程实例。
     *
     * @param status 状态
     * @param reason 原因
     * @since 1.0.0
     */
    private void mockCompletedProcessInstance(Integer status, String reason) {
        Map<String, Object> variables = new HashMap<>();
        variables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS, status);
        variables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_REASON, reason);
        when(processInstance.getProcessVariables()).thenReturn(variables);
        lenient().when(processInstance.getId()).thenReturn("process-instance-1");
        lenient().when(processInstance.getName()).thenReturn("请假流程");
        lenient().when(processInstance.getStartUserId()).thenReturn("1");
        lenient().when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        lenient().when(processInstance.getProcessDefinitionKey()).thenReturn("leave");
        lenient().when(processInstance.getBusinessKey()).thenReturn("business-1");
    }

    /**
     * 模拟子级驳回流程实例。
     *
     * @return 流程实例
     * @since 1.0.0
     */
    private ProcessInstance mockChildRejectProcessInstance() {
        mockCompletedProcessInstance(BpmProcessInstanceStatusEnum.REJECT.getStatus(), "不同意");
        when(processInstance.getSuperExecutionId()).thenReturn("super-execution-1");
        ExecutionQuery executionQuery = mock(ExecutionQuery.class, RETURNS_SELF);
        when(runtimeService.createExecutionQuery()).thenReturn(executionQuery);
        Execution execution = mock(Execution.class);
        when(execution.getProcessInstanceId()).thenReturn("parent-process-instance-1");
        when(executionQuery.singleResult()).thenReturn(execution);
        ProcessInstance parentProcessInstance = mock(ProcessInstance.class);
        lenient().when(parentProcessInstance.getId()).thenReturn("parent-process-instance-1");
        when(parentProcessInstance.getProcessInstanceId()).thenReturn("parent-process-instance-1");
        when(processInstanceQueryService.getProcessInstance("parent-process-instance-1")).thenReturn(parentProcessInstance);
        return parentProcessInstance;
    }

    /**
     * 模拟刚创建的流程实例。
     *
     * @param processDefinitionInfo BPM 流程定义的扩展信息
     * @since 1.0.0
     */
    private void mockCreatedProcessInstance(BpmProcessDefinitionInfoDO processDefinitionInfo) {
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        lenient().when(processInstance.getProcessInstanceId()).thenReturn("process-instance-1");
        when(processInstance.getStartUserId()).thenReturn("1");
        lenient().when(processInstance.getProcessVariables()).thenReturn(Collections.singletonMap("day", 3));
        when(processDefinitionService.getProcessDefinitionInfo("definition-1")).thenReturn(processDefinitionInfo);
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getName()).thenReturn("请假");
        lenient().when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("张三"));
    }

    /**
     * 捕获状态事件。
     *
     * @return 流程实例的状态（结果）发生变化的 Event
     * @since 1.0.0
     */
    private BpmProcessInstanceStatusEvent captureStatusEvent() {
        ArgumentCaptor<BpmProcessInstanceStatusEvent> eventCaptor =
                ArgumentCaptor.forClass(BpmProcessInstanceStatusEvent.class);
        verify(processInstanceEventPublisher).sendProcessInstanceResultEvent(eventCaptor.capture());
        return eventCaptor.getValue();
    }

    /**
     * 在事务同步上下文中执行，并模拟事务提交（或回滚）回调。
     *
     * @param runnable 待执行任务
     * @param transactionStatus 当前事务状态
     * @since 1.0.0
     */
    private static void executeWithSynchronization(Runnable runnable, int transactionStatus) {
        TransactionSynchronizationManager.initSynchronization();
        try {
            runnable.run();
            List<TransactionSynchronization> synchronizations = TransactionSynchronizationManager.getSynchronizations();
            if (transactionStatus == TransactionSynchronization.STATUS_COMMITTED) {
                synchronizations.forEach(TransactionSynchronization::afterCommit);
            }
            synchronizations.forEach(synchronization -> synchronization.afterCompletion(transactionStatus));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

}
