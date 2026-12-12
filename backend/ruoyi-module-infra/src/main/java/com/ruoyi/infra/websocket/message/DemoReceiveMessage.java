package com.ruoyi.infra.websocket.message;

import lombok.Data;

/**
 * 示例：server -> client 同步消息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DemoReceiveMessage {

    /**
     * 接收人的编号。
     *
     * @since 1.0.0
     */
    private Long fromUserId;
    /**
     * 内容。
     *
     * @since 1.0.0
     */
    private String text;

    /**
     * 是否单聊。
     *
     * @since 1.0.0
     */
    private Boolean single;

}
