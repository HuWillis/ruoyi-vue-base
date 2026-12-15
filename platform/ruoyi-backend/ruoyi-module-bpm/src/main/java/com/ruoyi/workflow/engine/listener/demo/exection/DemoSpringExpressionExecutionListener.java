package com.ruoyi.workflow.engine.listener.demo.exection;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

/**
 * 类型为 expression 的 ExecutionListener 监听器示例。
 * <p>
 * 和 {@link DemoDelegateClassExecutionListener} 的差异是，需要注册到 Spring 中，但不用实现 {@link org.flowable.engine.delegate.JavaDelegate} 接口
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class DemoSpringExpressionExecutionListener {

    /**
     * 执行当前任务。
     *
     * @param execution 流程执行上下文
     * @since 1.0.0
     */
    public void execute(DelegateExecution execution) {
        log.info("[execute][execution({}) 被调用！变量有：{}]", execution.getId(),
                execution.getCurrentFlowableListener().getFieldExtensions());
    }

}