package com.ruoyi.framework.websocket.core.sender.redis;

import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;
import lombok.extern.slf4j.Slf4j;

/**
 * 基于 Redis 的 {@link WebSocketMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class RedisWebSocketMessageSender extends AbstractWebSocketMessageSender {

    /**
     * Redis MQ 操作模板类。
     *
     * @since 1.0.0
     */
    private final RedisMQTemplate redisMQTemplate;

    /**
     * 创建 RedisWebSocketMessageSender 实例并初始化会话管理器、RedisMQ模板。
     *
     * @param sessionManager 会话管理器
     * @param redisMQTemplate Redis MQ 操作模板类
     * @since 1.0.0
     */
    public RedisWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                       RedisMQTemplate redisMQTemplate) {
        super(sessionManager);
        this.redisMQTemplate = redisMQTemplate;
    }

    /**
     * 通过 Redis 广播消息。
     *
     * @param message 消息
     * @since 1.0.0
     */
    @Override
    protected void doPublish(WebSocketPushMessage message) {
        RedisWebSocketMessage mqMessage = BeanUtils.toBean(message, RedisWebSocketMessage.class);
        redisMQTemplate.send(mqMessage);
    }

}
