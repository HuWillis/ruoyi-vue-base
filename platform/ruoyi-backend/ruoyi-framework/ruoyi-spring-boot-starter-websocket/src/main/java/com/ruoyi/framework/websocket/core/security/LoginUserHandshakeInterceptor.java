package com.ruoyi.framework.websocket.core.security;

import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.filter.TokenAuthenticationFilter;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.websocket.core.util.WebSocketFrameworkUtils;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * 登录用户的 {@link HandshakeInterceptor} 实现类。
 * <p>
 * 流程如下：
 * 1. 前端连接 websocket 时，会通过拼接 ?token={token} 到 ws:// 连接后，这样它可以被 {@link TokenAuthenticationFilter} 所认证通过
 * 2. {@link LoginUserHandshakeInterceptor} 负责把 {@link LoginUser} 添加到 {@link WebSocketSession} 中
 * 3. 可选拼接 {@code &clientId={clientId}}，同一客户端重连时替换旧连接
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LoginUserHandshakeInterceptor implements HandshakeInterceptor {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean beforeHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                                   @NonNull WebSocketHandler wsHandler, @NonNull Map<String, Object> attributes) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser == null) {
            return false;
        }
        WebSocketFrameworkUtils.setLoginUser(loginUser, attributes);
        WebSocketFrameworkUtils.setClientId(getClientId(request), attributes);
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                               @NonNull WebSocketHandler wsHandler, Exception exception) {
        // do nothing
    }

    /**
     * 获取客户端标识。
     *
     * @param request 请求对象
     * @return 客户端标识，未匹配时为 null
     * @since 1.0.0
     */
    private static String getClientId(ServerHttpRequest request) {
        if (!(request instanceof ServletServerHttpRequest)) {
            return null;
        }
        ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
        String clientId = servletRequest.getServletRequest().getParameter(WebSocketFrameworkUtils.PARAMETER_CLIENT_ID);
        return WebSocketFrameworkUtils.isValidClientId(clientId) ? clientId : null;
    }

}
