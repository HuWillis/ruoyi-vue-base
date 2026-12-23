package com.ruoyi.workflow.engine.listener;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.workflow.engine.candidate.BpmTaskCandidateInvoker;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceCopyService;
import jakarta.annotation.Resource;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Set;

import static com.ruoyi.workflow.engine.listener.BpmCopyTaskDelegate.BEAN_NAME;

/**
 * 处理抄送用户的 {@link JavaDelegate} 的实现类。
 *
 * <p>
 * 目前只有仿钉钉/飞书模式的【抄送节点】使用
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component(BEAN_NAME)
public class BpmCopyTaskDelegate implements JavaDelegate {

    /**
     * 组件名称。
     *
     * @since 1.0.0
     */
    public static final String BEAN_NAME = "bpmCopyTaskDelegate";

    /**
     * 简易设计器生成抄送任务和发布校验共用的委托表达式。
     *
     * @since 1.0.0
     */
    public static final String EXPRESSION = "${" + BEAN_NAME + "}";

    /**
     * 根据节点配置选择候选人计算策略。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskCandidateInvoker taskCandidateInvoker;

    /**
     * 流程抄送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceCopyService processInstanceCopyService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(DelegateExecution execution) {
        // 1. 获得抄送人
        Set<Long> userIds = taskCandidateInvoker.calculateUsersByTask(execution);
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        // 2. 执行抄送
        FlowElement currentFlowElement = execution.getCurrentFlowElement();
        FlowableUtils.execute(execution.getTenantId(), () ->
                processInstanceCopyService.createProcessInstanceCopy(userIds, null, execution.getProcessInstanceId(),
                        currentFlowElement.getId(), currentFlowElement.getName(), null));
    }

}
