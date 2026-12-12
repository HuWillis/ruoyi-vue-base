package com.ruoyi.framework.websocket.core.sender.redis;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessageListener;
import lombok.RequiredArgsConstructor;

/**
 * {@link RedisWebSocketMessage} 广播消息的消费者，真正把消息发送出去
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class RedisWebSocketMessageConsumer extends AbstractRedisChannelMessageListener<RedisWebSocketMessage> {

    /**
     * 基于Redis的WebSocket发送器。
     *
     * @since 1.0.0
     */
    private final RedisWebSocketMessageSender redisWebSocketMessageSender;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void onMessage(RedisWebSocketMessage message) {
        redisWebSocketMessageSender.send(BeanUtils.toBean(message, WebSocketPushMessage.class));
    }

}
