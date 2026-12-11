package com.ruoyi.framework.websocket.core.sender.redis;

import com.ruoyi.framework.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessageListener;
import lombok.RequiredArgsConstructor;

/**
 * {@link RedisWebSocketMessage} 广播消息的消费者，真正把消息发送出去
 *
 * @author 芋道源码
 */
@RequiredArgsConstructor
public class RedisWebSocketMessageConsumer extends AbstractRedisChannelMessageListener<RedisWebSocketMessage> {

    private final RedisWebSocketMessageSender redisWebSocketMessageSender;

    @Override
    public void onMessage(RedisWebSocketMessage message) {
        redisWebSocketMessageSender.send(BeanUtils.toBean(message, WebSocketPushMessage.class));
    }

}
