package com.ruoyi.framework.mq.redis.core.pubsub;

import cn.hutool.core.util.TypeUtil;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.mq.redis.core.interceptor.RedisMessageInterceptor;
import com.ruoyi.framework.mq.redis.core.message.AbstractRedisMessage;
import io.opentelemetry.context.Scope;
import lombok.Setter;
import lombok.SneakyThrows;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Redis Pub/Sub 监听器抽象类，用于实现广播消费。
 *
 * @param <T> 消息类型。一定要填写噢，不然会报错
 * @author HuWillis
 * @since 1.0.0
 */
public abstract class AbstractRedisChannelMessageListener<T extends AbstractRedisChannelMessage> implements MessageListener {

    /**
     * 消息类型。
     *
     * @since 1.0.0
     */
    private final Class<T> messageType;
    /**
     * Redis Channel。
     *
     * @since 1.0.0
     */
    private final String channel;
    /**
     * RedisMQTemplate。
     *
     * @since 1.0.0
     */
    @Setter
    private RedisMQTemplate redisMQTemplate;

    /**
     * 创建 AbstractRedisChannelMessageListener 实例。
     *
     * @since 1.0.0
     */
    @SneakyThrows
    protected AbstractRedisChannelMessageListener() {
        this.messageType = getMessageClass();
        this.channel = messageType.getDeclaredConstructor().newInstance().getChannel();
    }

    /**
     * 获取 Sub 订阅的 Redis Channel 通道。
     *
     * @return channel
     * @since 1.0.0
     */
    public final String getChannel() {
        return channel;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public final void onMessage(Message message, byte[] bytes) {
        T messageObj = JsonUtils.parseObject(message.getBody(), messageType);
        try (Scope ignored = redisMQTemplate.openConsumerScope(messageObj)) {
            try {
                consumeMessageBefore(messageObj);
                this.onMessage(messageObj);
            } finally {
                consumeMessageAfter(messageObj);
            }
        }
    }

    /**
     * 处理消息。
     *
     * @param message 消息
     * @since 1.0.0
     */
    public abstract void onMessage(T message);

    /**
     * 通过解析类上的泛型，获取消息类型。
     *
     * @return 消息类型
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private Class<T> getMessageClass() {
        Type type = TypeUtil.getTypeArgument(getClass(), 0);
        if (type == null) {
            throw new IllegalStateException(String.format("类型(%s) 需要设置消息类型", getClass().getName()));
        }
        return (Class<T>) type;
    }

    /**
     * 消费消息前准备处理上下文。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    private void consumeMessageBefore(AbstractRedisMessage message) {
        assert redisMQTemplate != null;
        List<RedisMessageInterceptor> interceptors = redisMQTemplate.getInterceptors();
        // 正序
        interceptors.forEach(interceptor -> interceptor.consumeMessageBefore(message));
    }

    /**
     * 消费消息后清理处理上下文。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    private void consumeMessageAfter(AbstractRedisMessage message) {
        assert redisMQTemplate != null;
        List<RedisMessageInterceptor> interceptors = redisMQTemplate.getInterceptors();
        // 倒序
        for (int i = interceptors.size() - 1; i >= 0; i--) {
            interceptors.get(i).consumeMessageAfter(message);
        }
    }

}
