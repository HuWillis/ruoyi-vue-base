package com.ruoyi.workflow.engine.listener;

import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.trigger.BpmTrigger;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;

import static com.ruoyi.workflow.engine.listener.BpmTriggerTaskDelegate.BEAN_NAME;


/**
 * 处理触发器任务 {@link JavaDelegate} 的实现类。
 *
 * <p>
 * 目前只有 Simple 设计器【触发器节点】使用
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component(BEAN_NAME)
@Slf4j
public class BpmTriggerTaskDelegate implements JavaDelegate {

    /**
     * 组件名称。
     *
     * @since 1.0.0
     */
    public static final String BEAN_NAME = "bpmTriggerTaskDelegate";

    /**
     * 任务触发器集合。
     *
     * @since 1.0.0
     */
    @Resource
    private List<BpmTrigger> triggers;

    /**
     * 触发器映射表。
     *
     * @since 1.0.0
     */
    private final EnumMap<BpmTriggerTypeEnum, BpmTrigger> triggerMap = new EnumMap<>(BpmTriggerTypeEnum.class);

    /**
     * 初始化组件所需的运行状态。
     *
     * @since 1.0.0
     */
    @PostConstruct
    private void init() {
        triggers.forEach(trigger -> triggerMap.put(trigger.getType(), trigger));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(DelegateExecution execution) {
        FlowElement flowElement = execution.getCurrentFlowElement();
        BpmTriggerTypeEnum bpmTriggerType = BpmnModelUtils.parserTriggerType(flowElement);
        BpmTrigger bpmTrigger = triggerMap.get(bpmTriggerType);
        if (bpmTrigger == null) {
            log.error("[execute][FlowElement({}), {} 找不到匹配的触发器]", execution.getCurrentActivityId(), flowElement);
            return;
        }
        bpmTrigger.execute(execution.getProcessInstanceId(), BpmnModelUtils.parserTriggerParam(flowElement));
    }

}
