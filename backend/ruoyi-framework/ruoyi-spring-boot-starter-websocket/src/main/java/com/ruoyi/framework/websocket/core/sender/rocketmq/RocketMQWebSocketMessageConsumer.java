package com.ruoyi.framework.websocket.core.sender.rocketmq;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;

/**
 * {@link RocketMQWebSocketMessage} 广播消息的消费者，真正把消息发送出去
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RocketMQMessageListener( // 重点：添加 @RocketMQMessageListener 注解，声明消费的 topic
        topic = "${ruoyi.websocket.sender-rocketmq.topic}",
        consumerGroup = "${ruoyi.websocket.sender-rocketmq.consumer-group}",
        messageModel = MessageModel.BROADCASTING // 设置为广播模式，保证每个实例都能收到消息
)
@RequiredArgsConstructor
public class RocketMQWebSocketMessageConsumer implements RocketMQListener<RocketMQWebSocketMessage> {

    /**
     * 基于RocketMQ的WebSocket发送器。
     *
     * @since 1.0.0
     */
    private final RocketMQWebSocketMessageSender rocketMQWebSocketMessageSender;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void onMessage(RocketMQWebSocketMessage message) {
        rocketMQWebSocketMessageSender.send(BeanUtils.toBean(message, WebSocketPushMessage.class));
    }

}
