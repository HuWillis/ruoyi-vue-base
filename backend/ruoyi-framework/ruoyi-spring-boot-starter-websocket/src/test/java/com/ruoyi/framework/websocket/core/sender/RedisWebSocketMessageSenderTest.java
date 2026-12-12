package com.ruoyi.framework.websocket.core.sender;

import com.ruoyi.framework.mq.redis.config.RuoyiRedisMQConsumerAutoConfiguration;
import com.ruoyi.framework.mq.redis.config.RuoyiRedisMQProducerAutoConfiguration;
import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.framework.redis.config.RuoyiRedisAutoConfiguration;
import com.ruoyi.framework.test.config.RedisTestConfiguration;
import org.redisson.spring.starter.RedissonAutoConfigurationV2;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.ruoyi.framework.websocket.core.sender.redis.RedisWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.redis.RedisWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManagerImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

/**
 * {@link RedisWebSocketMessageSender} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = RedisWebSocketMessageSenderTest.Application.class)
@ActiveProfiles("unit-test")
public class RedisWebSocketMessageSenderTest {

    /**
     * 与 BaseRedisUnitTest 相同的内存 Redis 配置，额外引入 Redis MQ 的生产者、消费者配置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Import({
            RedisTestConfiguration.class, // Redis 测试配置类，用于启动 RedisServer
            RuoyiRedisAutoConfiguration.class, // 自己的 Redis 配置类，需要先于 RedisAutoConfiguration 注册 redisTemplate
            RedisAutoConfiguration.class, // Spring Redis 自动配置类
            RedissonAutoConfigurationV2.class, // Redisson 自动配置类
            SpringUtil.class,
            SenderConfig.class, // 先注册 Consumer，RuoyiRedisMQConsumerAutoConfiguration 才会创建 Pub/Sub 监听容器
            RuoyiRedisMQProducerAutoConfiguration.class, RuoyiRedisMQConsumerAutoConfiguration.class
    })
    public static class Application {
    }

    /**
     * 供 RedisWebSocketMessageSenderTest 验证发送器配置行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    public static class SenderConfig {

        /**
         * 注册RedisWebSocket消息发送器。
         *
         * @param redisMQTemplate Redis MQ 操作模板类
         * @return 交由 Spring 管理的 RedisWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RedisWebSocketMessageSender redisWebSocketMessageSender(RedisMQTemplate redisMQTemplate) {
            WebSocketSessionManagerImpl sessionManager = new WebSocketSessionManagerImpl();
            sessionManager.addSession(SESSION);
            return new RedisWebSocketMessageSender(sessionManager, redisMQTemplate);
        }

        /**
         * 注册RedisWebSocket消息消费者。
         *
         * @param sender 消息发送方
         * @return 交由 Spring 管理的 RedisWebSocketMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RedisWebSocketMessageConsumer redisWebSocketMessageConsumer(RedisWebSocketMessageSender sender) {
            return new RedisWebSocketMessageConsumer(sender);
        }

    }

    /**
     * 会话。
     *
     * @since 1.0.0
     */
    private static final WebSocketSession SESSION = LocalWebSocketMessageSenderTest.mockSession("ws-1", 1L, 1, 100L);

    /**
     * 消息发送方。
     *
     * @since 1.0.0
     */
    @Resource
    private RedisWebSocketMessageSender sender;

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
     * 核对 sendAndConsume 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendAndConsume() {
        TenantContextHolder.setTenantId(1L);

        sender.send(1, 100L, "notify-message-receive", "{\"id\":1}");
        // 断言：经 Redis Pub/Sub 广播后，投递到本节点的 WebSocket 连接
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> verify(SESSION).sendMessage(
                argThat(message -> ((TextMessage) message).getPayload().contains("notify-message-receive"))));
    }

}
