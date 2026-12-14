package com.ruoyi.framework.tenant.core.mq.redis;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.mq.redis.core.interceptor.RedisMessageInterceptor;
import com.ruoyi.framework.mq.redis.core.message.AbstractRedisMessage;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;

import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.HEADER_TENANT_ID;

/**
 * 多租户 {@link AbstractRedisMessage} 拦截器。
 * <p>
 * 1. Producer 发送消息时，将 {@link TenantContextHolder} 租户编号，添加到消息的 Header 中
 * 2. Consumer 消费消息时，将消息的 Header 的租户编号，添加到 {@link TenantContextHolder} 中
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantRedisMessageInterceptor implements RedisMessageInterceptor {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void sendMessageBefore(AbstractRedisMessage message) {
        Long tenantId = TenantContextHolder.getTenantId();
        message.getHeaders().remove(HEADER_TENANT_ID);
        if (tenantId != null && tenantId > 0) {
            message.addHeader(HEADER_TENANT_ID, tenantId.toString());
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void consumeMessageBefore(AbstractRedisMessage message) {
        TenantContextHolder.clear();
        String tenantIdStr = message.getHeader(HEADER_TENANT_ID);
        if (StrUtil.isNotEmpty(tenantIdStr)) {
            long id = Long.parseLong(tenantIdStr);
            if (id <= 0) {
                throw new IllegalArgumentException("消息租户编号必须为正数");
            }
            TenantContextHolder.setTenantId(id);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void consumeMessageAfter(AbstractRedisMessage message) {
        // 注意，Consumer 是一个逻辑的入口，所以不考虑原本上下文就存在租户编号的情况
        TenantContextHolder.clear();
    }

}
