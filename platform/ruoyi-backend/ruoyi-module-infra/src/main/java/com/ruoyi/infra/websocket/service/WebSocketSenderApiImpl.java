package com.ruoyi.infra.websocket.service;

import com.ruoyi.infra.websocket.api.WebSocketSenderApi;

import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * WebSocket 发送器的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
public class WebSocketSenderApiImpl implements WebSocketSenderApi {

    /**
     * WebSocket消息发送器。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 ruoyi.websocket.enable 配置项，可以关闭 WebSocket 的功能，所以这里只能不强制注入
    private WebSocketMessageSender webSocketMessageSender;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(Integer userType, Long userId, String messageType, String messageContent) {
        if (webSocketMessageSender == null) {
            return;
        }
        webSocketMessageSender.send(userType, userId, messageType, messageContent);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(Integer userType, String messageType, String messageContent) {
        if (webSocketMessageSender == null) {
            return;
        }
        webSocketMessageSender.send(userType, messageType, messageContent);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(String sessionId, String messageType, String messageContent) {
        if (webSocketMessageSender == null) {
            return;
        }
        webSocketMessageSender.send(sessionId, messageType, messageContent);
    }

}
