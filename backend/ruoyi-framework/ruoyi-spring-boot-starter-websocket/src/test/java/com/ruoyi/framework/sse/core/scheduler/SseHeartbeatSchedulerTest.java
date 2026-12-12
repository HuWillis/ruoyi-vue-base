package com.ruoyi.framework.sse.core.scheduler;

import com.ruoyi.framework.sse.core.session.RecordingSseEmitter;
import com.ruoyi.framework.sse.core.session.SseConnection;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.time.LocalDateTime;

import static com.ruoyi.framework.sse.core.session.SseEmitterSessionManagerTest.newConnection;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link SseHeartbeatScheduler} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseHeartbeatSchedulerTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private SseEmitterSessionManager sessionManager;
    /**
     * 调度器。
     *
     * @since 1.0.0
     */
    private SseHeartbeatScheduler scheduler;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new SseEmitterSessionManager(100L);
        scheduler = new SseHeartbeatScheduler(sessionManager, 1000L, 100L);
    }

    /**
     * 验证 heartbeat 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHeartbeat_success() {
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);

        scheduler.heartbeat();
        RecordingSseEmitter emitter = (RecordingSseEmitter) connection.getEmitter();
        assertEquals(1, emitter.frames.size());
        assertTrue(emitter.frames.get(0).startsWith(":ping "));
        assertNotNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 heartbeat 在 sendFailed 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHeartbeat_sendFailed() {
        SseConnection broken = newConnection(1L, 2, 100L, null);
        ((RecordingSseEmitter) broken.getEmitter()).failure = new IOException("client gone");
        SseConnection healthy = newConnection(1L, 2, 200L, null);
        sessionManager.register(broken);
        sessionManager.register(healthy);

        scheduler.heartbeat();
        // 断言：失败的连接被移除，不影响其它连接
        assertNull(sessionManager.getConnection(broken.getConnectionId()));
        assertEquals(1, ((RecordingSseEmitter) healthy.getEmitter()).frames.size());
    }

    /**
     * 验证 heartbeat 在 tokenExpired 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHeartbeat_tokenExpired() {
        SseConnection connection = new SseConnection(new RecordingSseEmitter(), 1L, 2, 100L, null,
                LocalDateTime.now().minusSeconds(1));
        sessionManager.register(connection);

        scheduler.heartbeat();
        RecordingSseEmitter emitter = (RecordingSseEmitter) connection.getEmitter();
        assertTrue(emitter.frames.get(0).contains("\"reason\":\"TOKEN_INVALID\""));
        assertTrue(emitter.completed);
        assertNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 heartbeat 在 tokenNotExpired 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testHeartbeat_tokenNotExpired() {
        SseConnection connection = new SseConnection(new RecordingSseEmitter(), 1L, 2, 100L, null,
                LocalDateTime.now().plusMinutes(30));
        sessionManager.register(connection);

        scheduler.heartbeat();
        assertNotNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 heartbeat 在 zombie 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHeartbeat_zombie() {
        // 准备参数：超过 3 个心跳周期没有发送成功
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);
        ReflectionTestUtils.setField(connection, "lastActiveTime", System.currentTimeMillis() - 3001L);

        scheduler.heartbeat();
        assertTrue(((RecordingSseEmitter) connection.getEmitter()).frames.isEmpty());
        assertNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 stop 正常输入时的处理结果。
     *
     * @throws InterruptedException 等待期间线程被中断时抛出
     * @since 1.0.0
     */
    @Test
    public void testStop_success() throws InterruptedException {
        scheduler = new SseHeartbeatScheduler(sessionManager, 50L, 100L);
        SseConnection connection = newConnection(1L, 2, 100L, null);
        sessionManager.register(connection);

        scheduler.start();
        scheduler.start(); // 重复启动
        assertTrue(scheduler.isRunning());
        Thread.sleep(200);
        scheduler.stop();
        // 断言：停止前发送过心跳，停止时关闭所有连接
        RecordingSseEmitter emitter = (RecordingSseEmitter) connection.getEmitter();
        assertFalse(scheduler.isRunning());
        assertTrue(emitter.countFrames(":ping") >= 1);
        assertTrue(emitter.frames.get(emitter.frames.size() - 1).contains("\"reason\":\"SHUTDOWN\""));
        assertTrue(emitter.completed);
        assertEquals(0, sessionManager.getConnectionCount());
        assertEquals(Integer.MAX_VALUE, scheduler.getPhase()); // 早于 Web 服务器的优雅停机执行
    }

}
