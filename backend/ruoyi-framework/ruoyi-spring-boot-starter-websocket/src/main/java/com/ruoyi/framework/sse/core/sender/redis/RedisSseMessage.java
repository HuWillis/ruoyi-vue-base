package com.ruoyi.framework.sse.core.sender.redis;

import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessage;
import com.ruoyi.framework.sse.core.message.SseMessage;
import lombok.Data;

/**
 * Redis 广播 SSE 的消息。
 * <p>
 * Channel 默认使用类名，与 WebSocket 的 RedisWebSocketMessage 天然隔离
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class RedisSseMessage extends AbstractRedisChannelMessage {

    /**
     * SSE 的消息。
     *
     * @since 1.0.0
     */
    private SseMessage message;

}
