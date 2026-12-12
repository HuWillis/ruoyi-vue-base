package com.ruoyi.framework.websocket.core.sender.rabbitmq;

import lombok.Data;

import java.io.Serializable;

/**
 * RabbitMQ 广播 WebSocket 的消息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class RabbitMQWebSocketMessage implements Serializable {

    /**
     * Session 编号。
     *
     * @since 1.0.0
     */
    private String sessionId;
    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;

    /**
     * 消息类型。
     *
     * @since 1.0.0
     */
    private String messageType;
    /**
     * 消息内容。
     *
     * @since 1.0.0
     */
    private String messageContent;

    /**
     * 事件编号。
     *
     * @since 1.0.0
     */
    private String eventId;
    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    private Long tenantId;
    /**
     * 发送时间，单位：毫秒。
     *
     * @since 1.0.0
     */
    private Long timestamp;

}
