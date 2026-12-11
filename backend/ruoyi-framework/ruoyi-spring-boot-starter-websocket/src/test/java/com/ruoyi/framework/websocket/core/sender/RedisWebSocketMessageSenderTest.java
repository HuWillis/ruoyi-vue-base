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
 * @author 芋道源码
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = RedisWebSocketMessageSenderTest.Application.class)
@ActiveProfiles("unit-test")
public class RedisWebSocketMessageSenderTest {

    /**
     * 与 BaseRedisUnitTest 相同的内存 Redis 配置，额外引入 Redis MQ 的生产者、消费者配置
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

    @Configuration(proxyBeanMethods = false)
    public static class SenderConfig {

        @Bean
        public RedisWebSocketMessageSender redisWebSocketMessageSender(RedisMQTemplate redisMQTemplate) {
            WebSocketSessionManagerImpl sessionManager = new WebSocketSessionManagerImpl();
            sessionManager.addSession(SESSION);
            return new RedisWebSocketMessageSender(sessionManager, redisMQTemplate);
        }

        @Bean
        public RedisWebSocketMessageConsumer redisWebSocketMessageConsumer(RedisWebSocketMessageSender sender) {
            return new RedisWebSocketMessageConsumer(sender);
        }

    }

    private static final WebSocketSession SESSION = LocalWebSocketMessageSenderTest.mockSession("ws-1", 1L, 1, 100L);

    @Resource
    private RedisWebSocketMessageSender sender;

    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    public void testSendAndConsume() {
        // 准备参数
        TenantContextHolder.setTenantId(1L);

        // 调用
        sender.send(1, 100L, "notify-message-receive", "{\"id\":1}");
        // 断言：经 Redis Pub/Sub 广播后，投递到本节点的 WebSocket 连接
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> verify(SESSION).sendMessage(
                argThat(message -> ((TextMessage) message).getPayload().contains("notify-message-receive"))));
    }

}
