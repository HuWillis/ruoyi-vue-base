package com.ruoyi.framework.sse.core.sender.rabbitmq;

import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * 基于 RabbitMQ 的 {@link SseMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class RabbitMQSseMessageSender extends SseMessageSender {

    /**
     * RabbitMQ消息发送模板。
     *
     * @since 1.0.0
     */
    private final RabbitTemplate rabbitTemplate;

    /**
     * 主题交换机。
     *
     * @since 1.0.0
     */
    private final TopicExchange topicExchange;

    /**
     * 创建 RabbitMQSseMessageSender 实例并初始化会话管理器、发送超时时间（毫秒）
     *
     * @param sessionManager SSE 连接管理器
     * @param sendTimeoutMillis 发送超时时间（毫秒）
     * @param maxSendFailures 允许的最大发送失败次数
     * @param rabbitTemplate RabbitMQ消息发送模板
     * @param topicExchange 主题交换机
     * @since 1.0.0
     */
    public RabbitMQSseMessageSender(SseEmitterSessionManager sessionManager, long sendTimeoutMillis, int maxSendFailures,
                                    RabbitTemplate rabbitTemplate, TopicExchange topicExchange) {
        super(sessionManager, sendTimeoutMillis, maxSendFailures);
        this.rabbitTemplate = rabbitTemplate;
        this.topicExchange = topicExchange;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doPublish(SseMessage message) {
        rabbitTemplate.convertAndSend(topicExchange.getName(), null, message);
    }

}
