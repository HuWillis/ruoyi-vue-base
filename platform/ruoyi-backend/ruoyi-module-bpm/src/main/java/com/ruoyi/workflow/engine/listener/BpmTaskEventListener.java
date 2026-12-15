package com.ruoyi.workflow.engine.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.workflow.model.enums.BpmBoundaryEventTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnModelConstants;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import com.ruoyi.workflow.task.service.BpmTaskUpdateService;
import com.google.common.collect.ImmutableSet;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.BoundaryEvent;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.engine.delegate.event.AbstractFlowableEngineEventListener;
import org.flowable.engine.delegate.event.FlowableActivityCancelledEvent;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.job.api.Job;
import org.flowable.task.api.Task;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * 监听 {@link Task} 的开始与完成。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class BpmTaskEventListener extends AbstractFlowableEngineEventListener {

    /**
     * 流程模型接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private BpmModelService modelService;
    /**
     * 流程任务实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 解决循环依赖
    private BpmTaskQueryService taskQueryService;
    /**
     * 流程任务实例变更服务。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 解决循环依赖
    private BpmTaskUpdateService taskUpdateService;

    /**
     * 需要监听的任务事件集合。
     *
     * @since 1.0.0
     */
    public static final Set<FlowableEngineEventType> TASK_EVENTS = ImmutableSet.<FlowableEngineEventType>builder()
            .add(FlowableEngineEventType.TASK_CREATED)
            .add(FlowableEngineEventType.TASK_ASSIGNED)
            .add(FlowableEngineEventType.TASK_COMPLETED) // 由于审批通过时，已经记录了 task 的 status 为通过，这里仅处理任务后置通知。
            .add(FlowableEngineEventType.ACTIVITY_CANCELLED)
            .add(FlowableEngineEventType.TIMER_FIRED) // 监听审批超时
            .build();

    /**
     * 创建 BpmTaskEventListener 实例。
     *
     * @since 1.0.0
     */
    public BpmTaskEventListener() {
        super(TASK_EVENTS);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void taskCreated(FlowableEngineEntityEvent event) {
        Task entity = (Task) event.getEntity();
        FlowableUtils.execute(entity.getTenantId(), () -> taskUpdateService.processTaskCreated(entity));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void taskAssigned(FlowableEngineEntityEvent event) {
        Task entity = (Task) event.getEntity();
        FlowableUtils.execute(entity.getTenantId(), () -> taskUpdateService.processTaskAssigned(entity));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void taskCompleted(FlowableEngineEntityEvent event) {
        Task entity = (Task) event.getEntity();
        FlowableUtils.execute(entity.getTenantId(), () -> taskUpdateService.processTaskCompleted(entity));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void activityCancelled(FlowableActivityCancelledEvent event) {
        List<HistoricActivityInstance> activityList = taskQueryService.getHistoricActivityListByExecutionId(event.getExecutionId());
        if (CollUtil.isEmpty(activityList)) {
            log.error("[activityCancelled][使用 executionId({}) 查找不到对应的活动实例]", event.getExecutionId());
            return;
        }
        // 遍历处理
        activityList.forEach(activity -> {
            if (StrUtil.isEmpty(activity.getTaskId())) {
                return;
            }
            taskUpdateService.processTaskCanceled(activity.getTaskId());
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @SuppressWarnings("PatternVariableCanBeUsed")
    protected void timerFired(FlowableEngineEntityEvent event) {
        Job job = (Job) event.getEntity();
        FlowableUtils.execute(job.getTenantId(), () -> handleTimer(event, job));
    }

    /**
     * 定时器线程没有请求上下文，模型查询及后续的超时处理必须使用同一个任务租户。
     *
     * @param event 引擎定时事件
     * @param entity 触发事件的定时任务
     * @since 1.0.0
     */
    private void handleTimer(FlowableEngineEntityEvent event, Job entity) {
        BpmnModel bpmnModel = modelService.getBpmnModelByDefinitionId(event.getProcessDefinitionId());
        // 特殊 from https://t.zsxq.com/h6oWr ：当 elementId 为空时，尝试从 JobHandlerConfiguration 中解析 JSON 获取
        String elementId = entity.getElementId();
        if (elementId == null && entity.getJobHandlerConfiguration() != null) {
            try {
                String handlerConfig = entity.getJobHandlerConfiguration();
                if (handlerConfig.startsWith("{") && handlerConfig.contains("activityId")) {
                    elementId = new JSONObject(handlerConfig).getStr("activityId");
                }
            } catch (Exception e) {
                log.error("[timerFired][解析 entity({}) 失败]", entity, e);
                return;
            }
        }
        if (elementId == null) {
            log.error("[timerFired][解析 entity({}) elementId 为空，跳过处理]", entity);
            return;
        }
        FlowElement element = BpmnModelUtils.getFlowElementById(bpmnModel, elementId);
        if (!(element instanceof BoundaryEvent)) {
            return;
        }
        // 1.2 判断是否为超时处理
        BoundaryEvent boundaryEvent = (BoundaryEvent) element;
        String boundaryEventType = BpmnModelUtils.parseBoundaryEventExtensionElement(boundaryEvent,
                BpmnModelConstants.BOUNDARY_EVENT_TYPE);
        BpmBoundaryEventTypeEnum bpmTimerBoundaryEventType = BpmBoundaryEventTypeEnum.typeOf(NumberUtils.parseInt(boundaryEventType));

        // 2. 处理超时
        if (ObjectUtil.equal(bpmTimerBoundaryEventType, BpmBoundaryEventTypeEnum.USER_TASK_TIMEOUT)) {
            // 2.1 用户任务超时处理
            String timeoutHandlerType = BpmnModelUtils.parseBoundaryEventExtensionElement(boundaryEvent,
                    BpmnModelConstants.USER_TASK_TIMEOUT_HANDLER_TYPE);
            String taskKey = boundaryEvent.getAttachedToRefId();
            taskUpdateService.processTaskTimeout(event.getProcessInstanceId(), taskKey, NumberUtils.parseInt(timeoutHandlerType));
            // 2.2 延迟器超时处理
        } else if (ObjectUtil.equal(bpmTimerBoundaryEventType, BpmBoundaryEventTypeEnum.DELAY_TIMER_TIMEOUT)) {
            String taskKey = boundaryEvent.getAttachedToRefId();
            taskUpdateService.triggerTask(event.getProcessInstanceId(), taskKey);
            // 2.3 子流程超时处理
        } else if (ObjectUtil.equal(bpmTimerBoundaryEventType, BpmBoundaryEventTypeEnum.CHILD_PROCESS_TIMEOUT)) {
            String taskKey = boundaryEvent.getAttachedToRefId();
            taskUpdateService.processChildProcessTimeout(event.getProcessInstanceId(), taskKey);
        }
    }

}
