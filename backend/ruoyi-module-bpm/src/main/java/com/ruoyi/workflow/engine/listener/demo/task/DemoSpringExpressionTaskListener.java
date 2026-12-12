package com.ruoyi.workflow.engine.listener.demo.task;

import lombok.extern.slf4j.Slf4j;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * 类型为 expression 的 TaskListener 监听器示例。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class DemoSpringExpressionTaskListener {

    /**
     * 向监听方传递流程事件。
     *
     * @param delegateTask 委派任务
     * @since 1.0.0
     */
    public void notify(DelegateTask delegateTask) {
        log.info("[execute][task({}) 被调用]", delegateTask.getId());
    }

}