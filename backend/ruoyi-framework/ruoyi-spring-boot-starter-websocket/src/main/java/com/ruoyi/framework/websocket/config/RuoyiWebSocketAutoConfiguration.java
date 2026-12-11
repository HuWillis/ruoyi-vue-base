package com.ruoyi.framework.websocket.config;

import com.ruoyi.framework.mq.redis.config.RuoyiRedisMQConsumerAutoConfiguration;
import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.websocket.core.handler.JsonWebSocketMessageHandler;
import com.ruoyi.framework.websocket.core.listener.WebSocketMessageListener;
import com.ruoyi.framework.websocket.core.security.LoginUserHandshakeInterceptor;
import com.ruoyi.framework.websocket.core.security.WebSocketAuthorizeRequestsCustomizer;
import com.ruoyi.framework.websocket.core.sender.kafka.KafkaWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.kafka.KafkaWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.local.LocalWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.rabbitmq.RabbitMQWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.rabbitmq.RabbitMQWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.redis.RedisWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.redis.RedisWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.sender.rocketmq.RocketMQWebSocketMessageConsumer;
import com.ruoyi.framework.websocket.core.sender.rocketmq.RocketMQWebSocketMessageSender;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionHandlerDecorator;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManager;
import com.ruoyi.framework.websocket.core.session.WebSocketSessionManagerImpl;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.util.Assert;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.List;

/**
 * WebSocket 自动配置
 *
 * @author xingyu4j
 */
@AutoConfiguration(before = RuoyiRedisMQConsumerAutoConfiguration.class) // before RuoyiRedisMQConsumerAutoConfiguration 的原因是，需要保证 RedisWebSocketMessageConsumer 先创建，才能创建 RedisMessageListenerContainer
@EnableWebSocket // 开启 websocket
@ConditionalOnProperty(prefix = "ruoyi.websocket", value = "enable", matchIfMissing = true) // 允许使用 ruoyi.websocket.enable=false 禁用 websocket
@EnableConfigurationProperties(WebSocketProperties.class)
public class RuoyiWebSocketAutoConfiguration {

    @Bean
    public WebSocketConfigurer webSocketConfigurer(HandshakeInterceptor[] handshakeInterceptors,
                                                   WebSocketHandler webSocketHandler,
                                                   WebSocketProperties webSocketProperties) {
        return registry -> registry
                // 添加 WebSocketHandler
                .addHandler(webSocketHandler, webSocketProperties.getPath())
                .addInterceptors(handshakeInterceptors)
                // 允许跨域，否则前端连接会直接断开
                .setAllowedOriginPatterns("*");
    }

    @Bean
    public HandshakeInterceptor handshakeInterceptor() {
        return new LoginUserHandshakeInterceptor();
    }

    @Bean
    public WebSocketHandler webSocketHandler(WebSocketSessionManager sessionManager,
                                             List<? extends WebSocketMessageListener<?>> messageListeners) {
        // 1. 创建 JsonWebSocketMessageHandler 对象，处理消息
        JsonWebSocketMessageHandler messageHandler = new JsonWebSocketMessageHandler(messageListeners);
        // 2. 创建 WebSocketSessionHandlerDecorator 对象，处理连接
        return new WebSocketSessionHandlerDecorator(messageHandler, sessionManager);
    }

    @Bean
    public WebSocketSessionManager webSocketSessionManager() {
        return new WebSocketSessionManagerImpl();
    }

    @Bean
    public WebSocketAuthorizeRequestsCustomizer webSocketAuthorizeRequestsCustomizer(WebSocketProperties webSocketProperties) {
        return new WebSocketAuthorizeRequestsCustomizer(webSocketProperties);
    }

    // ==================== Sender 相关 ====================

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "local", matchIfMissing = true)
    public static class LocalWebSocketMessageSenderConfiguration {

        @Bean
        public LocalWebSocketMessageSender localWebSocketMessageSender(WebSocketSessionManager sessionManager) {
            return new LocalWebSocketMessageSender(sessionManager);
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "redis")
    public static class RedisWebSocketMessageSenderConfiguration {

        @Bean
        public RedisWebSocketMessageSender redisWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                                                       RedisMQTemplate redisMQTemplate) {
            return new RedisWebSocketMessageSender(sessionManager, redisMQTemplate);
        }

        @Bean
        public RedisWebSocketMessageConsumer redisWebSocketMessageConsumer(
                RedisWebSocketMessageSender redisWebSocketMessageSender) {
            return new RedisWebSocketMessageConsumer(redisWebSocketMessageSender);
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "rocketmq")
    public static class RocketMQWebSocketMessageSenderConfiguration {

        @Bean
        public RocketMQWebSocketMessageSender rocketMQWebSocketMessageSender(
                WebSocketSessionManager sessionManager, RocketMQTemplate rocketMQTemplate,
                WebSocketProperties webSocketProperties) {
            String topic = webSocketProperties.getSenderRocketmq().getTopic();
            Assert.hasText(topic, "ruoyi.websocket.sender-rocketmq.topic 不能为空");
            return new RocketMQWebSocketMessageSender(sessionManager, rocketMQTemplate, topic);
        }

        @Bean
        public RocketMQWebSocketMessageConsumer rocketMQWebSocketMessageConsumer(
                RocketMQWebSocketMessageSender rocketMQWebSocketMessageSender) {
            return new RocketMQWebSocketMessageConsumer(rocketMQWebSocketMessageSender);
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "rabbitmq")
    public static class RabbitMQWebSocketMessageSenderConfiguration {

        @Bean
        public RabbitMQWebSocketMessageSender rabbitMQWebSocketMessageSender(
                WebSocketSessionManager sessionManager, RabbitTemplate rabbitTemplate,
                @Qualifier("websocketTopicExchange") TopicExchange websocketTopicExchange) {
            return new RabbitMQWebSocketMessageSender(sessionManager, rabbitTemplate, websocketTopicExchange);
        }

        @Bean
        public RabbitMQWebSocketMessageConsumer rabbitMQWebSocketMessageConsumer(
                RabbitMQWebSocketMessageSender rabbitMQWebSocketMessageSender) {
            return new RabbitMQWebSocketMessageConsumer(rabbitMQWebSocketMessageSender);
        }

        /**
         * 创建 Topic Exchange
         */
        @Bean
        public TopicExchange websocketTopicExchange(WebSocketProperties webSocketProperties) {
            String exchange = webSocketProperties.getSenderRabbitmq().getExchange();
            Assert.hasText(exchange, "ruoyi.websocket.sender-rabbitmq.exchange 不能为空");
            return new TopicExchange(exchange,
                    true,  // durable: 是否持久化
                    false);  // exclusive: 是否排它
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "kafka")
    public static class KafkaWebSocketMessageSenderConfiguration {

        @Bean
        public KafkaWebSocketMessageSender kafkaWebSocketMessageSender(
                WebSocketSessionManager sessionManager, KafkaTemplate<Object, Object> kafkaTemplate,
                WebSocketProperties webSocketProperties) {
            String topic = webSocketProperties.getSenderKafka().getTopic();
            Assert.hasText(topic, "ruoyi.websocket.sender-kafka.topic 不能为空");
            return new KafkaWebSocketMessageSender(sessionManager, kafkaTemplate, topic);
        }

        @Bean
        public KafkaWebSocketMessageConsumer kafkaWebSocketMessageConsumer(
                KafkaWebSocketMessageSender kafkaWebSocketMessageSender) {
            return new KafkaWebSocketMessageConsumer(kafkaWebSocketMessageSender);
        }

    }

}
