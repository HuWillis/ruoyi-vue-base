package com.ruoyi.framework.tenant.core.mq.rocketmq;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import org.apache.rocketmq.client.hook.SendMessageContext;
import org.apache.rocketmq.client.hook.SendMessageHook;

import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.HEADER_TENANT_ID;

/**
 * RocketMQ 消息队列的多租户 {@link SendMessageHook} 实现类。
 * <p>
 * Producer 发送消息时，将 {@link TenantContextHolder} 租户编号，添加到消息的 Header 中
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantRocketMQSendMessageHook implements SendMessageHook {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String hookName() {
        return getClass().getSimpleName();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void sendMessageBefore(SendMessageContext sendMessageContext) {
        Long tenantId = TenantContextHolder.getTenantId();
        sendMessageContext.getMessage().getProperties().remove(HEADER_TENANT_ID);
        if (tenantId == null || tenantId <= 0) {
            return;
        }
        sendMessageContext.getMessage().putUserProperty(HEADER_TENANT_ID, tenantId.toString());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void sendMessageAfter(SendMessageContext sendMessageContext) {
    }

}
