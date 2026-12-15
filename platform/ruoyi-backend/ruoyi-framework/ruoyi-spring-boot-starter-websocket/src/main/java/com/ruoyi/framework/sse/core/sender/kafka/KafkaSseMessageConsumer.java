package com.ruoyi.framework.sse.core.sender.kafka;

import com.ruoyi.framework.sse.core.message.SseMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * {@link SseMessage} 的 Kafka 广播消息的消费者，投递到本节点的 SSE 连接
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class KafkaSseMessageConsumer {

    /**
     * KafkaSSE消息发送器。
     *
     * @since 1.0.0
     */
    private final KafkaSseMessageSender kafkaSseMessageSender;

    /**
     * 接收并处理推送的消息。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    @KafkaListener(
            topics = "${ruoyi.sse.sender-kafka.topic}",
            // 在 Group 上，使用 UUID 生成其后缀。这样，启动的 Consumer 的 Group 不同，以达到广播消费的目的
            groupId = "${ruoyi.sse.sender-kafka.consumer-group}" + "-" + "#{T(java.util.UUID).randomUUID()}")
    public void onMessage(SseMessage message) {
        kafkaSseMessageSender.deliver(message);
    }

}
