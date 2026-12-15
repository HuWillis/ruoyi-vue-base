package com.ruoyi.framework.websocket.core.sender.rabbitmq;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * 基于 RabbitMQ 的 {@link WebSocketMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class RabbitMQWebSocketMessageSender extends AbstractWebSocketMessageSender {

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
     * 创建 RabbitMQWebSocketMessageSender 实例并初始化会话管理器、RabbitMQ消息发送模板。
     *
     * @param sessionManager 会话管理器
     * @param rabbitTemplate RabbitMQ消息发送模板
     * @param topicExchange 主题交换机
     * @since 1.0.0
     */
    public RabbitMQWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                          RabbitTemplate rabbitTemplate,
                                          TopicExchange topicExchange) {
        super(sessionManager);
        this.rabbitTemplate = rabbitTemplate;
        this.topicExchange = topicExchange;
    }

    /**
     * 通过 RabbitMQ 广播消息。
     *
     * @param message 消息
     * @since 1.0.0
     */
    @Override
    protected void doPublish(WebSocketPushMessage message) {
        RabbitMQWebSocketMessage mqMessage = BeanUtils.toBean(message, RabbitMQWebSocketMessage.class);
        rabbitTemplate.convertAndSend(topicExchange.getName(), null, mqMessage);
    }

}
