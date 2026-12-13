package com.ruoyi.infra.websocket.message;

import lombok.Data;

/**
 * 示例：client -> server 发送消息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DemoSendMessage {

    /**
     * 发送给谁。
     * <p>
     * 如果为空，说明发送给所有人
     *
     * @since 1.0.0
     */
    private Long toUserId;
    /**
     * 内容。
     *
     * @since 1.0.0
     */
    private String text;

}
