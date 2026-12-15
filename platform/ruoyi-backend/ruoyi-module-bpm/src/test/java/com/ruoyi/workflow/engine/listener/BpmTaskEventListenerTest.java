package com.ruoyi.workflow.engine.listener;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.enums.BpmBoundaryEventTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskTimeoutHandlerTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnModelConstants;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import com.ruoyi.workflow.task.service.BpmTaskUpdateService;
import org.flowable.bpmn.model.BoundaryEvent;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.Process;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEntityEvent;
import org.flowable.job.api.Job;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.*;

/**
 * {@link BpmTaskEventListener} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskEventListenerTest extends BaseMockitoUnitTest {

    /**
     * 任务事件监听器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskEventListener taskEventListener;

    /**
     * 模拟流程模型接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmModelService modelService;
    /**
     * 模拟流程任务实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskQueryService taskQueryService;
    /**
     * 模拟流程任务实例变更服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskUpdateService taskUpdateService;

    /**
     * 核对 timerFired 在 elementIdFromJobHandlerConfiguration 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testTimerFired_elementIdFromJobHandlerConfiguration() {
        // mock 流程模型：task 上挂载【超时提醒】的边界事件
        BoundaryEvent boundaryEvent = new BoundaryEvent();
        boundaryEvent.setId("timeout-boundary");
        boundaryEvent.setAttachedToRefId("task");
        BpmnModelUtils.addExtensionElement(boundaryEvent, BpmnModelConstants.BOUNDARY_EVENT_TYPE,
                BpmBoundaryEventTypeEnum.USER_TASK_TIMEOUT.getType());
        BpmnModelUtils.addExtensionElement(boundaryEvent, BpmnModelConstants.USER_TASK_TIMEOUT_HANDLER_TYPE,
                BpmUserTaskTimeoutHandlerTypeEnum.REMINDER.getType());
        Process process = new Process();
        process.addFlowElement(boundaryEvent);
        BpmnModel bpmnModel = new BpmnModel();
        bpmnModel.addProcess(process);
        when(modelService.getBpmnModelByDefinitionId("definition-1")).thenReturn(bpmnModel);
        // 准备参数：部分 Flowable Job 的 elementId 为空，需要从 handler configuration 解析 activityId
        Job job = mock(Job.class);
        when(job.getJobHandlerConfiguration()).thenReturn("{\"activityId\":\"timeout-boundary\"}");
        FlowableEngineEntityEvent event = mock(FlowableEngineEntityEvent.class);
        when(event.getProcessDefinitionId()).thenReturn("definition-1");
        when(event.getProcessInstanceId()).thenReturn("process-instance-1");
        when(event.getEntity()).thenReturn(job);

        taskEventListener.timerFired(event);

        // 断言：使用解析出的 activityId 查找边界事件，并触发用户任务超时处理
        verify(taskUpdateService).processTaskTimeout("process-instance-1", "task",
                BpmUserTaskTimeoutHandlerTypeEnum.REMINDER.getType());
    }

}
