package com.ruoyi.framework.mq.redis.core.stream;

import com.ruoyi.framework.mq.redis.core.message.AbstractRedisMessage;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Redis Stream Message 抽象类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public abstract class AbstractRedisStreamMessage extends AbstractRedisMessage {

    /**
     * 获取 Redis Stream Key，默认使用类名。
     *
     * @return Channel
     * @since 1.0.0
     */
    @JsonIgnore // 避免序列化
    public String getStreamKey() {
        return getClass().getSimpleName();
    }

}
