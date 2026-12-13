package com.ruoyi.framework.websocket.core.sender;

import lombok.Data;

/**
 * WebSocket 本节点投递的消息。
 * <p>
 * 字段与 Redis、RocketMQ、Kafka、RabbitMQ 广播消息保持一致，便于相互转换
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class WebSocketPushMessage {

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
     * 事件编号，发送端生成一次，集群各节点共用，用于日志排查、前端识别。
     * <p>
     * 为空时（旧版本消息），消费端补一个本地编号
     *
     * @since 1.0.0
     */
    private String eventId;
    /**
     * 租户编号。
     * <p>
     * 为空表示系统级消息，不按租户过滤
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
