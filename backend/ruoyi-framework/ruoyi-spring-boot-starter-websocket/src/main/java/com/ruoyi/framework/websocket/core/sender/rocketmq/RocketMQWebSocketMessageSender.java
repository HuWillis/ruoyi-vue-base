package com.ruoyi.framework.websocket.core.sender.rocketmq;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.websocket.core.sender.WebSocketPushMessage;
import com.ruoyi.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

/**
 * 基于 RocketMQ 的 {@link WebSocketMessageSender} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class RocketMQWebSocketMessageSender extends AbstractWebSocketMessageSender {

    /**
     * RocketMQ消息发送模板。
     *
     * @since 1.0.0
     */
    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 消息主题。
     *
     * @since 1.0.0
     */
    private final String topic;

    /**
     * 创建 RocketMQWebSocketMessageSender 实例并初始化会话管理器、RocketMQ消息发送模板。
     *
     * @param sessionManager 会话管理器
     * @param rocketMQTemplate RocketMQ消息发送模板
     * @param topic 消息主题
     * @since 1.0.0
     */
    public RocketMQWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                          RocketMQTemplate rocketMQTemplate,
                                          String topic) {
        super(sessionManager);
        this.rocketMQTemplate = rocketMQTemplate;
        this.topic = topic;
    }

    /**
     * 通过 RocketMQ 广播消息。
     *
     * @param message 消息
     * @since 1.0.0
     */
    @Override
    protected void doPublish(WebSocketPushMessage message) {
        RocketMQWebSocketMessage mqMessage = BeanUtils.toBean(message, RocketMQWebSocketMessage.class);
        rocketMQTemplate.syncSend(topic, mqMessage);
    }

}
