package com.ruoyi.workflow.engine.event;

import com.ruoyi.workflow.instance.api.event.BpmProcessInstanceStatusEvent;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;

/**
 * {@link BpmProcessInstanceStatusEvent} 的生产者
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Validated
public class BpmProcessInstanceEventPublisher {

    /**
     * 事件发布器。
     *
     * @since 1.0.0
     */
    private final ApplicationEventPublisher publisher;

    /**
     * 发送流程实例结果事件。
     *
     * @param event 事件对象
     * @since 1.0.0
     */
    public void sendProcessInstanceResultEvent(@Valid BpmProcessInstanceStatusEvent event) {
        publisher.publishEvent(event);
    }

}
