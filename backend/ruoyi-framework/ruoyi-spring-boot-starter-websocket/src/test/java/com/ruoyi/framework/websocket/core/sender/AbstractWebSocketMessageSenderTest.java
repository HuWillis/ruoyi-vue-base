package com.ruoyi.framework.websocket.core.sender;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.websocket.core.sender.local.LocalWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManagerImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.WebSocketSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * {@link AbstractWebSocketMessageSender} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class AbstractWebSocketMessageSenderTest {

    /**
     * 会话。
     *
     * @since 1.0.0
     */
    private WebSocketSession session;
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
        WebSocketSessionManagerImpl sessionManager = new WebSocketSessionManagerImpl();
        session = LocalWebSocketMessageSenderTest.mockSession("s1", 1L, 1, 100L);
        sessionManager.addSession(session);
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
     * 验证 publish 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testPublish_success() throws Exception {
        TenantContextHolder.setTenantId(1L);
        WebSocketPushMessage message = new WebSocketPushMessage().setUserType(1).setUserId(100L).setMessageType("t");

        sender.publish(message);
        // 断言：补全 eventId、tenantId、timestamp
        verify(session).sendMessage(any());
        assertNotNull(message.getEventId());
        assertEquals(1L, message.getTenantId());
        assertNotNull(message.getTimestamp());
    }

    /**
     * 核对 publish 在 withEventId 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testPublish_withEventId() {
        WebSocketPushMessage message = new WebSocketPushMessage().setEventId("E1").setUserType(1);

        sender.publish(message);
        assertEquals("E1", message.getEventId());
    }

    /**
     * 验证 send 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSend_success() throws Exception {
        TenantContextHolder.setTenantId(1L);

        String eventId1 = sender.send(null, 1, 100L, "t", "c");
        String eventId2 = sender.send(null, 1, 100L, "t", "c");
        // 断言：每条消息生成新的 eventId
        assertNotNull(eventId1);
        assertNotEquals(eventId1, eventId2);
        verify(session, times(2)).sendMessage(any());
    }

}
