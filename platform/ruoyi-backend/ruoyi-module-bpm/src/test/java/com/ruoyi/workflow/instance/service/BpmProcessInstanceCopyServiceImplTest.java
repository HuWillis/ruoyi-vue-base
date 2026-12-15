package com.ruoyi.workflow.instance.service;

import com.google.common.collect.ImmutableList;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.instance.model.entity.BpmProcessInstanceCopyDO;
import com.ruoyi.workflow.instance.mapper.BpmProcessInstanceCopyMapper;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_DEFINITION_NOT_EXISTS;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_INSTANCE_NOT_EXISTS;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.TASK_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link BpmProcessInstanceCopyServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmProcessInstanceCopyServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 抄送服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmProcessInstanceCopyServiceImpl copyService;

    /**
     * 模拟流程实例抄送数据访问接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceCopyMapper copyMapper;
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
     * 模拟流程定义接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessDefinitionService processDefinitionService;
    /**
     * 任务信息。
     *
     * @since 1.0.0
     */
    @Mock
    private Task task;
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

    /**
     * 核对 createProcessInstanceCopy 在 task_success 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstanceCopy_task_success() {
        when(taskQueryService.getTask("task-1")).thenReturn(task);
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");
        when(task.getTaskDefinitionKey()).thenReturn("approve");
        when(task.getName()).thenReturn("审批");
        when(task.getId()).thenReturn("task-1");
        prepareProcessInstance();

        copyService.createProcessInstanceCopy(ImmutableList.of(2L, 3L), "请知悉", "task-1");
        ArgumentCaptor<List<BpmProcessInstanceCopyDO>> captor = ArgumentCaptor.captor();
        verify(copyMapper).insertBatch(captor.capture());
        assertEquals(ImmutableList.of(2L, 3L),
                captor.getValue().stream().map(BpmProcessInstanceCopyDO::getUserId).collect(Collectors.toList()));
        assertEquals("process-instance-1", captor.getValue().get(0).getProcessInstanceId());
        assertEquals(1L, captor.getValue().get(0).getStartUserId());
    }

    /**
     * 验证 createProcessInstanceCopy 在 taskNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstanceCopy_taskNotExists() {
        when(taskQueryService.getTask("task-1")).thenReturn(null);

        assertServiceException(() -> copyService.createProcessInstanceCopy(Collections.singletonList(2L), "请知悉", "task-1"),
                TASK_NOT_EXISTS);
    }

    /**
     * 验证 createProcessInstanceCopy 在 processInstanceNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstanceCopy_processInstanceNotExists() {
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(null);

        assertServiceException(() -> copyService.createProcessInstanceCopy(Collections.singletonList(2L), "请知悉",
                        "process-instance-1", "approve", "审批", "task-1"), PROCESS_INSTANCE_NOT_EXISTS);
    }

    /**
     * 验证 createProcessInstanceCopy 在 processDefinitionNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessInstanceCopy_processDefinitionNotExists() {
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(null);

        assertServiceException(() -> copyService.createProcessInstanceCopy(Collections.singletonList(2L), "请知悉",
                        "process-instance-1", "approve", "审批", "task-1"), PROCESS_DEFINITION_NOT_EXISTS);
    }

    /**
     * 准备流程实例。
     *
     * @since 1.0.0
     */
    private void prepareProcessInstance() {
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        when(processInstance.getStartUserId()).thenReturn("1");
        when(processInstance.getName()).thenReturn("请假申请");
        when(processInstance.getProcessDefinitionId()).thenReturn("definition-1");
        when(processDefinitionService.getProcessDefinition("definition-1")).thenReturn(processDefinition);
        when(processDefinition.getCategory()).thenReturn("oa");
    }

}
