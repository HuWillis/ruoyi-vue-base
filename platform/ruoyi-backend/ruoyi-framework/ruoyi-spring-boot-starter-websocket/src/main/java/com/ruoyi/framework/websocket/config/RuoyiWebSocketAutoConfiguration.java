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
 * WebSocket 自动配置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(before = RuoyiRedisMQConsumerAutoConfiguration.class) // before RuoyiRedisMQConsumerAutoConfiguration 的原因是，需要保证 RedisWebSocketMessageConsumer 先创建，才能创建 RedisMessageListenerContainer
@EnableWebSocket // 开启 websocket
@ConditionalOnProperty(prefix = "ruoyi.websocket", value = "enable", matchIfMissing = true) // 允许使用 ruoyi.websocket.enable=false 禁用 websocket
@EnableConfigurationProperties(WebSocketProperties.class)
public class RuoyiWebSocketAutoConfiguration {

    /**
     * 配置WebSocket端点及其握手拦截器。
     *
     * @param handshakeInterceptors 输入元素数组
     * @param webSocketHandler WebSocket消息处理器
     * @param webSocketProperties WebSocket 配置项
     * @return 交由 Spring 管理的 WebSocketConfigurer 实例
     * @since 1.0.0
     */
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

    /**
     * 在WebSocket握手时将登录身份写入会话。
     *
     * @return 交由 Spring 管理的 HandshakeInterceptor 实例
     * @since 1.0.0
     */
    @Bean
    public HandshakeInterceptor handshakeInterceptor() {
        return new LoginUserHandshakeInterceptor();
    }

    /**
     * 分派WebSocket连接事件和客户端消息。
     *
     * @param sessionManager 会话管理器
     * @param messageListeners 参与处理的元素集合
     * @return 交由 Spring 管理的 WebSocketHandler 实例
     * @since 1.0.0
     */
    @Bean
    public WebSocketHandler webSocketHandler(WebSocketSessionManager sessionManager,
                                             List<? extends WebSocketMessageListener<?>> messageListeners) {
        // 1. 创建 JsonWebSocketMessageHandler 对象，处理消息
        JsonWebSocketMessageHandler messageHandler = new JsonWebSocketMessageHandler(messageListeners);
        // 2. 创建 WebSocketSessionHandlerDecorator 对象，处理连接
        return new WebSocketSessionHandlerDecorator(messageHandler, sessionManager);
    }

    /**
     * 维护用户和WebSocket连接之间的映射。
     *
     * @return 交由 Spring 管理的 WebSocketSessionManager 实例
     * @since 1.0.0
     */
    @Bean
    public WebSocketSessionManager webSocketSessionManager() {
        return new WebSocketSessionManagerImpl();
    }

    /**
     * 配置WebSocket握手地址的访问规则。
     *
     * @param webSocketProperties WebSocket 配置项
     * @return 交由 Spring 管理的 WebSocketAuthorizeRequestsCustomizer 实例
     * @since 1.0.0
     */
    @Bean
    public WebSocketAuthorizeRequestsCustomizer webSocketAuthorizeRequestsCustomizer(WebSocketProperties webSocketProperties) {
        return new WebSocketAuthorizeRequestsCustomizer(webSocketProperties);
    }

    // ==================== Sender 相关 ====================

    /**
     * 装配本地WebSocket消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "local", matchIfMissing = true)
    public static class LocalWebSocketMessageSenderConfiguration {

        /**
         * 注册本地WebSocket消息发送器。
         *
         * @param sessionManager 会话管理器
         * @return 交由 Spring 管理的 LocalWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public LocalWebSocketMessageSender localWebSocketMessageSender(WebSocketSessionManager sessionManager) {
            return new LocalWebSocketMessageSender(sessionManager);
        }

    }

    /**
     * 装配RedisWebSocket消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "redis")
    public static class RedisWebSocketMessageSenderConfiguration {

        /**
         * 注册RedisWebSocket消息发送器。
         *
         * @param sessionManager 会话管理器
         * @param redisMQTemplate Redis MQ 操作模板类
         * @return 交由 Spring 管理的 RedisWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RedisWebSocketMessageSender redisWebSocketMessageSender(WebSocketSessionManager sessionManager,
                                                                       RedisMQTemplate redisMQTemplate) {
            return new RedisWebSocketMessageSender(sessionManager, redisMQTemplate);
        }

        /**
         * 注册RedisWebSocket消息消费者。
         *
         * @param redisWebSocketMessageSender 基于Redis的WebSocket发送器
         * @return 交由 Spring 管理的 RedisWebSocketMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RedisWebSocketMessageConsumer redisWebSocketMessageConsumer(
                RedisWebSocketMessageSender redisWebSocketMessageSender) {
            return new RedisWebSocketMessageConsumer(redisWebSocketMessageSender);
        }

    }

    /**
     * 装配RocketMQWebSocket消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "rocketmq")
    public static class RocketMQWebSocketMessageSenderConfiguration {

        /**
         * 注册RocketMQWebSocket消息发送器。
         *
         * @param sessionManager 会话管理器
         * @param rocketMQTemplate RocketMQ消息发送模板
         * @param webSocketProperties WebSocket 配置项
         * @return 交由 Spring 管理的 RocketMQWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RocketMQWebSocketMessageSender rocketMQWebSocketMessageSender(
                WebSocketSessionManager sessionManager, RocketMQTemplate rocketMQTemplate,
                WebSocketProperties webSocketProperties) {
            String topic = webSocketProperties.getSenderRocketmq().getTopic();
            Assert.hasText(topic, "ruoyi.websocket.sender-rocketmq.topic 不能为空");
            return new RocketMQWebSocketMessageSender(sessionManager, rocketMQTemplate, topic);
        }

        /**
         * 注册RocketMQWebSocket消息消费者。
         *
         * @param rocketMQWebSocketMessageSender 基于RocketMQ的WebSocket发送器
         * @return 交由 Spring 管理的 RocketMQWebSocketMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RocketMQWebSocketMessageConsumer rocketMQWebSocketMessageConsumer(
                RocketMQWebSocketMessageSender rocketMQWebSocketMessageSender) {
            return new RocketMQWebSocketMessageConsumer(rocketMQWebSocketMessageSender);
        }

    }

    /**
     * 装配RabbitMQWebSocket消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "rabbitmq")
    public static class RabbitMQWebSocketMessageSenderConfiguration {

        /**
         * 注册RabbitMQWebSocket消息发送器。
         *
         * @param sessionManager 会话管理器
         * @param rabbitTemplate RabbitMQ消息发送模板
         * @param websocketTopicExchange WebSocket消息主题交换机
         * @return 交由 Spring 管理的 RabbitMQWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RabbitMQWebSocketMessageSender rabbitMQWebSocketMessageSender(
                WebSocketSessionManager sessionManager, RabbitTemplate rabbitTemplate,
                @Qualifier("websocketTopicExchange") TopicExchange websocketTopicExchange) {
            return new RabbitMQWebSocketMessageSender(sessionManager, rabbitTemplate, websocketTopicExchange);
        }

        /**
         * 注册RabbitMQWebSocket消息消费者。
         *
         * @param rabbitMQWebSocketMessageSender 基于RabbitMQ的WebSocket发送器
         * @return 交由 Spring 管理的 RabbitMQWebSocketMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RabbitMQWebSocketMessageConsumer rabbitMQWebSocketMessageConsumer(
                RabbitMQWebSocketMessageSender rabbitMQWebSocketMessageSender) {
            return new RabbitMQWebSocketMessageConsumer(rabbitMQWebSocketMessageSender);
        }

        /**
         * 创建 Topic Exchange。
         *
         * @param webSocketProperties WebSocket 配置项
         * @return 交由 Spring 管理的 TopicExchange 实例
         * @since 1.0.0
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

    /**
     * 装配KafkaWebSocket消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.websocket", name = "sender-type", havingValue = "kafka")
    public static class KafkaWebSocketMessageSenderConfiguration {

        /**
         * 注册KafkaWebSocket消息发送器。
         *
         * @param sessionManager 会话管理器
         * @param kafkaTemplate Kafka消息发送模板
         * @param webSocketProperties WebSocket 配置项
         * @return 交由 Spring 管理的 KafkaWebSocketMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public KafkaWebSocketMessageSender kafkaWebSocketMessageSender(
                WebSocketSessionManager sessionManager, KafkaTemplate<Object, Object> kafkaTemplate,
                WebSocketProperties webSocketProperties) {
            String topic = webSocketProperties.getSenderKafka().getTopic();
            Assert.hasText(topic, "ruoyi.websocket.sender-kafka.topic 不能为空");
            return new KafkaWebSocketMessageSender(sessionManager, kafkaTemplate, topic);
        }

        /**
         * 注册KafkaWebSocket消息消费者。
         *
         * @param kafkaWebSocketMessageSender 基于Kafka的WebSocket发送器
         * @return 交由 Spring 管理的 KafkaWebSocketMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public KafkaWebSocketMessageConsumer kafkaWebSocketMessageConsumer(
                KafkaWebSocketMessageSender kafkaWebSocketMessageSender) {
            return new KafkaWebSocketMessageConsumer(kafkaWebSocketMessageSender);
        }

    }

}
