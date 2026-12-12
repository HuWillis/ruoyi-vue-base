package com.ruoyi.framework.sse.core.sender.redis;

import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessageListener;
import lombok.RequiredArgsConstructor;

/**
 * {@link RedisSseMessage} 广播消息的消费者，投递到本节点的 SSE 连接
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class RedisSseMessageConsumer extends AbstractRedisChannelMessageListener<RedisSseMessage> {

    /**
     * RedisSSE消息发送器。
     *
     * @since 1.0.0
     */
    private final RedisSseMessageSender redisSseMessageSender;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void onMessage(RedisSseMessage message) {
        redisSseMessageSender.deliver(message.getMessage());
    }

}
