package com.ruoyi.workflow.engine;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.task.convert.BpmTaskConvert;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.instance.api.dto.BpmProcessInstanceCreateReqDTO;
import com.ruoyi.workflow.task.model.vo.BpmTaskApproveReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskPageReqVO;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateServiceImpl;
import com.ruoyi.workflow.task.service.BpmTaskQueryServiceImpl;
import com.ruoyi.workflow.task.service.BpmTaskUpdateServiceImpl;
import jakarta.annotation.Resource;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link BpmTaskQueryServiceImpl} 的【待办任务】、【已办任务】、【任务管理】分页的 Flowable 集成测试，覆盖创建时间的筛选
 *
 * <p>通过 Flowable 的时钟，控制任务的创建时间、审批时间；审批人使用独立的用户，避免其它测试的数据干扰。</p>
 * <p>测试代码兼容 JDK 8，与 JDK 8 分支仅 Resource 注解的包名不同。</p>
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskPageFlowableTest extends BaseFlowableUnitTest {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private static final Long USER_ID = 9527L;
    /**
     * 开始。
     *
     * @since 1.0.0
     */
    private static final LocalDateTime START = LocalDateTime.of(2020, 1, 1, 10, 0);
    /**
     * 结束。
     *
     * @since 1.0.0
     */
    private static final LocalDateTime END = LocalDateTime.of(2020, 1, 1, 12, 0);

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Resource
    private RepositoryService repositoryService;
    /**
     * 操作 Flowable 运行时任务。
     *
     * @since 1.0.0
     */
    @Resource
    private TaskService flowableTaskService;
    /**
     * 流程引擎配置。
     *
     * @since 1.0.0
     */
    @Resource
    private ProcessEngineConfiguration processEngineConfiguration;

    /**
     * 任务查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskQueryServiceImpl taskQueryService;
    /**
     * 任务更新服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskUpdateServiceImpl taskUpdateService;
    /** 按待办页的实例编号批量读取流程变量。 */
    @Resource
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 流程实例更新服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceUpdateServiceImpl processInstanceUpdateService;

    /**
     * 部署编号。
     *
     * @since 1.0.0
     */
    private String deploymentId;
    /**
     * 任务编号，key 为任务的标识。
     *
     * @since 1.0.0
     */
    private final Map<String, String> taskIds = new HashMap<>();

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        // 简单审批流程：审批人为 USER_ID
        deploymentId = repositoryService.createDeployment()
                .addClasspathResource("bpmn/simple-approve.bpmn20.xml").deploy().getId();
        mockFlowableBackedServices(repositoryService);
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.singleton(USER_ID));

        // 准备数据：每个任务的创建时间、审批时间相同，按时间从旧到新创建
        createApprovedTask("older", START.minusNanos(1_000_000)); // 区间外较旧：早 1 毫秒
        createApprovedTask("start", START); // 恰好开始
        createApprovedTask("in1", START.plusMinutes(30));
        createApprovedTask("in2", START.plusMinutes(60));
        createApprovedTask("in3", START.plusMinutes(90));
        createApprovedTask("end", END); // 恰好结束
        createApprovedTask("newer", END.plusNanos(1_000_000)); // 区间外较新：晚 1 毫秒
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        processEngineConfiguration.getClock().reset();
        repositoryService.deleteDeployment(deploymentId, true);
    }

    /**
     * 验证 getTaskDonePage 在 createTime 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTaskDonePage_createTime() {
        assertCreateTimePages(reqVO -> taskQueryService.getTaskDonePage(USER_ID, reqVO));
    }

    /**
     * 验证 getTaskPage 在 createTime 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTaskPage_createTime() {
        assertCreateTimePages(reqVO -> taskQueryService.getTaskPage(USER_ID, reqVO));
    }

    /**
     * 核对 getTaskTodoPage 在 createTime 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTaskTodoPage_createTime() {
        // 准备参数：待办任务，按时间从旧到新创建
        createTodoTask("todoOlder", START.minusNanos(1_000_000)); // 区间外较旧：早 1 毫秒
        createTodoTask("todoStart", START); // 恰好开始
        createTodoTask("todoEnd", END); // 恰好结束
        createTodoTask("todoNewer", END.plusNanos(1_000_000)); // 区间外较新：晚 1 毫秒

        PageResult<Task> pageResult = taskQueryService.getTaskTodoPage(USER_ID,
                buildPageReqVO(1, 10, new LocalDateTime[]{START, END}));
        // 断言：包含区间两端，按创建时间倒序
        assertEquals(2, pageResult.getTotal().longValue());
        assertEquals(Arrays.asList(taskIds.get("todoEnd"), taskIds.get("todoStart")),
                convertList(pageResult.getList(), Task::getId));
    }

    /**
     * 同一流程定义下的待办共用字段配置，摘要值分别取自各自实例，任务查询无需再带回流程变量。
     *
     * @since 1.0.0
     */
    @Test
    void todoPageReusesFormFieldsButKeepsInstanceValuesSeparate() {
        Task first = createTodoTask("first", START);
        Task second = createTodoTask("second", END);
        processInstanceUpdateService.updateProcessInstanceVariables(first.getProcessInstanceId(),
                Collections.singletonMap("reason", "调休"));
        processInstanceUpdateService.updateProcessInstanceVariables(second.getProcessInstanceId(),
                Collections.singletonMap("reason", "出差"));
        String definitionId = first.getProcessDefinitionId();
        BpmProcessDefinitionInfoDO definition = spy(BpmProcessDefinitionInfoDO.builder()
                .processDefinitionId(definitionId).formType(BpmModelFormTypeEnum.NORMAL.getType())
                .formFields(Collections.singletonList("{\"field\":\"reason\",\"title\":\"事由\"}")).build());

        PageResult<Task> page = taskQueryService.getTaskTodoPage(USER_ID, buildPageReqVO(1, 2, null));
        Map<String, ProcessInstance> instances = processInstanceQueryService.getProcessInstanceMap(
                convertSet(page.getList(), Task::getProcessInstanceId));
        PageResult<BpmTaskRespVO> result = BpmTaskConvert.INSTANCE.buildTodoTaskPage(page, instances,
                Collections.emptyMap(), Collections.singletonMap(definitionId, definition));

        assertEquals(2L, result.getTotal());
        assertEquals(Collections.singletonList(new KeyValue<>("事由", "出差")),
                result.getList().get(0).getProcessInstance().getSummary());
        assertEquals(Collections.singletonList(new KeyValue<>("事由", "调休")),
                result.getList().get(1).getProcessInstance().getSummary());
        verify(definition).getFormFields();
        assertTrue(page.getList().stream().allMatch(task -> task.getProcessVariables().isEmpty()));
    }

    /** 构建一个带自动发起节点的已办流程，确保首页被真实审批任务填满。 */
    @Test
    void omitStartNodeBeforeCounting() {
        String xml = cn.hutool.core.io.resource.ResourceUtil.readUtf8Str("bpmn/simple-approve.bpmn20.xml")
                .replace("simpleApprove", "simpleStart")
                .replace("approve", "StartUserNode");
        String extra = repositoryService.createDeployment().addString("simple-start.bpmn20.xml", xml).deploy().getId();
        try {
            processEngineConfiguration.getClock().setCurrentTime(DateUtils.of(END.plusHours(1)));
            String instanceId = processInstanceUpdateService.createProcessInstance(1L,
                    new BpmProcessInstanceCreateReqDTO().setProcessDefinitionKey("simpleStart"));
            Task task = flowableTaskService.createTaskQuery().processInstanceId(instanceId).singleResult();
            if (task != null) {
                taskUpdateService.approveTask(USER_ID, new BpmTaskApproveReqVO().setId(task.getId()).setReason("同意"));
            }
            assertEquals(8, taskQueryService.getTaskPage(USER_ID, buildPageReqVO(1, 2, null)).getTotal());
            assertPage(taskQueryService.getTaskDonePage(USER_ID, buildPageReqVO(1, 2, null)), 7, "newer", "end");
            assertPage(taskQueryService.getTaskDonePage(USER_ID, buildPageReqVO(4, 2, null)), 7, "older");
        } finally {
            repositoryService.deleteDeployment(extra, true);
        }
    }

    /**
     * 超出整数偏移范围的合法页码仍应返回空页，不能绕回首页。
     *
     * @since 1.0.0
     */
    @Test
    void preserveTotalsBeyondIntegerOffset() {
        BpmTaskPageReqVO page = buildPageReqVO(1_073_741_825, 4, null);
        assertPage(taskQueryService.getTaskDonePage(USER_ID, page), 7);
        assertPage(taskQueryService.getTaskPage(USER_ID, page), 7);
    }

    /** 已办和管理页均须在统计总数前应用分类和流程标识。 */
    @Test
    void filterBeforePaging() {
        BpmTaskPageReqVO req = buildPageReqVO(1, 2, null);
        req.setCategory("absent-category");
        assertEquals(0, taskQueryService.getTaskDonePage(USER_ID, req).getTotal());
        req.setCategory(null);
        req.setProcessDefinitionKey("missing-definition");
        assertEquals(0, taskQueryService.getTaskDonePage(USER_ID, req).getTotal());
        assertEquals(0, taskQueryService.getTaskPage(USER_ID, req).getTotal());
        req.setProcessDefinitionKey("simpleApprove");
        assertEquals(7, taskQueryService.getTaskDonePage(USER_ID, req).getTotal());
    }

    /**
     * 验证 getTaskDonePage 在 noCreateTime 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTaskDonePage_noCreateTime() {
        // 调用 + 断言：不筛选创建时间时，保持原有行为，返回全部
        assertPage(taskQueryService.getTaskDonePage(USER_ID, buildPageReqVO(1, 10, null)), 7,
                "newer", "end", "in3", "in2", "in1", "start", "older");
    }

    /**
     * 断言创建时间筛选：包含区间两端，总数为筛选后的数量，并且按审批时间倒序跨页。
     *
     * @param pageFunction 分页函数
     * @since 1.0.0
     */
    private void assertCreateTimePages(Function<BpmTaskPageReqVO, PageResult<HistoricTaskInstance>> pageFunction) {
        LocalDateTime[] createTime = new LocalDateTime[]{START, END};
        // 调用 + 断言：区间内跨页，不包含区间外较新、较旧的数据
        assertPage(pageFunction.apply(buildPageReqVO(1, 2, createTime)), 5, "end", "in3");
        assertPage(pageFunction.apply(buildPageReqVO(2, 2, createTime)), 5, "in2", "in1");
        assertPage(pageFunction.apply(buildPageReqVO(3, 2, createTime)), 5, "start");
        // 调用 + 断言：超出最后一页时，返回空页，总数不变
        assertPage(pageFunction.apply(buildPageReqVO(4, 2, createTime)), 5);
        // 调用 + 断言：区间内没有数据
        assertPage(pageFunction.apply(buildPageReqVO(1, 2, new LocalDateTime[]{
                START.minusDays(1), END.minusDays(1)})), 0);
    }

    /**
     * 构造已审批的任务。
     *
     * @param key 键
     * @param time 时间
     * @since 1.0.0
     */
    private void createApprovedTask(String key, LocalDateTime time) {
        Task task = createTodoTask(key, time);
        taskUpdateService.approveTask(USER_ID, new BpmTaskApproveReqVO().setId(task.getId()).setReason("同意"));
    }

    /**
     * 构造待办任务。
     *
     * @param key 键
     * @param time 时间
     * @return 流程任务
     * @since 1.0.0
     */
    private Task createTodoTask(String key, LocalDateTime time) {
        processEngineConfiguration.getClock().setCurrentTime(DateUtils.of(time));
        String processInstanceId = processInstanceUpdateService.createProcessInstance(1L,
                new BpmProcessInstanceCreateReqDTO().setProcessDefinitionKey("simpleApprove"));
        Task task = flowableTaskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        assertEquals(String.valueOf(USER_ID), task.getAssignee());
        taskIds.put(key, task.getId());
        return task;
    }

    /**
     * 构建分页查询条件。
     *
     * @param pageNo 页码，从第1页开始
     * @param pageSize 每页条数，单位为条
     * @param createTime 创建时间
     * @return 分页查询条件
     * @since 1.0.0
     */
    private static BpmTaskPageReqVO buildPageReqVO(int pageNo, int pageSize, LocalDateTime[] createTime) {
        BpmTaskPageReqVO reqVO = new BpmTaskPageReqVO();
        reqVO.setPageNo(pageNo);
        reqVO.setPageSize(pageSize);
        reqVO.setCreateTime(createTime);
        return reqVO;
    }

    /**
     * 核对分页信息。
     *
     * @param pageResult 分页查询结果
     * @param total 总条数
     * @param keys 键集合
     * @since 1.0.0
     */
    private void assertPage(PageResult<HistoricTaskInstance> pageResult, long total, String... keys) {
        assertEquals(total, pageResult.getTotal().longValue());
        assertEquals(convertList(Arrays.asList(keys), taskIds::get),
                convertList(pageResult.getList(), HistoricTaskInstance::getId));
    }

    /**
     * 已办分页必须同时满足租户、办理人、任务状态和流程标识，且只为当前页带回任务变量。
     *
     * @since 1.0.0
     */
    @Test
    void filterDoneTasksBeforeLoadingVariables() {
        BpmTaskPageReqVO page = buildPageReqVO(2, 2, new LocalDateTime[]{START, END});
        page.setProcessDefinitionKey("simpleApprove");
        page.setStatus(BpmTaskStatusEnum.APPROVE.getStatus());
        PageResult<HistoricTaskInstance> result = taskQueryService.getTaskDonePage(USER_ID, page);
        assertPage(result, 5, "in2", "in1");
        for (HistoricTaskInstance task : result.getList()) {
            assertEquals(page.getStatus(), task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_VARIABLE_STATUS));
        }
        assertPage(taskQueryService.getTaskDonePage(USER_ID + 1, page), 0);
        TenantUtils.execute(9898L, () -> assertPage(taskQueryService.getTaskDonePage(USER_ID, page), 0));
        page.setStatus(BpmTaskStatusEnum.REJECT.getStatus());
        assertPage(taskQueryService.getTaskDonePage(USER_ID, page), 0);
    }

}
