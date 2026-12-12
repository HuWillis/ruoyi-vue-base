package com.ruoyi.framework.websocket.core.security;

import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.websocket.core.util.WebSocketFrameworkUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.socket.WebSocketHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * {@link LoginUserHandshakeInterceptor} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LoginUserHandshakeInterceptorTest {

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 校验登录信息并建立认证状态。
     *
     * @since 1.0.0
     */
    private static void login() {
        LoginUser loginUser = new LoginUser().setId(100L).setUserType(1).setTenantId(1L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, Collections.emptyList()));
    }

    /**
     * 验证 beforeHandshake 在 notLogin 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testBeforeHandshake_notLogin() {
        Map<String, Object> attributes = new HashMap<>();

        boolean result = new LoginUserHandshakeInterceptor().beforeHandshake(
                new ServletServerHttpRequest(new MockHttpServletRequest()),
                new ServletServerHttpResponse(new MockHttpServletResponse()), mock(WebSocketHandler.class), attributes);
        assertFalse(result);
        assertTrue(attributes.isEmpty());
    }

    /**
     * 验证 beforeHandshake 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testBeforeHandshake_success() {
        // mock 方法：登录用户
        login();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("clientId", "tab-1");
        Map<String, Object> attributes = new HashMap<>();

        boolean result = new LoginUserHandshakeInterceptor().beforeHandshake(
                new ServletServerHttpRequest(request), new ServletServerHttpResponse(new MockHttpServletResponse()),
                mock(WebSocketHandler.class), attributes);
        assertTrue(result);
        assertEquals(100L, ((LoginUser) attributes.get(WebSocketFrameworkUtils.ATTRIBUTE_LOGIN_USER)).getId());
        assertEquals("tab-1", attributes.get(WebSocketFrameworkUtils.ATTRIBUTE_CLIENT_ID));
    }

    /**
     * 验证 beforeHandshake 在 invalidClientId 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testBeforeHandshake_invalidClientId() {
        // mock 方法：登录用户
        login();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("clientId", "bad id");
        Map<String, Object> attributes = new HashMap<>();

        boolean result = new LoginUserHandshakeInterceptor().beforeHandshake(new ServletServerHttpRequest(request),
                new ServletServerHttpResponse(new MockHttpServletResponse()), mock(WebSocketHandler.class), attributes);
        // 断言：非法 clientId 被忽略，不影响握手
        assertTrue(result);
        assertNull(attributes.get(WebSocketFrameworkUtils.ATTRIBUTE_CLIENT_ID));
    }

}
