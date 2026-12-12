package com.ruoyi.framework.sse.core.session;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SSE 服务端主动断开连接的原因枚举，通过 close 事件下发 {@link #name()}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SseCloseReasonEnum {

    /**
     * 同一客户端重新连接，旧连接被替换。
     *
     * @since 1.0.0
     */
    REPLACED(false, "同一客户端重新连接，旧连接被替换"),
    /**
     * 客户端主动关闭。
     *
     * @since 1.0.0
     */
    CLIENT_CLOSE(false, "客户端主动关闭"),
    /**
     * 服务端停机，请重连其它节点。
     *
     * @since 1.0.0
     */
    SHUTDOWN(true, "服务端停机，请重连其它节点"),
    /**
     * 访问令牌已失效，请重新登录。
     *
     * @since 1.0.0
     */
    TOKEN_INVALID(false, "访问令牌已失效，请重新登录");

    /**
     * 客户端是否应该自动重连。
     *
     * @since 1.0.0
     */
    private final boolean reconnect;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private final String description;

}
