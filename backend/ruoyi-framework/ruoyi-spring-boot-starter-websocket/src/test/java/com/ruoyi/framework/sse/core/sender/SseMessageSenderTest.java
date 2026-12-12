package com.ruoyi.framework.sse.core.sender;

import com.ruoyi.framework.sse.core.codec.SseEventEncoder;
import com.ruoyi.framework.sse.core.message.SseMessage;
import com.ruoyi.framework.sse.core.sender.local.LocalSseMessageSender;
import com.ruoyi.framework.sse.core.session.RecordingSseEmitter;
import com.ruoyi.framework.sse.core.session.SseConnection;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.ruoyi.framework.sse.core.session.SseEmitterSessionManagerTest.newConnection;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link SseMessageSender} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseMessageSenderTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private SseEmitterSessionManager sessionManager;
    /**
     * 消息发送器。
     *
     * @since 1.0.0
     */
    private SseMessageSender messageSender;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new SseEmitterSessionManager(50L);
        messageSender = new LocalSseMessageSender(sessionManager, 50L, 2);
    }

    /**
     * 验证 send 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSend_success() {
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);

        messageSender.send(2, 100L, "notice-push", "{}");
        String eventId = messageSender.send(null, 2, null, "demo", "{}");
        messageSender.send(connection.getConnectionId(), "demo", "{}");
        assertNotNull(eventId);
        assertEquals(3, emitter(connection).frames.size());
        assertTrue(emitter(connection).frames.get(1).contains("id:" + eventId));
    }

    /**
     * 核对 deliver 在 tenant 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeliver_tenant() {
        SseConnection tenant1 = newConnection(1L, 2, 100L, null);
        SseConnection tenant2 = newConnection(2L, 2, 100L, null);
        SseConnection otherType = newConnection(1L, 1, 100L, null);
        sessionManager.register(tenant1);
        sessionManager.register(tenant2);
        sessionManager.register(otherType);

        // 调用：指定用户，只投递给同租户、同用户类型
        messageSender.deliver(message("E1").setTenantId(1L).setUserType(2).setUserId(100L));
        assertEquals(1, emitter(tenant1).frames.size());
        assertEquals(0, emitter(tenant2).frames.size());
        assertEquals(0, emitter(otherType).frames.size());

        // 调用：用户类型广播，按租户过滤
        messageSender.deliver(message("E2").setTenantId(2L).setUserType(2));
        assertEquals(1, emitter(tenant1).frames.size());
        assertEquals(1, emitter(tenant2).frames.size());
    }

    /**
     * 核对 deliver 在 nullTenant 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeliver_nullTenant() {
        SseConnection tenant1 = newConnection(1L, 2, 100L, null);
        SseConnection tenant2 = newConnection(2L, 2, 200L, null);
        sessionManager.register(tenant1);
        sessionManager.register(tenant2);

        // 调用：租户为空，系统级广播
        messageSender.deliver(message("E1").setUserType(2));
        assertEquals(1, emitter(tenant1).frames.size());
        assertEquals(1, emitter(tenant2).frames.size());
    }

    /**
     * 验证 deliver 在 connectionIdOtherTenant 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeliver_connectionIdOtherTenant() {
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);

        // 调用：其它租户的消息
        messageSender.deliver(message("E1").setTenantId(2L).setConnectionId(connection.getConnectionId()));
        assertTrue(emitter(connection).frames.isEmpty());

        // 调用：同租户的消息
        messageSender.deliver(message("E2").setTenantId(1L).setConnectionId(connection.getConnectionId()));
        assertEquals(1, emitter(connection).frames.size());
        assertTrue(emitter(connection).frames.get(0).contains("id:E2"));
    }

    /**
     * 验证 deliver 在 connectionIdNotExists 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeliver_connectionIdNotExists() {
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);

        messageSender.deliver(message("E1").setTenantId(1L).setConnectionId("ws-session-1"));
        assertTrue(emitter(connection).frames.isEmpty());
    }

    /**
     * 验证 deliver 在 sendFailed 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeliver_sendFailed() {
        SseConnection broken = newConnection(1L, 2, 100L, null);
        SseConnection healthy = newConnection(1L, 2, 100L, null);
        emitter(broken).failure = new IOException("broken pipe");
        sessionManager.register(broken);
        sessionManager.register(healthy);

        messageSender.deliver(message("E1").setTenantId(1L).setUserType(2).setUserId(100L));
        // 断言：失败的连接被移除，不影响其它连接
        assertNull(sessionManager.getConnection(broken.getConnectionId()));
        assertTrue(emitter(broken).completed);
        assertEquals(1, emitter(healthy).frames.size());
    }

    /**
     * 验证 deliver 在 lockTimeout 场景下的空值结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDeliver_lockTimeout() throws Exception {
        SseConnection slow = newConnection(1L, 2, 100L, null);
        emitter(slow).sendDelayMillis = 500;
        sessionManager.register(slow);
        // mock 慢客户端：另一个线程长时间持有发送锁
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        executor.execute(() -> {
            started.countDown();
            slow.send(SseEventEncoder.encodeHeartbeat(), 1000L);
        });
        assertTrue(started.await(1, TimeUnit.SECONDS));
        Thread.sleep(50);

        // 调用：第一次等待锁超时，跳过本条
        messageSender.deliver(message("E1").setTenantId(1L).setUserType(2).setUserId(100L));
        assertNotNull(sessionManager.getConnection(slow.getConnectionId()));
        assertEquals(1, slow.getSendFailures());

        // 调用：第二次连续失败达到上限，断开
        messageSender.deliver(message("E2").setTenantId(1L).setUserType(2).setUserId(100L));
        assertNull(sessionManager.getConnection(slow.getConnectionId()));
        executor.shutdown();
        assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
    }

    /**
     * 核对 deliver 在 concurrent 场景下的返回值。
     *
     * @throws InterruptedException 等待期间线程被中断时抛出
     * @since 1.0.0
     */
    @Test
    public void testDeliver_concurrent() throws InterruptedException {
        SseConnection connection = newConnection(1L, 2, 100L, null);
        emitter(connection).sendDelayMillis = 1;
        sessionManager.register(connection);
        messageSender = new LocalSseMessageSender(sessionManager, 5000L, 3);
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch latch = new CountDownLatch(200);

        for (int i = 0; i < 200; i++) {
            String eventId = "E" + i;
            executor.execute(() -> {
                try {
                    messageSender.deliver(message(eventId).setTenantId(1L).setUserType(2).setUserId(100L));
                } finally {
                    latch.countDown();
                }
            });
        }
        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();
        // 断言：发送锁保证串行，不出现并发写
        assertFalse(emitter(connection).overlapped);
        assertEquals(200, emitter(connection).frames.size());
    }

    /**
     * 指定校验失败时的提示信息。
     *
     * @param eventId 事件编号
     * @return SSE 的消息
     * @since 1.0.0
     */
    private static SseMessage message(String eventId) {
        return new SseMessage().setEventId(eventId).setMessageType("demo").setMessageContent("{}")
                .setTimestamp(System.currentTimeMillis());
    }

    /**
     * 创建用于收集事件的SSE连接。
     *
     * @param connection 连接实例
     * @return 事件推送连接
     * @since 1.0.0
     */
    private static RecordingSseEmitter emitter(SseConnection connection) {
        return (RecordingSseEmitter) connection.getEmitter();
    }

}
