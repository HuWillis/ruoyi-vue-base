package com.ruoyi.framework.websocket.core.session;

import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.websocket.core.util.WebSocketFrameworkUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * {@link WebSocketSessionHandlerDecorator} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class WebSocketSessionHandlerDecoratorTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private WebSocketSessionManagerImpl sessionManager;
    /**
     * 装饰器。
     *
     * @since 1.0.0
     */
    private WebSocketSessionHandlerDecorator decorator;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new WebSocketSessionManagerImpl();
        decorator = new WebSocketSessionHandlerDecorator(mock(WebSocketHandler.class), sessionManager);
    }

    /**
     * 模拟会话。
     *
     * @param id 编号
     * @param userId 用户编号
     * @param clientId 客户端标识
     * @return 按当前测试场景配置的 WebSocketSession 模拟对象
     * @since 1.0.0
     */
    private static WebSocketSession mockSession(String id, Long userId, String clientId) {
        return mockSession(id, 1L, userId, clientId);
    }

    /**
     * 模拟会话。
     *
     * @param id 编号
     * @param tenantId 租户编号
     * @param userId 用户编号
     * @param clientId 客户端标识
     * @return 按当前测试场景配置的 WebSocketSession 模拟对象
     * @since 1.0.0
     */
    private static WebSocketSession mockSession(String id, Long tenantId, Long userId, String clientId) {
        WebSocketSession session = mock(WebSocketSession.class);
        ConcurrentHashMap<String, Object> attributes = new ConcurrentHashMap<>();
        WebSocketFrameworkUtils.setLoginUser(new LoginUser().setId(userId).setUserType(1).setTenantId(tenantId), attributes);
        WebSocketFrameworkUtils.setClientId(clientId, attributes);
        when(session.getId()).thenReturn(id);
        when(session.getAttributes()).thenReturn(attributes);
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    /**
     * 验证 afterConnectionEstablished 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAfterConnectionEstablished_success() {
        WebSocketSession session = mockSession("s1", 100L, null);

        decorator.afterConnectionEstablished(session);
        assertNotNull(sessionManager.getSession("s1"));
        assertEquals(1, sessionManager.getSessionList(1, 100L).size());
    }

    /**
     * 验证 afterConnectionEstablished 在 sameClientId 场景下的空值结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testAfterConnectionEstablished_sameClientId() throws Exception {
        WebSocketSession old = mockSession("s1", 100L, "tab-1");
        WebSocketSession newer = mockSession("s2", 100L, "tab-1");

        decorator.afterConnectionEstablished(old);
        decorator.afterConnectionEstablished(newer);
        // 断言：旧连接以 REPLACED 关闭
        verify(old).close(argThat((CloseStatus status) -> status.getCode() == 4001 && "REPLACED".equals(status.getReason())));
        assertNull(sessionManager.getSession("s1"));
        assertNotNull(sessionManager.getSession("s2"));
        assertEquals(1, sessionManager.getSessionList(1, 100L).size());
    }

    /**
     * 核对 afterConnectionEstablished 在 differentClientId 场景下的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testAfterConnectionEstablished_differentClientId() throws Exception {
        WebSocketSession tab1 = mockSession("s1", 100L, "tab-1");
        WebSocketSession tab2 = mockSession("s2", 100L, "tab-2");
        WebSocketSession otherTenant = mockSession("s3", 2L, 100L, "tab-1");
        WebSocketSession noClientId = mockSession("s4", 100L, null);

        decorator.afterConnectionEstablished(tab1);
        decorator.afterConnectionEstablished(tab2);
        decorator.afterConnectionEstablished(otherTenant);
        decorator.afterConnectionEstablished(noClientId);
        // 断言：只替换同租户、同用户、同 clientId 的连接
        verify(tab1, never()).close(any());
        verify(tab2, never()).close(any());
        assertEquals(4, sessionManager.getSessionList(1, 100L).size());
    }

    /**
     * 验证 afterConnectionClosed 在 idempotent 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAfterConnectionClosed_idempotent() {
        WebSocketSession session = mockSession("s1", 100L, null);
        decorator.afterConnectionEstablished(session);

        decorator.afterConnectionClosed(session, CloseStatus.NORMAL);
        assertDoesNotThrow(() -> decorator.afterConnectionClosed(session, CloseStatus.NORMAL));
        assertNull(sessionManager.getSession("s1"));
        assertTrue(sessionManager.getSessionList(1, 100L).isEmpty());
    }

}
