package com.ruoyi.infra.sse.service;

import com.ruoyi.infra.sse.api.SseSenderApi;

import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * SSE 发送器的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
public class SseSenderApiImpl implements SseSenderApi {

    /**
     * SSE消息发送器。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 ruoyi.sse.enable 配置项默认关闭 SSE 的功能，所以这里只能不强制注入
    private SseMessageSender sseMessageSender;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(Integer userType, Long userId, String messageType, String messageContent) {
        if (sseMessageSender == null) {
            return;
        }
        sseMessageSender.send(userType, userId, messageType, messageContent);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(Integer userType, String messageType, String messageContent) {
        if (sseMessageSender == null) {
            return;
        }
        sseMessageSender.send(userType, messageType, messageContent);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void send(String connectionId, String messageType, String messageContent) {
        if (sseMessageSender == null) {
            return;
        }
        sseMessageSender.send(connectionId, messageType, messageContent);
    }

}
