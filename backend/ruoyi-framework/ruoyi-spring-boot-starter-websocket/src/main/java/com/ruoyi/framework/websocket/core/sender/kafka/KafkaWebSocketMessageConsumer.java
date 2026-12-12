package com.ruoyi.framework.websocket.core.sender.kafka;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * {@link KafkaWebSocketMessage} 广播消息的消费者，真正把消息发送出去
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class KafkaWebSocketMessageConsumer {

    /**
     * 基于Kafka的WebSocket发送器。
     *
     * @since 1.0.0
     */
    private final KafkaWebSocketMessageSender kafkaWebSocketMessageSender;

    /**
     * 接收并处理推送的消息。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    @KafkaListener(
            topics = "${ruoyi.websocket.sender-kafka.topic}",
            // 在 Group 上，使用 UUID 生成其后缀。这样，启动的 Consumer 的 Group 不同，以达到广播消费的目的
            groupId = "${ruoyi.websocket.sender-kafka.consumer-group}" + "-" + "#{T(java.util.UUID).randomUUID()}")
    public void onMessage(KafkaWebSocketMessage message) {
        kafkaWebSocketMessageSender.send(BeanUtils.toBean(message, WebSocketPushMessage.class));
    }

}
