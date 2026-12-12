package com.ruoyi.infra.websocket.api;

import com.ruoyi.infra.websocket.service.WebSocketSenderApiImpl;

import cn.hutool.core.util.ReflectUtil;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.framework.websocket.core.sender.WebSocketMessageSender;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * {@link WebSocketSenderApiImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class WebSocketSenderApiImplTest extends BaseMockitoUnitTest {

    /**
     * WebSocket发送器接口。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private WebSocketSenderApiImpl webSocketSenderApi;

    /**
     * WebSocket消息发送器。
     *
     * @since 1.0.0
     */
    @Mock
    private WebSocketMessageSender webSocketMessageSender;

    /**
     * 验证 send 在 senderAbsent_skipsAllOverloads 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testSend_senderAbsent_skipsAllOverloads() {
        Integer userType = 1;
        Long userId = 2L;
        String sessionId = "session";
        String messageType = "notice";
        String messageContent = "content";
        // mock 关闭 WebSocket 后，可选的发送器未注入
        ReflectUtil.setFieldValue(webSocketSenderApi, "webSocketMessageSender", null);

        // 调用、断言
        assertDoesNotThrow(() -> {
            webSocketSenderApi.send(userType, userId, messageType, messageContent);
            webSocketSenderApi.send(userType, messageType, messageContent);
            webSocketSenderApi.send(sessionId, messageType, messageContent);
        });
        verifyNoInteractions(webSocketMessageSender);
    }

    /**
     * 核对 send 在 senderPresent_delegatesAllOverloads 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSend_senderPresent_delegatesAllOverloads() {
        Integer userType = 1;
        Long userId = 2L;
        String sessionId = "session";
        String messageType = "notice";
        String messageContent = "content";

        webSocketSenderApi.send(userType, userId, messageType, messageContent);
        webSocketSenderApi.send(userType, messageType, messageContent);
        webSocketSenderApi.send(sessionId, messageType, messageContent);
        verify(webSocketMessageSender).send(userType, userId, messageType, messageContent);
        verify(webSocketMessageSender).send(userType, messageType, messageContent);
        verify(webSocketMessageSender).send(sessionId, messageType, messageContent);
        verifyNoMoreInteractions(webSocketMessageSender);
    }

}
