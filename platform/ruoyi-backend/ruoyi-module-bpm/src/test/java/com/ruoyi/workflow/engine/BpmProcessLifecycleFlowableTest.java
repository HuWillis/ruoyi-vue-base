package com.ruoyi.workflow.engine;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.instance.api.dto.BpmProcessInstanceCreateReqDTO;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.model.enums.BpmModelTypeEnum;
import com.ruoyi.workflow.instance.model.enums.BpmProcessInstanceStatusEnum;
import com.ruoyi.workflow.task.model.enums.BpmReasonEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.engine.listener.BpmCallActivityListener;
import com.ruoyi.workflow.engine.listener.BpmTaskEventListener;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryServiceImpl;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateServiceImpl;
import com.ruoyi.workflow.task.service.BpmTaskUpdateServiceImpl;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedGenericBeanDefinition;
import org.springframework.beans.factory.support.SimpleBeanDefinitionRegistry;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_DATA_NOT_ENABLE;
import static com.ruoyi.workflow.engine.enums.BpmnModelConstants.START_USER_NODE_ID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 任务创建、分配事件后自动处理，以及子流程发起的 Flowable 集成测试。
 *
 * <p>补充 {@link BpmTaskServiceFlowableTest} 未覆盖的 {@link BpmTaskUpdateServiceImpl#processTaskCreated}、
 * {@link BpmTaskUpdateServiceImpl#processTaskAssigned} 分支，以及 {@link BpmCallActivityListener}、
 * {@link BpmProcessInstanceUpdateServiceImpl#processProcessInstanceCreated} 在真实事务提交后的回调。
 * 事件均由 {@link BpmTaskEventListener} 等真实监听器触发。</p>
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmProcessLifecycleFlowableTest extends BaseFlowableUnitTest {

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Resource
    private RepositoryService repositoryService;
    /**
     * 查询和操作运行中的流程实例。
     *
     * @since 1.0.0
     */
    @Resource
    private RuntimeService runtimeService;
    /**
     * 查询历史流程实例和任务记录。
     *
     * @since 1.0.0
     */
    @Resource
    private HistoryService historyService;
    /**
     * 操作 Flowable 运行时任务。
     *
     * @since 1.0.0
     */
    @Resource
    private TaskService flowableTaskService;

    /**
     * 流程实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceQueryServiceImpl processInstanceQueryService;
    /**
     * 流程实例更新服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceUpdateServiceImpl processInstanceUpdateService;

    /**
     * 部署编号集合。
     *
     * @since 1.0.0
     */
    private final List<String> deploymentIds = new ArrayList<>();

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        mockFlowableBackedServices(repositoryService);
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        // 级联删除流程定义、流程实例与历史数据
        deploymentIds.forEach(id -> repositoryService.deleteDeployment(id, true));
    }

    // ========== 任务创建后的自动处理 ==========

    /**
     * 验证 calculateUsersByTask 在 assignEmptyApprove 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_assignEmptyApprove() {
        // 准备参数：人工审批，计算不到审批人时自动通过
        deploy("bpmn/lifecycle/assign-empty-approve.bpmn20.xml");
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.emptySet());

        String processInstanceId = startProcessInstance("assignEmptyApprove", 1L);
        // 断言：任务没有审批人，在事务完成后自动通过，且不会发送待办通知
        HistoricTaskInstance task = getHistoricTask(processInstanceId, "task");
        assertNull(task.getAssignee());
        assertTaskStatus(task.getId(), BpmTaskStatusEnum.APPROVE.getStatus(), BpmReasonEnum.ASSIGN_EMPTY_APPROVE.getReason());
        assertProcessInstanceStatus(processInstanceId, BpmProcessInstanceStatusEnum.APPROVE.getStatus());
        verify(messageService, never()).sendMessageWhenTaskAssigned(any());
    }

    /**
     * 验证 calculateUsersByTask 在 assignEmptyReject 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskCreated_assignEmptyReject() {
        // 准备参数：人工审批，计算不到审批人时自动拒绝
        deploy("bpmn/lifecycle/assign-empty-reject.bpmn20.xml");
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.emptySet());

        String processInstanceId = startProcessInstance("assignEmptyReject", 1L);
        // 断言：任务没有审批人，在事务完成后自动拒绝，流程不通过
        HistoricTaskInstance task = getHistoricTask(processInstanceId, "task");
        assertNull(task.getAssignee());
        assertTaskStatus(task.getId(), BpmTaskStatusEnum.REJECT.getStatus(), BpmReasonEnum.ASSIGN_EMPTY_REJECT.getReason());
        assertProcessInstanceStatus(processInstanceId, BpmProcessInstanceStatusEnum.REJECT.getStatus());
        verify(messageService, never()).sendMessageWhenTaskAssigned(any());
    }

    // ========== 任务分配后的自动处理 ==========

    /**
     * 核对 getTaskStatus 在 startUserNodeAutoApprove 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_startUserNodeAutoApprove() {
        deploy("bpmn/lifecycle/start-user-node.bpmn20.xml");

        String processInstanceId = startProcessInstance("startUserNode", 1L);
        // 断言：发起人节点首次自动通过，流转到下一个审批节点
        assertTaskStatus(getHistoricTask(processInstanceId, START_USER_NODE_ID).getId(),
                BpmTaskStatusEnum.APPROVE.getStatus(),
                BpmReasonEnum.ASSIGN_START_USER_APPROVE_WHEN_SKIP_START_USER_NODE.getReason());
        Task task = getRunningTask(processInstanceId);
        assertEquals("task", task.getTaskDefinitionKey());
        assertEquals(BpmTaskStatusEnum.RUNNING.getStatus(), FlowableUtils.getTaskStatus(task));
    }

    /**
     * 核对 getTaskStatus 在 startUserSkip 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_startUserSkip() {
        // 准备参数：审批人与发起人相同时，自动跳过
        deploy("bpmn/lifecycle/start-user-skip.bpmn20.xml");

        // 调用 + 断言：发起人 1 = 审批人 1，自动通过
        String processInstanceId = startProcessInstance("startUserSkip", 1L);
        assertTaskStatus(getHistoricTask(processInstanceId, "task").getId(), BpmTaskStatusEnum.APPROVE.getStatus(),
                BpmReasonEnum.ASSIGN_START_USER_APPROVE_WHEN_SKIP.getReason());
        assertProcessInstanceStatus(processInstanceId, BpmProcessInstanceStatusEnum.APPROVE.getStatus());

        // 调用 + 断言：发起人 2 ≠ 审批人 1，正常待审批并发送待办通知
        String otherProcessInstanceId = startProcessInstance("startUserSkip", 2L);
        Task task = getRunningTask(otherProcessInstanceId);
        assertEquals("1", task.getAssignee());
        assertEquals(BpmTaskStatusEnum.RUNNING.getStatus(), FlowableUtils.getTaskStatus(task));
        verify(messageService).sendMessageWhenTaskAssigned(argThat(reqDTO -> task.getId().equals(reqDTO.getTaskId())));
    }

    /**
     * 核对 getUser 在 startUserTransferDeptLeader 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_startUserTransferDeptLeader() {
        // 准备参数：审批人与发起人相同时转交部门负责人；发起人 1 的部门负责人为 2
        deploy("bpmn/lifecycle/start-user-transfer-dept-leader.bpmn20.xml");
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("用户1").setDeptId(10L));
        when(deptApi.getDept(10L)).thenReturn(new DeptRespDTO().setId(10L).setLeaderUserId(2L));

        String processInstanceId = startProcessInstance("startUserTransferDeptLeader", 1L);
        // 断言：任务转交给部门负责人，原审批人成为 owner，仅向部门负责人发送待办通知
        Task task = getRunningTask(processInstanceId);
        assertEquals("2", task.getAssignee());
        assertEquals("1", task.getOwner());
        verify(messageService).sendMessageWhenTaskAssigned(argThat(reqDTO ->
                task.getId().equals(reqDTO.getTaskId()) && reqDTO.getAssigneeUserId().equals(2L)));
        verify(messageService, times(1)).sendMessageWhenTaskAssigned(any());
    }

    /**
     * 验证 getUser 在 startUserDeptLeaderNotFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessTaskAssigned_startUserDeptLeaderNotFound() {
        // 准备参数：审批人与发起人相同时转交部门负责人；发起人 1 的部门没有负责人
        deploy("bpmn/lifecycle/start-user-transfer-dept-leader.bpmn20.xml");
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setId(1L).setNickname("用户1").setDeptId(10L));
        when(deptApi.getDept(10L)).thenReturn(new DeptRespDTO().setId(10L));

        String processInstanceId = startProcessInstance("startUserTransferDeptLeader", 1L);
        // 断言：找不到部门负责人时自动通过
        assertTaskStatus(getHistoricTask(processInstanceId, "task").getId(), BpmTaskStatusEnum.APPROVE.getStatus(),
                BpmReasonEnum.ASSIGN_START_USER_APPROVE_WHEN_DEPT_LEADER_NOT_FOUND.getReason());
        assertProcessInstanceStatus(processInstanceId, BpmProcessInstanceStatusEnum.APPROVE.getStatus());
    }

    // ========== 子流程发起 ==========

    /**
     * 核对 getProcessDefinitionInfo 在 startUserAndTitle 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCallActivity_startUserAndTitle() {
        // 准备参数：开启自定义标题
        deploy("bpmn/lifecycle/child.bpmn20.xml");
        deploy("bpmn/lifecycle/child-parent.bpmn20.xml");
        when(processDefinitionService.getProcessDefinitionInfo(anyString())).thenAnswer(invocation ->
                new BpmProcessDefinitionInfoDO().setProcessDefinitionId(invocation.getArgument(0))
                        .setModelType(BpmModelTypeEnum.BPMN.getType())
                        .setTitleSetting(new BpmModelMetaInfoVO.TitleSetting().setEnable(true)
                                .setTitle("{PROCESS_DEFINITION_NAME}-{PROCESS_START_USER_ID}")));

        // 调用：用户 2 发起主流程
        String processInstanceId = startProcessInstance("childParent", 2L);
        // 断言：主流程标题在发起时生成
        assertEquals("主流程-用户2", processInstanceQueryService.getProcessInstance(processInstanceId).getName());
        // 断言：子流程发起人同主流程（BpmCallActivityListener），标题在 PROCESS_CREATED 事务提交后生成
        ProcessInstance child = runtimeService.createProcessInstanceQuery()
                .superProcessInstanceId(processInstanceId).singleResult();
        assertNotNull(child);
        assertEquals("2", child.getStartUserId());
        assertEquals("子流程-用户2", processInstanceQueryService.getProcessInstance(child.getId()).getName());
        Task childTask = getRunningTask(child.getId());
        assertEquals("task", childTask.getTaskDefinitionKey());
        assertEquals("子流程审批", childTask.getName());
    }

    /** 对象型分组内的新编码也必须在发起时校验，拒绝后不能留下流程实例。 */
    @Test
    void rejectDisabledDictionaryInObjectGroup() {
        deploy("bpmn/lifecycle/child.bpmn20.xml");
        String id = repositoryService.createProcessDefinitionQuery().processDefinitionKey("lifecycleChild")
                .singleResult().getId();
        String field = "{\"type\":\"subForm\",\"field\":\"department\",\"props\":{\"rule\":["
                + "{\"type\":\"DictSelect\",\"field\":\"priority\",\"props\":{\"dictType\":\"level\"}}]}}";
        when(processDefinitionService.getProcessDefinitionInfo(id)).thenReturn(new BpmProcessDefinitionInfoDO()
                .setProcessDefinitionId(id).setModelType(BpmModelTypeEnum.BPMN.getType())
                .setFormType(BpmModelFormTypeEnum.NORMAL.getType()).setFormFields(Collections.singletonList(field)));
        doThrow(new ServiceException(DICT_DATA_NOT_ENABLE)).when(dictDataApi)
                .validateDictDataList("level", Collections.singleton("retired"));

        BpmProcessInstanceCreateReqDTO request = new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey("lifecycleChild").setBusinessKey("business-1")
                .setVariables(new HashMap<>(Collections.singletonMap("department",
                        Collections.singletonMap("priority", "retired"))));
        RuntimeException failure = assertThrows(RuntimeException.class, () ->
                processInstanceUpdateService.createProcessInstance(2L, request));
        ServiceException rejected = assertInstanceOf(ServiceException.class, failure.getCause());
        assertEquals(DICT_DATA_NOT_ENABLE.getCode(), rejected.getCode());
        assertEquals(0, runtimeService.createProcessInstanceQuery().processDefinitionKey("lifecycleChild").count());
    }

    /** 子流程创建和同步回传均按目标表单校验，失败时保留可重试的原任务。 */
    @Test
    void validateMappedDictionaryInBothDirections() {
        deploy("bpmn/lifecycle/child.bpmn20.xml");
        deploy("bpmn/lifecycle/child-parent.bpmn20.xml");
        bindPriorityForm("childParent", "parent_level");
        bindPriorityForm("lifecycleChild", "child_level");
        doThrow(new ServiceException(DICT_DATA_NOT_ENABLE)).when(dictDataApi)
                .validateDictDataList("child_level", Collections.singleton("retired"));
        doThrow(new ServiceException(DICT_DATA_NOT_ENABLE)).when(dictDataApi)
                .validateDictDataList("parent_level", Collections.singleton("closed"));

        // 内部发起接口的身份回调统一包装业务异常，错误码保留在原始异常中。
        RuntimeException failure = assertThrows(RuntimeException.class, () -> startMappedParent("retired"));
        ServiceException rejected = assertInstanceOf(ServiceException.class, failure.getCause());
        assertEquals(DICT_DATA_NOT_ENABLE.getCode(), rejected.getCode());
        assertEquals(0, runtimeService.createProcessInstanceQuery().processDefinitionKey("lifecycleChild").count());

        String parent = startMappedParent("normal");
        String child = runtimeService.createProcessInstanceQuery().superProcessInstanceId(parent).singleResult().getId();
        assertEquals("normal", runtimeService.getVariable(child, "priority"));
        // 模拟主流程中已有的编码，回传失败时不能丢失它。
        runtimeService.setVariable(parent, "priority", "previous");
        String task = getRunningTask(child).getId();
        ServiceException returned = assertThrows(ServiceException.class, () ->
                flowableTaskService.complete(task, Collections.singletonMap("outputText", "closed")));
        assertEquals(DICT_DATA_NOT_ENABLE.getCode(), returned.getCode());
        assertEquals(task, getRunningTask(child).getId());
        assertEquals("previous", runtimeService.getVariable(parent, "priority"));

        flowableTaskService.complete(task, Collections.singletonMap("outputText", "urgent"));
        assertEquals("urgent", runtimeService.getVariable(parent, "priority"));
    }

    /** 同步回传只保留主流程原有的历史值，不应要求重新选择已停用选项。 */
    @Test
    void preserveParentHistoricalDictionaryValue() {
        deploy("bpmn/lifecycle/child.bpmn20.xml");
        deploy("bpmn/lifecycle/child-parent.bpmn20.xml");
        bindPriorityForm("childParent", "parent_level");
        String parent = startMappedParent("normal");
        String child = runtimeService.createProcessInstanceQuery().superProcessInstanceId(parent).singleResult().getId();
        runtimeService.setVariable(parent, "priority", "previous");
        doThrow(new ServiceException(DICT_DATA_NOT_ENABLE)).when(dictDataApi)
                .validateDictDataList("parent_level", Collections.singleton("previous"));

        flowableTaskService.complete(getRunningTask(child).getId(), Collections.singletonMap("outputText", "previous"));

        assertEquals("previous", runtimeService.getVariable(parent, "priority"));
        assertEquals("afterChild", getRunningTask(parent).getTaskDefinitionKey());
    }

    /** 主子流程同名字段来自不同字典，必须使用接收方关联的定义版本。 */
    private void bindPriorityForm(String key, String type) {
        String id = repositoryService.createProcessDefinitionQuery().processDefinitionKey(key).singleResult().getId();
        String field = "{\"field\":\"priority\",\"type\":\"DictSelect\",\"props\":{\"dictType\":\"" + type + "\"}}";
        when(processDefinitionService.getProcessDefinitionInfo(id)).thenReturn(new BpmProcessDefinitionInfoDO()
                .setProcessDefinitionId(id).setModelType(BpmModelTypeEnum.BPMN.getType())
                .setFormType(BpmModelFormTypeEnum.NORMAL.getType()).setFormFields(Collections.singletonList(field)));
    }

    /** 发起普通文本字段映射到子流程字典控件的主流程。 */
    private String startMappedParent(String text) {
        return processInstanceUpdateService.createProcessInstance(2L, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey("childParent").setBusinessKey("business-1")
                .setVariables(new HashMap<>(Collections.singletonMap("inputText", text))));
    }

    // ========== 私有方法 ==========

    /**
     * 部署流程定义。
     *
     * @param resource 资源
     * @since 1.0.0
     */
    private void deploy(String resource) {
        deploymentIds.add(repositoryService.createDeployment().addClasspathResource(resource).deploy().getId());
    }

    /**
     * 启动流程实例。
     *
     * @param processDefinitionKey 流程定义标识
     * @param userId 用户编号
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private String startProcessInstance(String processDefinitionKey, Long userId) {
        return processInstanceUpdateService.createProcessInstance(userId, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey(processDefinitionKey).setBusinessKey("business-1"));
    }

    /**
     * 查询流程实例中正在执行的任务。
     *
     * @param processInstanceId 流程实例编号
     * @return 流程实例中正在执行的任务
     * @since 1.0.0
     */
    private Task getRunningTask(String processInstanceId) {
        List<Task> tasks = flowableTaskService.createTaskQuery().processInstanceId(processInstanceId)
                .includeTaskLocalVariables().list();
        assertEquals(1, tasks.size());
        return tasks.get(0);
    }

    /**
     * 查询已记录的历史任务。
     *
     * @param processInstanceId 流程实例编号
     * @param taskDefinitionKey 任务节点标识
     * @return 已记录的历史任务
     * @since 1.0.0
     */
    private HistoricTaskInstance getHistoricTask(String processInstanceId, String taskDefinitionKey) {
        return historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId)
                .taskDefinitionKey(taskDefinitionKey).includeTaskLocalVariables().singleResult();
    }

    /**
     * 核对任务实际状态与预期状态。
     *
     * @param taskId 任务编号
     * @param status 状态
     * @param reason 原因
     * @since 1.0.0
     */
    private void assertTaskStatus(String taskId, Integer status, String reason) {
        HistoricTaskInstance task = historyService.createHistoricTaskInstanceQuery().taskId(taskId)
                .includeTaskLocalVariables().singleResult();
        assertEquals(status, FlowableUtils.getTaskStatus(task));
        assertEquals(reason, FlowableUtils.getTaskReason(task));
    }

    /**
     * 核对流程实例的状态是否符合预期。
     *
     * @param processInstanceId 流程实例编号
     * @param status 状态
     * @since 1.0.0
     */
    private void assertProcessInstanceStatus(String processInstanceId, Integer status) {
        HistoricProcessInstance processInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId).includeProcessVariables().singleResult();
        assertNotNull(processInstance.getEndTime());
        assertEquals(status, FlowableUtils.getProcessInstanceStatus(processInstance));
    }

    /**
     * 核对 callActivity 在 delegateExpressionBeanName 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCallActivity_delegateExpressionBeanName() {
        // 断言：BPMN 中的 DELEGATE_EXPRESSION，与组件扫描的默认 Bean 名称一致，不受包路径影响
        String beanName = AnnotationBeanNameGenerator.INSTANCE.generateBeanName(
                new AnnotatedGenericBeanDefinition(BpmCallActivityListener.class), new SimpleBeanDefinitionRegistry());
        assertEquals(BpmCallActivityListener.DELEGATE_EXPRESSION, "${" + beanName + "}");
    }

}
