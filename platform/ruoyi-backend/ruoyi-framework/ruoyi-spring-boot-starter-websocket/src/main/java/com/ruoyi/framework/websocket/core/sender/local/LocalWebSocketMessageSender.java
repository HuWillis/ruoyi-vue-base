package com.ruoyi.framework.websocket.core.sender.local;

import com.ruoyi.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;

/**
 * 本地的 {@link WebSocketMessageSender} 实现类。
 * <p>
 * 注意：仅仅适合单机场景！！！
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LocalWebSocketMessageSender extends AbstractWebSocketMessageSender {

    /**
     * 创建 LocalWebSocketMessageSender 实例并初始化会话管理器。
     *
     * @param sessionManager 会话管理器
     * @since 1.0.0
     */
    public LocalWebSocketMessageSender(WebSocketSessionManager sessionManager) {
        super(sessionManager);
    }

}
