package com.ruoyi.framework.websocket.core.message;

import com.ruoyi.framework.websocket.core.listener.WebSocketMessageListener;
import lombok.Data;

import java.io.Serializable;

/**
 * JSON 格式的 WebSocket 消息帧。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class JsonWebSocketMessage implements Serializable {

    /**
     * 消息类型。
     * <p>
     * 目的：用于分发到对应的 {@link WebSocketMessageListener} 实现类
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 消息内容。
     * <p>
     * 要求 JSON 对象
     *
     * @since 1.0.0
     */
    private String content;

}
