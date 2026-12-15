package com.ruoyi.framework.sse.core.codec;

import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.session.RecordingSseEmitter;
import com.ruoyi.framework.sse.core.session.SseCloseReasonEnum;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link SseEventEncoder} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseEventEncoderTest {

    /**
     * 验证 encodeMessage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeMessage_success() {
        SseMessage message = new SseMessage().setEventId("E1").setMessageType("notify-message-receive")
                .setMessageContent("{\"id\":1024,\"title\":\"审批通过\"}").setTimestamp(1795334400000L);

        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeMessage(message));
        // 断言：event + id + data，结束于空行
        assertTrue(frame.startsWith("event:notify-message-receive\nid:E1\ndata:"), frame);
        assertTrue(frame.endsWith("\n\n"));
        Map<String, Object> json = JsonUtils.parseMap(frame.substring(frame.indexOf("data:") + 5, frame.length() - 2));
        assertNotNull(json);
        assertEquals("notify-message-receive", json.get("type"));
        assertEquals("{\"id\":1024,\"title\":\"审批通过\"}", json.get("content"));
        assertEquals("E1", json.get("eventId"));
        assertEquals(1795334400000L, ((Number) json.get("timestamp")).longValue());
    }

    /**
     * 验证 encodeMessage 在 newLineInField 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeMessage_newLineInField() {
        // 准备参数：消息类型、eventId 中带换行
        SseMessage message = new SseMessage().setEventId("E1\nevent:hack").setMessageType("demo\r\ntype");

        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeMessage(message));
        // 断言：换行被清理，不会注入额外的字段
        assertTrue(frame.contains("event:demotype\n"), frame);
        assertTrue(frame.contains("id:E1event:hack\n"), frame);
        assertFalse(frame.contains("\nevent:hack"), frame);
    }

    /**
     * 核对 encodeMessage 在 newLineInContent 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeMessage_newLineInContent() {
        SseMessage message = new SseMessage().setEventId("E2").setMessageType("t")
                .setMessageContent("第一行\n第二行 <script>\"'&");

        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeMessage(message));
        // 断言：JSON 序列化后换行被转义，只有一行 data
        assertEquals(1, Arrays.stream(frame.split("\\r\\n|\\r|\\n")).filter(line -> line.startsWith("data:")).count(), frame);
        Map<String, Object> json = JsonUtils.parseMap(frame.substring(frame.indexOf("data:") + 5).trim());
        assertNotNull(json);
        assertEquals("第一行\n第二行 <script>\"'&", json.get("content"));
    }

    /**
     * 验证 encodeMessage 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeMessage_empty() {
        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeMessage(new SseMessage()));
        // 断言：使用默认事件名，没有 id
        assertTrue(frame.startsWith("event:message\n"), frame);
        assertFalse(frame.contains("id:"), frame);
    }

    /**
     * 验证 encodeConnected 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeConnected() {
        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeConnected("sse:abc", 25000L, 5000L));
        assertTrue(frame.startsWith("retry:5000\nevent:connected\ndata:"), frame);
        Map<String, Object> json = JsonUtils.parseMap(frame.substring(frame.indexOf("data:") + 5).trim());
        assertNotNull(json);
        assertEquals("sse:abc", json.get("connectionId"));
        assertEquals(25000, ((Number) json.get("heartbeatInterval")).intValue());
        assertNotNull(json.get("serverTime"));
    }

    /**
     * 验证 encodeClose 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeClose() {
        for (SseCloseReasonEnum reason : SseCloseReasonEnum.values()) {
            String frame = RecordingSseEmitter.render(SseEventEncoder.encodeClose(reason));
            assertTrue(frame.startsWith("event:close\ndata:"), frame);
            Map<String, Object> json = JsonUtils.parseMap(frame.substring(frame.indexOf("data:") + 5).trim());
            assertNotNull(json);
            assertEquals(reason.name(), json.get("reason"));
            assertEquals(reason.isReconnect(), json.get("reconnect"));
        }
    }

    /**
     * 验证 encodeHeartbeat 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeHeartbeat() {
        String frame = RecordingSseEmitter.render(SseEventEncoder.encodeHeartbeat());
        // 断言：注释帧，没有 event、data 字段
        assertTrue(frame.matches(":ping \\d+\\n\\n"), frame);
    }

}
