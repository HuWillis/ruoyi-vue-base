package com.ruoyi.framework.sse.core.sender.rocketmq;

import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

/**
 * 基于 RocketMQ 的 {@link SseMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class RocketMQSseMessageSender extends SseMessageSender {

    /**
     * RocketMQ消息发送模板。
     *
     * @since 1.0.0
     */
    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 消息主题。
     *
     * @since 1.0.0
     */
    private final String topic;

    /**
     * 创建 RocketMQSseMessageSender 实例并初始化会话管理器、发送超时时间（毫秒）
     *
     * @param sessionManager SSE 连接管理器
     * @param sendTimeoutMillis 发送超时时间（毫秒）
     * @param maxSendFailures 允许的最大发送失败次数
     * @param rocketMQTemplate RocketMQ消息发送模板
     * @param topic 消息主题
     * @since 1.0.0
     */
    public RocketMQSseMessageSender(SseEmitterSessionManager sessionManager, long sendTimeoutMillis, int maxSendFailures,
                                    RocketMQTemplate rocketMQTemplate, String topic) {
        super(sessionManager, sendTimeoutMillis, maxSendFailures);
        this.rocketMQTemplate = rocketMQTemplate;
        this.topic = topic;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doPublish(SseMessage message) {
        rocketMQTemplate.syncSend(topic, message);
    }

}
