package com.ruoyi.framework.mq.redis.core.interceptor;

import com.ruoyi.framework.mq.redis.core.message.AbstractRedisMessage;

/**
 * {@link AbstractRedisMessage} 消息拦截器
 * <p>
 * 通过拦截器，作为插件机制，实现拓展。
 * 例如，多租户场景下的 MQ 消息处理
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface RedisMessageInterceptor {

    /**
     * 发送消息前执行预处理。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    default void sendMessageBefore(AbstractRedisMessage message) {
    }

    /**
     * 发送消息后处理发送上下文。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    default void sendMessageAfter(AbstractRedisMessage message) {
    }

    /**
     * 消费消息前准备处理上下文。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    default void consumeMessageBefore(AbstractRedisMessage message) {
    }

    /**
     * 消费消息后清理处理上下文。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    default void consumeMessageAfter(AbstractRedisMessage message) {
    }

}
