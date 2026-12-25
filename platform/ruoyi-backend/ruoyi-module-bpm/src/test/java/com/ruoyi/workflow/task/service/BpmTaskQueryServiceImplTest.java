package com.ruoyi.workflow.task.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import org.flowable.engine.HistoryService;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.task.model.vo.BpmTaskPageReqVO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;


import com.ruoyi.workflow.task.model.enums.BpmAttachmentTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import org.flowable.engine.TaskService;
import org.flowable.engine.impl.persistence.entity.AttachmentEntityImpl;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link BpmTaskQueryServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskQueryServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 任务服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskQueryServiceImpl taskService;

    /**
     * 操作 Flowable 运行时任务。
     *
     * @since 1.0.0
     */
    @Mock
    private TaskService flowableTaskService;

    /**
     * 核验附件所属实例的历史服务。
     *
     * @since 1.0.0
     */
    @Mock
    private HistoryService historyService;

    /**
     * 任务信息。
     *
     * @since 1.0.0
     */
    @Mock
    private Task task;

    /**
     * 验证 validateTask 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_success() {
        // 准备参数：通过 spy 绕过 Flowable 查询，只验证负责人校验
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getAssignee()).thenReturn("1");

        Task result = spyService.validateTask(1L, "task-1");
        assertSame(task, result);
    }

    /**
     * 验证 validateTask 在 assigneeNotSelf 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_assigneeNotSelf() {
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getAssignee()).thenReturn("2");

        assertServiceException(() -> spyService.validateTask(1L, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
    }

    /**
     * 验证 validateTask 在 noAssignee_success 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_noAssignee_success() {
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getAssignee()).thenReturn(null);

        Task result = spyService.validateTask(null, "task-1");
        assertSame(task, result);
    }

    /**
     * 验证 validateTask 在 ownerOnly 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_ownerOnly() {
        // 准备参数：加签等待中的任务，只有 owner 没有 assignee
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getAssignee()).thenReturn(null);
        when(task.getOwner()).thenReturn("1");

        // 调用，并断言异常：owner 自己、其它用户、无 userId 都不允许操作
        assertServiceException(() -> spyService.validateTask(1L, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
        assertServiceException(() -> spyService.validateTask(2L, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
        assertServiceException(() -> spyService.validateTask(null, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
    }

    /**
     * 验证 validateTask 在 waitWithoutOwner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_waitWithoutOwner() {
        // 准备参数：被委派的任务向前加签后等待中，没有 assignee，等待人记录在任务变量中
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getTaskLocalVariables()).thenReturn(ImmutableMap.of(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.WAIT.getStatus()));

        // 调用，并断言异常：即使 owner 为空，也不允许操作
        assertServiceException(() -> spyService.validateTask(1L, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
        assertServiceException(() -> spyService.validateTask(null, "task-1"), TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
    }

    /**
     * 验证 validateTask 在 approving 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTask_approving() {
        // 准备参数：向后加签的父任务，已审批通过，等待加签任务审批
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(task).when(spyService).validateTaskExists("task-1");
        when(task.getAssignee()).thenReturn("1");
        when(task.getTaskLocalVariables()).thenReturn(ImmutableMap.of(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                BpmTaskStatusEnum.APPROVING.getStatus()));

        assertServiceException(() -> spyService.validateTask(1L, "task-1"), TASK_OPERATE_FAIL_APPROVING);
    }

    /**
     * 验证 validateTaskExists 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTaskExists_notExists() {
        BpmTaskQueryServiceImpl spyService = spy(taskService);
        doReturn(null).when(spyService).getTask("task-1");

        assertServiceException(() -> spyService.validateTaskExists("task-1"), TASK_NOT_EXISTS);
    }

    // ========== Query 查询相关方法 ==========

    /**
     * 验证 getAllChildrenTaskListByParentTaskId 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAllChildrenTaskListByParentTaskId_success() {
        // 准备参数：parent -> child1 -> child2；other 属于其它父任务
        TaskEntityImpl parent = buildTaskEntity("parent", null);
        TaskEntityImpl child1 = buildTaskEntity("child1", "parent");
        TaskEntityImpl child2 = buildTaskEntity("child2", "child1");
        TaskEntityImpl other = buildTaskEntity("other", "unknown");

        List<TaskEntityImpl> result = taskService.getAllChildrenTaskListByParentTaskId("parent",
                ImmutableList.of(parent, child1, child2, other));
        assertEquals(ImmutableList.of("child1", "child2"), result.stream().map(TaskEntityImpl::getId).collect(Collectors.toList()));
        assertTrue(taskService.getAllChildrenTaskListByParentTaskId("parent", Collections.singletonList(parent)).isEmpty());
        assertTrue(taskService.getAllChildrenTaskListByParentTaskId("parent", Collections.<Task>emptyList()).isEmpty());
    }

    /**
     * 核对 getAttachments 在 filter 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAttachments_filter() {
        HistoricProcessInstanceQuery query = mock(HistoricProcessInstanceQuery.class);
        when(historyService.createHistoricProcessInstanceQuery()).thenReturn(query);
        when(query.processInstanceTenantId(FlowableUtils.getTenantId())).thenReturn(query);
        when(query.processInstanceId("process-instance-1")).thenReturn(query);
        when(query.count()).thenReturn(1L);
        Attachment attachment1 = buildAttachment("task-1", BpmAttachmentTypeEnum.TASK_ATTACHMENT.getType());
        Attachment attachment2 = buildAttachment("task-2", BpmAttachmentTypeEnum.TASK_ATTACHMENT.getType());
        Attachment attachment3 = buildAttachment("task-1", "other");
        when(flowableTaskService.getProcessInstanceAttachments("process-instance-1"))
                .thenReturn(ImmutableList.of(attachment1, attachment2, attachment3));

        List<Attachment> result = taskService.getAttachments("process-instance-1", Collections.singleton("task-1"),
                BpmAttachmentTypeEnum.TASK_ATTACHMENT);
        assertEquals(Collections.singletonList(attachment1), result);
        assertEquals(3, taskService.getAttachments("process-instance-1", null, null).size());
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
     * 构造测试附件。
     *
     * @param taskId 任务编号
     * @param type 类型
     * @return 构造的附件信息
     * @since 1.0.0
     */
    private static Attachment buildAttachment(String taskId, String type) {
        AttachmentEntityImpl attachment = new AttachmentEntityImpl();
        attachment.setTaskId(taskId);
        attachment.setType(type);
        return attachment;
    }

    /** 历史查询接受已退役的委派状态，未登记的状态仍拒绝。 */
    @Test
    void allowRegisteredTaskStatusForSearch() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            BpmTaskPageReqVO query = new BpmTaskPageReqVO();
            assertTrue(validator.validate(query.setStatus(2)).isEmpty());
            assertTrue(validator.validate(query.setStatus(6)).isEmpty());
            assertFalse(validator.validate(query.setStatus(999)).isEmpty());
        }
    }

    /**
     * 历史任务出现环或重复行时，后代只显示一次，不会把当前任务作为自己的子任务。
     *
     * @since 1.0.0
     */
    @Test
    public void testDescendantsIgnoreCyclesAndRepeatedTasks() {
        TaskEntityImpl parent = buildTaskEntity("parent", "child");
        TaskEntityImpl child = buildTaskEntity("child", "parent");
        TaskEntityImpl sibling = buildTaskEntity("sibling", "parent");
        List<TaskEntityImpl> tasks = ImmutableList.of(parent, child, sibling, child);
        assertEquals(ImmutableList.of(child, sibling), taskService.getAllChildrenTaskListByParentTaskId("parent", tasks));
    }

    /**
     * 已知越界时不让数据库扫描或排序空页，仍返回筛选后的数量。
     *
     * @since 1.0.0
     */
    @Test
    public void testOutOfRangePageOnlyCounts() {
        TaskQuery query = mock(TaskQuery.class);
        when(query.count()).thenReturn(5L);
        BpmTaskPageReqVO page = new BpmTaskPageReqVO();
        page.setPageSize(5);
        page.setPageNo(2);
        assertEquals(5L, FlowableUtils.queryPage(query, page).getTotal());
        verify(query, never()).listPage(anyInt(), anyInt());
    }

}
