package com.ruoyi.framework.sse.core.sender;

import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.kafka.KafkaSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.kafka.KafkaSseMessageSender;
import com.ruoyi.framework.sse.core.sender.rabbitmq.RabbitMQSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.rabbitmq.RabbitMQSseMessageSender;
import com.ruoyi.framework.sse.core.sender.redis.RedisSseMessage;
import com.ruoyi.framework.sse.core.sender.redis.RedisSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.redis.RedisSseMessageSender;
import com.ruoyi.framework.sse.core.sender.rocketmq.RocketMQSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.rocketmq.RocketMQSseMessageSender;
import com.ruoyi.framework.sse.core.session.RecordingSseEmitter;
import com.ruoyi.framework.sse.core.session.SseConnection;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.websocket.core.sender.redis.RedisWebSocketMessage;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static com.ruoyi.framework.sse.core.session.SseEmitterSessionManagerTest.newConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Redis、RocketMQ、Kafka、RabbitMQ 的 {@link SseMessageSender} 单元测试。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SuppressWarnings("unchecked")
public class MQSseMessageSenderTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private SseEmitterSessionManager sessionManager;
    /**
     * 连接实例。
     *
     * @since 1.0.0
     */
    private SseConnection connection;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new SseEmitterSessionManager(50L);
        connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);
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
     * 核对 sendAndConsume 在 redis 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_redis() {
        RedisMQTemplate template = mock(RedisMQTemplate.class);
        RedisSseMessageSender sender = new RedisSseMessageSender(sessionManager, 50L, 2, template);
        RedisSseMessageConsumer consumer = new RedisSseMessageConsumer(sender);

        // 调用：发送只广播，不直接投递
        String eventId = sender.send(null, 2, 100L, "t", "c");
        ArgumentCaptor<RedisSseMessage> captor = ArgumentCaptor.forClass(RedisSseMessage.class);
        verify(template).send(captor.capture());
        SseMessage message = captor.getValue().getMessage();
        assertEquals(eventId, message.getEventId());
        assertEquals(1L, message.getTenantId());
        assertEquals(2, message.getUserType());
        assertEquals(100L, message.getUserId());
        assertNotNull(message.getTimestamp());
        assertEquals(0, frameCount());

        // 调用：消费后投递到本节点
        consumer.onMessage(captor.getValue());
        assertEquals(1, frameCount());
    }

    /**
     * 验证 getChannel 在 redis 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetChannel_redis() {
        // 调用，并断言：SSE 与 WebSocket 使用不同的 Redis Channel
        assertNotEquals(new RedisWebSocketMessage().getChannel(), new RedisSseMessage().getChannel());
    }

    /**
     * 核对 sendAndConsume 在 rocketMQ 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_rocketMQ() {
        RocketMQTemplate template = mock(RocketMQTemplate.class);
        RocketMQSseMessageSender sender = new RocketMQSseMessageSender(sessionManager, 50L, 2, template, "topic");
        RocketMQSseMessageConsumer consumer = new RocketMQSseMessageConsumer(sender);

        String eventId = sender.send(null, 2, 100L, "t", "c");
        ArgumentCaptor<SseMessage> captor = ArgumentCaptor.forClass(SseMessage.class);
        verify(template).syncSend(eq("topic"), captor.capture());
        assertEquals(eventId, captor.getValue().getEventId());
        assertEquals(1L, captor.getValue().getTenantId());
        assertEquals(0, frameCount());

        consumer.onMessage(captor.getValue());
        assertEquals(1, frameCount());
    }

    /**
     * 核对 sendAndConsume 在 kafka 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_kafka() {
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        when(template.send(eq("topic"), any())).thenReturn(CompletableFuture.completedFuture(null));
        KafkaSseMessageSender sender = new KafkaSseMessageSender(sessionManager, 50L, 2, template, "topic");
        KafkaSseMessageConsumer consumer = new KafkaSseMessageConsumer(sender);

        String eventId = sender.send(null, 2, 100L, "t", "c");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(template).send(eq("topic"), captor.capture());
        SseMessage message = (SseMessage) captor.getValue();
        assertEquals(eventId, message.getEventId());
        assertEquals(1L, message.getTenantId());

        consumer.onMessage(message);
        assertEquals(1, frameCount());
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
        KafkaSseMessageSender sender = new KafkaSseMessageSender(sessionManager, 50L, 2, template, "topic");

        // 调用，并断言：与 WebSocket 一致，只记录日志
        assertDoesNotThrow(() -> sender.send(2, 100L, "t", "c"));
    }

    /**
     * 核对 sendAndConsume 在 rabbitMQ 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume_rabbitMQ() {
        RabbitTemplate template = mock(RabbitTemplate.class);
        RabbitMQSseMessageSender sender = new RabbitMQSseMessageSender(sessionManager, 50L, 2, template,
                new TopicExchange("exchange"));
        RabbitMQSseMessageConsumer consumer = new RabbitMQSseMessageConsumer(sender);

        sender.send(connection.getConnectionId(), "t", "c");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(template).convertAndSend(eq("exchange"), isNull(), captor.capture());
        SseMessage message = (SseMessage) captor.getValue();
        assertEquals(connection.getConnectionId(), message.getConnectionId());

        consumer.onMessage(message);
        assertEquals(1, frameCount());
    }

    /**
     * 统计已接收的消息帧数。
     *
     * @return 已收集的消息帧数
     * @since 1.0.0
     */
    private int frameCount() {
        return ((RecordingSseEmitter) connection.getEmitter()).frames.size();
    }

}
