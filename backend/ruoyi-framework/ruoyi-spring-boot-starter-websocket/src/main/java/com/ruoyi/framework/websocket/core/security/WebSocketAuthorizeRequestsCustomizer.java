package com.ruoyi.framework.websocket.core.security;

import com.ruoyi.framework.security.config.AuthorizeRequestsCustomizer;
import com.ruoyi.framework.websocket.config.WebSocketProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * WebSocket 的权限自定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class WebSocketAuthorizeRequestsCustomizer extends AuthorizeRequestsCustomizer {

    /**
     * WebSocket 配置项。
     *
     * @since 1.0.0
     */
    private final WebSocketProperties webSocketProperties;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.requestMatchers(webSocketProperties.getPath()).permitAll();
    }

}
