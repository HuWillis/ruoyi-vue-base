package com.ruoyi.workflow.engine.listener.demo.task;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * 类型为 delegateExpression 的 TaskListener 监听器示例。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class DemoDelegateExpressionTaskListener implements TaskListener {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void notify(DelegateTask delegateTask) {
        log.info("[execute][task({}) 被调用]", delegateTask.getId());
    }

}