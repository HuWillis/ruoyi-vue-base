package com.ruoyi.framework.sse.core.sender.kafka;

import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.ExecutionException;

/**
 * 基于 Kafka 的 {@link SseMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class KafkaSseMessageSender extends SseMessageSender {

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
     * 创建 KafkaSseMessageSender 实例并初始化会话管理器、发送超时时间（毫秒）
     *
     * @param sessionManager SSE 连接管理器
     * @param sendTimeoutMillis 发送超时时间（毫秒）
     * @param maxSendFailures 允许的最大发送失败次数
     * @param kafkaTemplate Kafka消息发送模板
     * @param topic 消息主题
     * @since 1.0.0
     */
    public KafkaSseMessageSender(SseEmitterSessionManager sessionManager, long sendTimeoutMillis, int maxSendFailures,
                                 KafkaTemplate<Object, Object> kafkaTemplate, String topic) {
        super(sessionManager, sendTimeoutMillis, maxSendFailures);
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doPublish(SseMessage message) {
        try {
            kafkaTemplate.send(topic, message).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[doPublish][等待 Kafka 发送结果时被中断]", e);
        } catch (ExecutionException e) {
            log.error("[doPublish][发送消息({}) 到 Kafka 失败]", message, e);
        }
    }

}
