package com.ruoyi.framework.websocket.core.sender;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.websocket.core.sender.kafka.KafkaWebSocketMessage;
import com.ruoyi.framework.websocket.core.sender.kafka.KafkaWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.kafka.KafkaWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.rabbitmq.RabbitMQWebSocketMessage;
import com.ruoyi.framework.websocket.core.sender.rabbitmq.RabbitMQWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.rabbitmq.RabbitMQWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.rocketmq.RocketMQWebSocketMessage;
import com.ruoyi.framework.websocket.core.sender.rocketmq.RocketMQWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.rocketmq.RocketMQWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManagerImpl;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.socket.WebSocketSession;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * RocketMQ、Kafka、RabbitMQ 的 {@link WebSocketMessageSender} 单元测试。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SuppressWarnings("unchecked")
public class MQWebSocketMessageSenderTest {

    /**
     * 会话。
     *
     * @since 1.0.0
     */
    private WebSocketSession session;
    /**
     * WebSocket会话管理器。
     *
     * @since 1.0.0
     */
    private WebSocketSessionManagerImpl webSocketSessionManager;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        webSocketSessionManager = new WebSocketSessionManagerImpl();
        session = LocalWebSocketMessageSenderTest.mockSession("ws-1", 1L, 1, 100L);
        webSocketSessionManager.addSession(session);
        TenantContextHolder.setTenantId(1L);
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
     * 核对 sendAndConsume 在 rocketMQ 场景下的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_rocketMQ() throws Exception {
        RocketMQTemplate template = mock(RocketMQTemplate.class);
        RocketMQWebSocketMessageSender sender = new RocketMQWebSocketMessageSender(webSocketSessionManager, template, "topic");
        RocketMQWebSocketMessageConsumer consumer = new RocketMQWebSocketMessageConsumer(sender);

        // 调用：发送只广播，不直接投递
        sender.send(1, 100L, "t", "c");
        ArgumentCaptor<RocketMQWebSocketMessage> captor = ArgumentCaptor.forClass(RocketMQWebSocketMessage.class);
        verify(template).syncSend(eq("topic"), captor.capture());
        RocketMQWebSocketMessage mqMessage = captor.getValue();
        assertNotNull(mqMessage.getEventId());
        assertEquals(1L, mqMessage.getTenantId());
        assertNotNull(mqMessage.getTimestamp());
        assertEquals(100L, mqMessage.getUserId());
        verify(session, never()).sendMessage(any());

        // 调用：消费后投递到本节点
        consumer.onMessage(mqMessage);
        verify(session).sendMessage(any());
    }

    /**
     * 核对 sendAndConsume 在 kafka 场景下的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_kafka() throws Exception {
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        when(template.send(eq("topic"), any())).thenReturn(CompletableFuture.completedFuture(null));
        KafkaWebSocketMessageSender sender = new KafkaWebSocketMessageSender(webSocketSessionManager, template, "topic");
        KafkaWebSocketMessageConsumer consumer = new KafkaWebSocketMessageConsumer(sender);

        sender.publish(new WebSocketPushMessage().setUserType(1).setMessageType("t").setMessageContent("c"));
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(template).send(eq("topic"), captor.capture());
        KafkaWebSocketMessage mqMessage = (KafkaWebSocketMessage) captor.getValue();
        assertEquals(1L, mqMessage.getTenantId());
        assertNotNull(mqMessage.getEventId());
        verify(session, never()).sendMessage(any());

        consumer.onMessage(mqMessage);
        verify(session).sendMessage(any());
    }

    /**
     * 验证 send 在 kafkaFailed 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testSend_kafkaFailed() {
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> failed = new CompletableFuture<>();
        failed.completeExceptionally(new IllegalStateException("down"));
        when(template.send(eq("topic"), any())).thenReturn(failed);
        KafkaWebSocketMessageSender sender = new KafkaWebSocketMessageSender(webSocketSessionManager, template, "topic");

        // 调用，并断言：沿用原有行为，只记录日志
        assertDoesNotThrow(() -> sender.send(1, 100L, "t", "c"));
    }

    /**
     * 核对 sendAndConsume 在 rabbitMQ 场景下的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_rabbitMQ() throws Exception {
        RabbitTemplate template = mock(RabbitTemplate.class);
        TopicExchange exchange = new TopicExchange("exchange");
        RabbitMQWebSocketMessageSender sender = new RabbitMQWebSocketMessageSender(webSocketSessionManager, template, exchange);
        RabbitMQWebSocketMessageConsumer consumer = new RabbitMQWebSocketMessageConsumer(sender);

        sender.send("ws-1", "t", "c");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(template).convertAndSend(eq("exchange"), isNull(), captor.capture());
        RabbitMQWebSocketMessage mqMessage = (RabbitMQWebSocketMessage) captor.getValue();
        assertEquals("ws-1", mqMessage.getSessionId());
        assertNotNull(mqMessage.getEventId());

        consumer.onMessage(mqMessage);
        verify(session).sendMessage(any());
    }

    /**
     * 核对 consume 在 legacyMessage 场景下的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConsume_legacyMessage() throws Exception {
        // 准备参数：旧版本节点发出的消息，没有 eventId、tenantId、timestamp
        RocketMQWebSocketMessageSender sender = new RocketMQWebSocketMessageSender(webSocketSessionManager, mock(RocketMQTemplate.class), "topic");
        RocketMQWebSocketMessageConsumer consumer = new RocketMQWebSocketMessageConsumer(sender);
        RocketMQWebSocketMessage legacy = new RocketMQWebSocketMessage();
        legacy.setUserType(1);
        legacy.setUserId(100L);
        legacy.setMessageType("t");
        legacy.setMessageContent("c");

        consumer.onMessage(legacy);
        // 断言：租户取自 MQ 租户拦截器恢复的上下文
        verify(session).sendMessage(any());
    }

}
