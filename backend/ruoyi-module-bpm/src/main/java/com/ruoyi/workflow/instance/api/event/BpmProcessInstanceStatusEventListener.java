package com.ruoyi.workflow.instance.api.event;

import cn.hutool.core.util.StrUtil;
import org.springframework.context.ApplicationListener;

/**
 * {@link BpmProcessInstanceStatusEvent} 的监听器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public abstract class BpmProcessInstanceStatusEventListener
        implements ApplicationListener<BpmProcessInstanceStatusEvent> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public final void onApplicationEvent(BpmProcessInstanceStatusEvent event) {
        if (!StrUtil.equals(event.getProcessDefinitionKey(), getProcessDefinitionKey())) {
            return;
        }
        onEvent(event);
    }

    /**
     * 获取流程定义标识。
     *
     * @return 返回监听的流程定义 Key
     * @since 1.0.0
     */
    protected abstract String getProcessDefinitionKey();

    /**
     * 处理事件。
     *
     * @param event 事件
     * @since 1.0.0
     */
    protected abstract void onEvent(BpmProcessInstanceStatusEvent event);

}
