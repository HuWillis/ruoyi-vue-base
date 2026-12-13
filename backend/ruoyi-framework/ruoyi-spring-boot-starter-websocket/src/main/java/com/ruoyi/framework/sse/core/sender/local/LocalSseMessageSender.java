package com.ruoyi.framework.sse.core.sender.local;

import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;

/**
 * 本地的 {@link SseMessageSender} 实现类。
 * <p>
 * 注意：仅仅适合单机场景！！！
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LocalSseMessageSender extends SseMessageSender {

    /**
     * 创建 LocalSseMessageSender 实例并初始化会话管理器、发送超时时间（毫秒）
     *
     * @param sessionManager SSE 连接管理器
     * @param sendTimeoutMillis 发送超时时间（毫秒）
     * @param maxSendFailures 允许的最大发送失败次数
     * @since 1.0.0
     */
    public LocalSseMessageSender(SseEmitterSessionManager sessionManager, long sendTimeoutMillis, int maxSendFailures) {
        super(sessionManager, sendTimeoutMillis, maxSendFailures);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doPublish(SseMessage message) {
        deliver(message);
    }

}
