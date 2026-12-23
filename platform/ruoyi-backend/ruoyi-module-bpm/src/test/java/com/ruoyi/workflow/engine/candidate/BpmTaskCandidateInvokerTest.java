package com.ruoyi.workflow.engine.candidate;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignStartUserHandlerTypeEnum;
import com.ruoyi.workflow.engine.candidate.strategy.other.BpmTaskCandidateAssignEmptyStrategy;
import com.ruoyi.workflow.engine.candidate.strategy.user.BpmTaskCandidateUserStrategy;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.ruoyi.workflow.engine.enums.BpmnModelConstants;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.workflow.engine.candidate.strategy.user.BpmTaskCandidateStartUserStrategy;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.ExtensionElement;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Spy;
import org.mockito.internal.util.collections.Sets;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static org.flowable.bpmn.constants.BpmnXMLConstants.FLOWABLE_EXTENSIONS_NAMESPACE;
import static org.flowable.bpmn.constants.BpmnXMLConstants.FLOWABLE_EXTENSIONS_PREFIX;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * {@link BpmTaskCandidateInvoker} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateInvokerTest extends BaseMockitoUnitTest {

    /**
     * 根据节点配置选择候选人计算策略。
     *
     * @since 1.0.0
     */
    private BpmTaskCandidateInvoker taskCandidateInvoker;

    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserApi adminUserApi;

    /** 当前租户的字典接口。 */
    @Mock
    private DictDataApi dictDataApi;
    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 用户策略。
     *
     * @since 1.0.0
     */
    @Spy
    private BpmTaskCandidateStrategy userStrategy;

    /**
     * 空值策略。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskCandidateAssignEmptyStrategy emptyStrategy;

    /**
     * 策略列表。
     *
     * @since 1.0.0
     */
    @Spy
    private List<BpmTaskCandidateStrategy> strategyList;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        userStrategy = new BpmTaskCandidateUserStrategy(); // 创建 strategy 实例
        when(emptyStrategy.getStrategy()).thenReturn(BpmTaskCandidateStrategyEnum.ASSIGN_EMPTY);
        strategyList = ListUtil.of(userStrategy, emptyStrategy, new BpmTaskCandidateStartUserStrategy());
        taskCandidateInvoker = new BpmTaskCandidateInvoker(strategyList, adminUserApi, dictDataApi);
    }

    /** 发布使用真实 BPMN 的策略编码，租户停用后拒绝发布，空人兜底也不能直接选用。 */
    @Test
    void validatePublishedStrategies() {
        String xml = cn.hutool.core.io.resource.ResourceUtil.readUtf8Str("bpmn/simple-approve.bpmn20.xml");
        byte[] bytes = xml.getBytes(StandardCharsets.UTF_8);
        taskCandidateInvoker.validateBpmnConfig(bytes);
        verify(dictDataApi).validateDictDataList("bpm_task_candidate_strategy", Collections.singleton("36"));
        doThrow(new ServiceException(400, "策略已停用")).when(dictDataApi)
                .validateDictDataList("bpm_task_candidate_strategy", Collections.singleton("36"));
        assertThrows(ServiceException.class, () -> taskCandidateInvoker.validateBpmnConfig(bytes));
        byte[] internal = xml.replace(">36<", ">1<").getBytes(StandardCharsets.UTF_8);
        assertThrows(ServiceException.class, () -> taskCandidateInvoker.validateBpmnConfig(internal));
    }

    /**
     * 子流程内只配置了停用策略时，也必须在部署前失败。
     *
     * @since 1.0.0
     */
    @Test
    void rejectDisabledStrategyInSubprocess() {
        String xml = cn.hutool.core.io.resource.ResourceUtil.readUtf8Str("bpmn/simple-approve.bpmn20.xml")
                .replace("<startEvent", "<subProcess id=\"child\"><startEvent")
                .replace("</process>", "</subProcess></process>");
        doThrow(new ServiceException(400, "策略已停用")).when(dictDataApi)
                .validateDictDataList("bpm_task_candidate_strategy", Collections.singleton("36"));
        ServiceException failure = assertThrows(ServiceException.class,
                () -> taskCandidateInvoker.validateBpmnConfig(xml.getBytes(StandardCharsets.UTF_8)));
        assertEquals("策略已停用", failure.getMessage());
    }

    /**
     * 抄送节点与人工审批复用策略校验，不要求普通服务任务配置候选人。
     *
     * @since 1.0.0
     */
    @Test
    void validateCopyTaskOnlyForCopyDelegate() {
        String xml = cn.hutool.core.io.resource.ResourceUtil.readUtf8Str("bpmn/simple-approve.bpmn20.xml")
                .replace("userTask", "serviceTask")
                .replace("flowable:assignee=\"${startUserId}\"", "flowable:delegateExpression=\"${bpmCopyTaskDelegate}\"");
        taskCandidateInvoker.validateBpmnConfig(xml.getBytes(StandardCharsets.UTF_8));
        verify(dictDataApi).validateDictDataList("bpm_task_candidate_strategy", Collections.singleton("36"));
        for (String code : Arrays.asList("999", "1", "30")) { // 未注册、内部策略、缺少指定用户
            String invalid = xml.replace(">36<", ">" + code + "<");
            assertThrows(ServiceException.class,
                    () -> taskCandidateInvoker.validateBpmnConfig(invalid.getBytes(StandardCharsets.UTF_8)));
        }
        String otherTask = xml.replace("bpmCopyTaskDelegate", "otherDelegate").replace(">36<", ">999<");
        taskCandidateInvoker.validateBpmnConfig(otherTask.getBytes(StandardCharsets.UTF_8));
        verifyNoMoreInteractions(dictDataApi);
    }

    /**
     * 场景：成功计算到候选人，但是移除了发起人的用户。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByTask_some() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            String param = "1,2";
            DelegateExecution execution = mock(DelegateExecution.class);
            // mock 方法（DelegateExecution）
            UserTask userTask = mock(UserTask.class);
            String processInstanceId = randomString();
            when(execution.getProcessInstanceId()).thenReturn(processInstanceId);
            when(execution.getCurrentFlowElement()).thenReturn(userTask);
            when(userTask.getAttributeValue(eq(BpmnModelConstants.NAMESPACE), eq(BpmnModelConstants.USER_TASK_CANDIDATE_STRATEGY)))
                    .thenReturn(BpmTaskCandidateStrategyEnum.USER.getStrategy().toString());
            when(userTask.getAttributeValue(eq(BpmnModelConstants.NAMESPACE), eq(BpmnModelConstants.USER_TASK_CANDIDATE_PARAM)))
                    .thenReturn(param);
            // mock 方法（adminUserApi）
            AdminUserRespDTO user1 = randomPojo(AdminUserRespDTO.class, o -> o.setId(1L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            AdminUserRespDTO user2 = randomPojo(AdminUserRespDTO.class, o -> o.setId(2L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            Map<Long, AdminUserRespDTO> userMap = MapUtil.builder(user1.getId(), user1)
                    .put(user2.getId(), user2).build();
            when(adminUserApi.getUserMap(eq(asSet(1L, 2L)))).thenReturn(userMap);
            // mock 移除发起人的用户
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmProcessInstanceQueryService.class))
                    .thenReturn(processInstanceQueryService);
            ProcessInstance processInstance = mock(ProcessInstance.class);
            when(processInstanceQueryService.getProcessInstance(eq(processInstanceId))).thenReturn(processInstance);
            when(processInstance.getStartUserId()).thenReturn("1");
            mockFlowElementExtensionElement(userTask, BpmnModelConstants.USER_TASK_ASSIGN_START_USER_HANDLER_TYPE,
                    String.valueOf(BpmUserTaskAssignStartUserHandlerTypeEnum.SKIP.getType()));

            Set<Long> results = taskCandidateInvoker.calculateUsersByTask(execution);
            assertEquals(asSet(2L), results);
        }
    }

    /**
     * 场景：没有计算到候选人，但是被禁用移除，最终通过 empty 进行分配。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByTask_none() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            String param = "1,2";
            DelegateExecution execution = mock(DelegateExecution.class);
            // mock 方法（DelegateExecution）
            UserTask userTask = mock(UserTask.class);
            String processInstanceId = randomString();
            when(execution.getProcessInstanceId()).thenReturn(processInstanceId);
            when(execution.getCurrentFlowElement()).thenReturn(userTask);
            when(userTask.getAttributeValue(eq(BpmnModelConstants.NAMESPACE), eq(BpmnModelConstants.USER_TASK_CANDIDATE_STRATEGY)))
                    .thenReturn(BpmTaskCandidateStrategyEnum.USER.getStrategy().toString());
            when(userTask.getAttributeValue(eq(BpmnModelConstants.NAMESPACE), eq(BpmnModelConstants.USER_TASK_CANDIDATE_PARAM)))
                    .thenReturn(param);
            // mock 方法（adminUserApi）
            AdminUserRespDTO user1 = randomPojo(AdminUserRespDTO.class, o -> o.setId(1L)
                    .setStatus(CommonStatusEnum.DISABLE.getStatus()));
            AdminUserRespDTO user2 = randomPojo(AdminUserRespDTO.class, o -> o.setId(2L)
                    .setStatus(CommonStatusEnum.DISABLE.getStatus()));
            Map<Long, AdminUserRespDTO> userMap = MapUtil.builder(user1.getId(), user1)
                    .put(user2.getId(), user2).build();
            when(adminUserApi.getUserMap(eq(asSet(1L, 2L)))).thenReturn(userMap);
            // mock 方法（empty）
            when(emptyStrategy.calculateUsersByTask(same(execution), same(param)))
                    .thenReturn(Sets.newSet(2L));
            // mock 移除发起人的用户
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmProcessInstanceQueryService.class))
                    .thenReturn(processInstanceQueryService);
            ProcessInstance processInstance = mock(ProcessInstance.class);
            when(processInstanceQueryService.getProcessInstance(eq(processInstanceId))).thenReturn(processInstance);
            when(processInstance.getStartUserId()).thenReturn("1");

            Set<Long> results = taskCandidateInvoker.calculateUsersByTask(execution);
            assertEquals(asSet(2L), results);
        }
    }

    /**
     * 场景：没有计算到候选人，但是被禁用移除，最终通过 empty 进行分配。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByActivity_some() {
        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class)) {
            String param = "1,2";
            BpmnModel bpmnModel = mock(BpmnModel.class);
            String activityId = randomString();
            Long startUserId = 1L;
            String processDefinitionId = randomString();
            Map<String, Object> processVariables = new HashMap<>();
            // mock 方法（DelegateExecution）
            UserTask userTask = mock(UserTask.class);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseCandidateStrategy(same(userTask)))
                    .thenReturn(BpmTaskCandidateStrategyEnum.USER.getStrategy());
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseCandidateParam(same(userTask)))
                    .thenReturn(param);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.getFlowElementById(same(bpmnModel), eq(activityId))).thenReturn(userTask);
            // mock 方法（adminUserApi）
            AdminUserRespDTO user1 = randomPojo(AdminUserRespDTO.class, o -> o.setId(1L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            AdminUserRespDTO user2 = randomPojo(AdminUserRespDTO.class, o -> o.setId(2L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            Map<Long, AdminUserRespDTO> userMap = MapUtil.builder(user1.getId(), user1)
                    .put(user2.getId(), user2).build();
            when(adminUserApi.getUserMap(eq(asSet(1L, 2L)))).thenReturn(userMap);
            // mock 移除发起人的用户
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseAssignStartUserHandlerType(same(userTask)))
                    .thenReturn(BpmUserTaskAssignStartUserHandlerTypeEnum.SKIP.getType());

            Set<Long> results = taskCandidateInvoker.calculateUsersByActivity(bpmnModel, activityId,
                    startUserId, processDefinitionId, processVariables);
            assertEquals(asSet(2L), results);
        }
    }

    /**
     * 场景：成功计算到候选人，但是移除了发起人的用户。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByActivity_none() {
        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class)) {
            String param = "1,2";
            BpmnModel bpmnModel = mock(BpmnModel.class);
            String activityId = randomString();
            Long startUserId = 1L;
            String processDefinitionId = randomString();
            Map<String, Object> processVariables = new HashMap<>();
            // mock 方法（DelegateExecution）
            UserTask userTask = mock(UserTask.class);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseCandidateStrategy(same(userTask)))
                    .thenReturn(BpmTaskCandidateStrategyEnum.USER.getStrategy());
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseCandidateParam(same(userTask)))
                    .thenReturn(param);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.getFlowElementById(same(bpmnModel), eq(activityId))).thenReturn(userTask);
            // mock 方法（adminUserApi）
            AdminUserRespDTO user1 = randomPojo(AdminUserRespDTO.class, o -> o.setId(1L)
                    .setStatus(CommonStatusEnum.DISABLE.getStatus()));
            AdminUserRespDTO user2 = randomPojo(AdminUserRespDTO.class, o -> o.setId(2L)
                    .setStatus(CommonStatusEnum.DISABLE.getStatus()));
            Map<Long, AdminUserRespDTO> userMap = MapUtil.builder(user1.getId(), user1)
                    .put(user2.getId(), user2).build();
            when(adminUserApi.getUserMap(eq(asSet(1L, 2L)))).thenReturn(userMap);
            // mock 方法（empty）
            when(emptyStrategy.calculateUsersByActivity(same(bpmnModel), eq(activityId),
                            eq(param), same(startUserId), same(processDefinitionId), same(processVariables)))
                    .thenReturn(Sets.newSet(2L));

            Set<Long> results = taskCandidateInvoker.calculateUsersByActivity(bpmnModel, activityId,
                    startUserId, processDefinitionId, processVariables);
            assertEquals(asSet(2L), results);
        }
    }

    /**
     * 模拟连线元素扩展元素。
     *
     * @param element 当前元素
     * @param name 名称
     * @param value 值
     * @since 1.0.0
     */
    private static void mockFlowElementExtensionElement(FlowElement element, String name, String value) {
        if (value == null) {
            return;
        }
        ExtensionElement extensionElement = new ExtensionElement();
        extensionElement.setNamespace(FLOWABLE_EXTENSIONS_NAMESPACE);
        extensionElement.setNamespacePrefix(FLOWABLE_EXTENSIONS_PREFIX);
        extensionElement.setElementText(value);
        extensionElement.setName(name);
        // mock
        Map<String, List<ExtensionElement>> extensionElements = element.getExtensionElements();
        if (extensionElements == null) {
            extensionElements = new LinkedHashMap<>();
        }
        extensionElements.put(name, Collections.singletonList(extensionElement));
        when(element.getExtensionElements()).thenReturn(extensionElements);
    }

    /**
     * 核对 removeDisableUsers 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveDisableUsers() {
        // 准备参数. 1L 可以找到；2L 是禁用的；3L 找不到
        Set<Long> assigneeUserIds = asSet(1L, 2L, 3L);
        AdminUserRespDTO user1 = randomPojo(AdminUserRespDTO.class, o -> o.setId(1L)
                .setStatus(CommonStatusEnum.ENABLE.getStatus()));
        AdminUserRespDTO user2 = randomPojo(AdminUserRespDTO.class, o -> o.setId(2L)
                .setStatus(CommonStatusEnum.DISABLE.getStatus()));
        Map<Long, AdminUserRespDTO> userMap = MapUtil.builder(user1.getId(), user1)
                .put(user2.getId(), user2).build();
        when(adminUserApi.getUserMap(eq(assigneeUserIds))).thenReturn(userMap);

        taskCandidateInvoker.removeDisableUsers(assigneeUserIds);
        assertEquals(asSet(1L), assigneeUserIds);
    }

}
