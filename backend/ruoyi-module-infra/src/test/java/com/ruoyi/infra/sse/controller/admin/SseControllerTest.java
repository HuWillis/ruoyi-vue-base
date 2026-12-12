package com.ruoyi.infra.sse.controller.admin;

import cn.hutool.core.util.ReflectUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.sse.config.SseProperties;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.framework.websocket.config.WebSocketProperties;
import com.ruoyi.infra.sse.model.vo.SseConfigRespVO;
import com.ruoyi.infra.sse.model.vo.SseDemoSendReqVO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.NOT_IMPLEMENTED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

/**
 * {@link AdminSseController} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseControllerTest extends BaseMockitoUnitTest {

    /**
     * SSE控制器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private AdminSseController sseController;

    /**
     * SSE消息发送器。
     *
     * @since 1.0.0
     */
    @Mock
    private SseMessageSender sseMessageSender;

    /**
     * 验证 getSseConfig 在 disabled 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSseConfig_disabled() {
        // mock 方法：WebSocket、SSE 都关闭
        ReflectUtil.setFieldValue(sseController, "sseMessageSender", null);

        SseConfigRespVO config = sseController.getSseConfig().getData();
        assertFalse(config.getWebsocketEnabled());
        assertFalse(config.getSseEnabled());
        assertNull(config.getSsePath());
        assertNull(config.getSseHeartbeatInterval());
    }

    /**
     * 验证 getSseConfig 在 enabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSseConfig_enabled() {
        // mock 方法：WebSocket、SSE 都开启
        SseProperties sseProperties = new SseProperties();
        sseProperties.setPath("/infra/sse2");
        ReflectUtil.setFieldValue(sseController, "sseProperties", sseProperties);
        ReflectUtil.setFieldValue(sseController, "webSocketProperties", new WebSocketProperties());

        SseConfigRespVO config = sseController.getSseConfig().getData();
        assertTrue(config.getWebsocketEnabled());
        assertTrue(config.getSseEnabled());
        assertEquals("/infra/sse2", config.getSsePath());
        assertEquals(25000L, config.getSseHeartbeatInterval());
        assertEquals(5000L, config.getSseRetryInterval());
    }

    /**
     * 验证 sendDemoMessage 在 toUser 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendDemoMessage_toUser() {
        SseDemoSendReqVO reqVO = new SseDemoSendReqVO();
        reqVO.setToUserId(1L);
        reqVO.setText("hello");
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        when(sseMessageSender.send(isNull(), eq(UserTypeEnum.ADMIN.getValue()), eq(1L),
                eq(AdminSseController.DEMO_MESSAGE_TYPE), contentCaptor.capture())).thenReturn("event-1");

        CommonResult<String> result = sseController.sendDemoMessage(reqVO);
        assertEquals("event-1", result.getData());
        assertTrue(contentCaptor.getValue().contains("\"text\":\"hello\""));
        assertTrue(contentCaptor.getValue().contains("\"single\":true"));
    }

    /**
     * 核对 sendDemoMessage 在 allAdmins 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendDemoMessage_allAdmins() {
        SseDemoSendReqVO reqVO = new SseDemoSendReqVO();
        reqVO.setText("hello");
        when(sseMessageSender.send(isNull(), eq(UserTypeEnum.ADMIN.getValue()), isNull(),
                eq(AdminSseController.DEMO_MESSAGE_TYPE), contains("\"single\":false"))).thenReturn("event-2");

        CommonResult<String> result = sseController.sendDemoMessage(reqVO);
        assertEquals("event-2", result.getData());
    }

    /**
     * 验证 sendDemoMessage 在异常分支抛出 ServiceException。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendDemoMessage_sseDisabled() {
        SseDemoSendReqVO reqVO = new SseDemoSendReqVO();
        reqVO.setText("hello");
        // mock 方法：SSE 关闭
        ReflectUtil.setFieldValue(sseController, "sseMessageSender", null);

        ServiceException ex = assertThrows(ServiceException.class, () -> sseController.sendDemoMessage(reqVO));
        assertEquals(NOT_IMPLEMENTED.getCode(), ex.getCode());
    }

}
