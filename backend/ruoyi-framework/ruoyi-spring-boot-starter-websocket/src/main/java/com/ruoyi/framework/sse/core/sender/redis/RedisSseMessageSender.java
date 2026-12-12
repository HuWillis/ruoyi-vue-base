package com.ruoyi.framework.sse.core.sender.redis;

import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;

/**
 * 基于 Redis 的 {@link SseMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class RedisSseMessageSender extends SseMessageSender {

    /**
     * Redis MQ 操作模板类。
     *
     * @since 1.0.0
     */
    private final RedisMQTemplate redisMQTemplate;

    /**
     * 创建 RedisSseMessageSender 实例并初始化会话管理器、发送超时时间（毫秒）
     *
     * @param sessionManager SSE 连接管理器
     * @param sendTimeoutMillis 发送超时时间（毫秒）
     * @param maxSendFailures 允许的最大发送失败次数
     * @param redisMQTemplate Redis MQ 操作模板类
     * @since 1.0.0
     */
    public RedisSseMessageSender(SseEmitterSessionManager sessionManager, long sendTimeoutMillis, int maxSendFailures,
                                 RedisMQTemplate redisMQTemplate) {
        super(sessionManager, sendTimeoutMillis, maxSendFailures);
        this.redisMQTemplate = redisMQTemplate;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doPublish(SseMessage message) {
        redisMQTemplate.send(new RedisSseMessage().setMessage(message));
    }

}
