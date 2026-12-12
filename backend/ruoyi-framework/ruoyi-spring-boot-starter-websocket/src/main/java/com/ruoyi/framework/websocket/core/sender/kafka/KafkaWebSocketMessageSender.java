package com.ruoyi.framework.websocket.core.sender.kafka;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.ExecutionException;

/**
 * 基于 Kafka 的 {@link WebSocketMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class KafkaWebSocketMessageSender extends AbstractWebSocketMessageSender {

    /**
     * Kafka消息发送模板。
     *
     * @since 1.0.0
     */
    private final KafkaTemplate<Object, Object> kafkaTemplate;

    /**
     * 消息主题。
     *
     * @since 1.0.0
     */
    private final String topic;

    /**
     * 创建 KafkaWebSocketMessageSender 实例并初始化会话管理器、Kafka消息发送模板。
     *
     * @param sessionManager 会话管理器
     * @param kafkaTemplate Kafka消息发送模板
     * @param topic 消息主题
     * @since 1.0.0
     */
    public KafkaWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                       KafkaTemplate<Object, Object> kafkaTemplate,
                                       String topic) {
        super(sessionManager);
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * 通过 Kafka 广播消息。
     *
     * @param message 消息
     * @since 1.0.0
     */
    @Override
    protected void doPublish(WebSocketPushMessage message) {
        KafkaWebSocketMessage mqMessage = BeanUtils.toBean(message, KafkaWebSocketMessage.class);
        try {
            kafkaTemplate.send(topic, mqMessage).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[doPublish][等待 Kafka 发送结果时被中断]", e);
        } catch (ExecutionException e) {
            log.error("[doPublish][发送消息({}) 到 Kafka 失败]", mqMessage, e);
        }
    }

}
