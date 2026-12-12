package com.ruoyi.framework.websocket.core.sender;

import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.websocket.core.sender.local.LocalWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManagerImpl;
import com.ruoyi.framework.websocket.core.util.WebSocketFrameworkUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * {@link LocalWebSocketMessageSender} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LocalWebSocketMessageSenderTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private WebSocketSessionManagerImpl sessionManager;
    /**
     * 消息发送方。
     *
     * @since 1.0.0
     */
    private LocalWebSocketMessageSender sender;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new WebSocketSessionManagerImpl();
        sender = new LocalWebSocketMessageSender(sessionManager);
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
    }

    /**
     * 核对 send 在 legacySignatures 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_legacySignatures() throws IOException {
        WebSocketSession session = mockSession("s1", 1L, 1, 100L);
        sessionManager.addSession(session);
        TenantContextHolder.setTenantId(1L);

        // 调用：原有方法签名
        sender.send(1, 100L, "t1", "c1");
        sender.send(1, "t2", "c2");
        sender.send("s1", "t3", "c3");
        sender.sendObject(1, 100L, "t4", Map.of("k", "v"));
        verify(session, times(4)).sendMessage(any());
    }

    /**
     * 核对 send 在 legacyMessage 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_legacyMessage() throws IOException {
        // 准备参数：旧版本节点发出的消息，没有 eventId、tenantId
        WebSocketSession session = mockSession("s1", 1L, 1, 100L);
        sessionManager.addSession(session);
        TenantContextHolder.setTenantId(1L);
        WebSocketPushMessage legacy = new WebSocketPushMessage().setUserType(1).setUserId(100L).setMessageType("t");

        sender.send(legacy);
        // 断言：补本地 eventId，租户取自 MQ 租户拦截器恢复的上下文
        verify(session).sendMessage(any());
        assertEquals(1L, legacy.getTenantId());
        assertNotNull(legacy.getEventId());
    }

    /**
     * 核对 send 在 bySessionId 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_bySessionId() throws IOException {
        WebSocketSession session = mockSession("s1", 1L, 1, 100L);
        sessionManager.addSession(session);

        sender.send(message("E1").setSessionId("s1"));
        // 断言：下发的帧格式与原有 {type, content} 一致
        verify(session).sendMessage(argThat(m -> ((TextMessage) m).getPayload()
                .equals("{\"type\":\"demo-message-receive\",\"content\":\"{\\\"text\\\":\\\"hi\\\"}\"}")));
    }

    /**
     * 核对 send 在 bySessionIdOtherTenant 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_bySessionIdOtherTenant() throws IOException {
        WebSocketSession session = mockSession("s1", 1L, 1, 100L);
        sessionManager.addSession(session);

        sender.send(message("E1").setTenantId(2L).setSessionId("s1"));
        verify(session, never()).sendMessage(any());
    }

    /**
     * 核对 send 在 byUserId 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_byUserId() throws IOException {
        WebSocketSession s1 = mockSession("s1", 1L, 1, 100L);
        WebSocketSession s2 = mockSession("s2", 1L, 1, 100L);
        WebSocketSession other = mockSession("s3", 1L, 1, 200L);
        sessionManager.addSession(s1);
        sessionManager.addSession(s2);
        sessionManager.addSession(other);

        sender.send(message("E1").setTenantId(1L).setUserType(1).setUserId(100L));
        verify(s1).sendMessage(any());
        verify(s2).sendMessage(any());
        verify(other, never()).sendMessage(any());
    }

    /**
     * 核对 send 在 byUserType 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_byUserType() throws IOException {
        WebSocketSession tenant1 = mockSession("s1", 1L, 1, 100L);
        WebSocketSession tenant2 = mockSession("s2", 2L, 1, 200L);
        sessionManager.addSession(tenant1);
        sessionManager.addSession(tenant2);
        TenantContextHolder.setTenantId(2L); // 上下文租户与消息租户不同时，以消息租户为准

        sender.send(message("E1").setTenantId(1L).setUserType(1));
        verify(tenant1).sendMessage(any());
        verify(tenant2, never()).sendMessage(any());
        assertEquals(2L, TenantContextHolder.getTenantId()); // 上下文被恢复
    }

    /**
     * 核对 send 在 byUserTypeNullTenant 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_byUserTypeNullTenant() throws IOException {
        WebSocketSession tenant1 = mockSession("s1", 1L, 1, 100L);
        WebSocketSession tenant2 = mockSession("s2", 2L, 1, 200L);
        sessionManager.addSession(tenant1);
        sessionManager.addSession(tenant2);

        // 调用：租户为空，系统级广播
        sender.send(message("E1").setUserType(1));
        verify(tenant1).sendMessage(any());
        verify(tenant2).sendMessage(any());
    }

    /**
     * 核对 send 在 sessionClosedOrFailed 场景下的调用参数与执行次数。
     *
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_sessionClosedOrFailed() throws IOException {
        WebSocketSession closed = mockSession("s1", 1L, 1, 100L);
        when(closed.isOpen()).thenReturn(false);
        WebSocketSession broken = mockSession("s2", 1L, 1, 100L);
        doThrow(new IOException("broken")).when(broken).sendMessage(any());
        WebSocketSession healthy = mockSession("s3", 1L, 1, 100L);
        sessionManager.addSession(closed);
        sessionManager.addSession(broken);
        sessionManager.addSession(healthy);

        sender.send(message("E1").setTenantId(1L).setUserType(1).setUserId(100L));
        // 断言：跳过已关闭的连接，发送异常不影响其它连接
        verify(closed, never()).sendMessage(any());
        verify(healthy).sendMessage(any());
    }

    /**
     * 模拟会话。
     *
     * @param id 编号
     * @param tenantId 租户编号
     * @param userType 用户类型
     * @param userId 用户编号
     * @return 按当前测试场景配置的 WebSocketSession 模拟对象
     * @since 1.0.0
     */
    static WebSocketSession mockSession(String id, Long tenantId, Integer userType, Long userId) {
        WebSocketSession session = mock(WebSocketSession.class);
        ConcurrentHashMap<String, Object> attributes = new ConcurrentHashMap<>();
        WebSocketFrameworkUtils.setLoginUser(new LoginUser().setId(userId).setUserType(userType).setTenantId(tenantId), attributes);
        when(session.getId()).thenReturn(id);
        when(session.getAttributes()).thenReturn(attributes);
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    /**
     * 指定校验失败时的提示信息。
     *
     * @param eventId 事件编号
     * @return WebSocket 本节点投递的消息
     * @since 1.0.0
     */
    private static WebSocketPushMessage message(String eventId) {
        return new WebSocketPushMessage().setEventId(eventId).setMessageType("demo-message-receive")
                .setMessageContent("{\"text\":\"hi\"}");
    }

}
