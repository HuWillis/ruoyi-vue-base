package com.ruoyi.framework.sse.core.message;

import lombok.Data;

/**
 * SSE 的消息。
 * <p>
 * 本节点投递，以及 RocketMQ、Kafka、RabbitMQ 广播时使用；Redis 广播时包装为 RedisSseMessage
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SseMessage {

    /**
     * SSE 连接编号，以 sse: 开头。
     *
     * @since 1.0.0
     */
    private String connectionId;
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
     * 消息类型，作为 SSE 的 event 名。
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
     *
     * @since 1.0.0
     */
    private String eventId;
    /**
     * 租户编号，为空表示系统级消息，不按租户过滤。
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
