package com.ruoyi.framework.sse.config;

import com.ruoyi.framework.sse.core.sender.kafka.KafkaSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.kafka.KafkaSseMessageSender;
import com.ruoyi.framework.sse.core.sender.local.LocalSseMessageSender;
import com.ruoyi.framework.sse.core.sender.rabbitmq.RabbitMQSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.rabbitmq.RabbitMQSseMessageSender;
import com.ruoyi.framework.sse.core.sender.redis.RedisSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.redis.RedisSseMessageSender;
import com.ruoyi.framework.sse.core.sender.rocketmq.RocketMQSseMessageConsumer;
import com.ruoyi.framework.sse.core.sender.rocketmq.RocketMQSseMessageSender;
import com.ruoyi.framework.mq.redis.config.RuoyiRedisMQConsumerAutoConfiguration;
import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.sse.core.controller.SseController;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import com.ruoyi.framework.sse.core.scheduler.SseHeartbeatScheduler;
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

/**
 * SSE 自动配置，默认关闭，通过 ruoyi.sse.enable=true 开启。
 * <p>
 * 1. 消息发送器按 ruoyi.sse.sender-type 创建，MQ 使用 ruoyi.sse.sender-xxx 配置，与 WebSocket 的发送器、消息、Consumer 相互独立
 * 2. Bean 名称统一使用 ruoyiSse 前缀，与 AI 等模块自有的 SSE 生成流隔离
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(before = RuoyiRedisMQConsumerAutoConfiguration.class) // before RuoyiRedisMQConsumerAutoConfiguration 的原因是，需要保证 RedisSseMessageConsumer 先创建，才能创建 RedisMessageListenerContainer
@ConditionalOnProperty(prefix = "ruoyi.sse", name = "enable", havingValue = "true")
@EnableConfigurationProperties(SseProperties.class)
public class RuoyiSseAutoConfiguration {

    /**
     * 维护用户与SSE连接之间的关联。
     *
     * @param sseProperties SSE 配置项
     * @return 交由 Spring 管理的 SseEmitterSessionManager 实例
     * @since 1.0.0
     */
    @Bean
    public SseEmitterSessionManager ruoyiSseEmitterSessionManager(SseProperties sseProperties) {
        return new SseEmitterSessionManager(sseProperties.getSendTimeout().toMillis());
    }

    /**
     * 定期发送心跳并检查失效的SSE连接。
     *
     * @param ruoyiSseEmitterSessionManager SSE 连接管理器
     * @param sseProperties SSE 配置项
     * @return 交由 Spring 管理的 SseHeartbeatScheduler 实例
     * @since 1.0.0
     */
    @Bean
    public SseHeartbeatScheduler ruoyiSseHeartbeatScheduler(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                            SseProperties sseProperties) {
        return new SseHeartbeatScheduler(ruoyiSseEmitterSessionManager,
                sseProperties.getHeartbeatInterval().toMillis(), sseProperties.getSendTimeout().toMillis());
    }

    /**
     * 提供建立和关闭SSE连接的接口。
     *
     * @param ruoyiSseEmitterSessionManager SSE 连接管理器
     * @param sseProperties SSE 配置项
     * @return 交由 Spring 管理的 SseController 实例
     * @since 1.0.0
     */
    @Bean
    public SseController ruoyiSseController(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                            SseProperties sseProperties) {
        return new SseController(ruoyiSseEmitterSessionManager, sseProperties);
    }

    // ==================== Sender 相关 ====================

    /**
     * 装配本地SSE消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "local", matchIfMissing = true)
    public static class LocalSseMessageSenderConfiguration {

        /**
         * 注册本地SSE消息发送器。
         *
         * @param ruoyiSseEmitterSessionManager SSE 连接管理器
         * @param sseProperties SSE 配置项
         * @return 交由 Spring 管理的 LocalSseMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public LocalSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties) {
            return new LocalSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures());
        }

    }

    /**
     * 装配RedisSSE消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "redis")
    public static class RedisSseMessageSenderConfiguration {

        /**
         * 注册RedisSSE消息发送器。
         *
         * @param ruoyiSseEmitterSessionManager SSE 连接管理器
         * @param sseProperties SSE 配置项
         * @param redisMQTemplate Redis MQ 操作模板类
         * @return 交由 Spring 管理的 RedisSseMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RedisSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties, RedisMQTemplate redisMQTemplate) {
            return new RedisSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), redisMQTemplate);
        }

        /**
         * 注册RedisSSE消息消费者。
         *
         * @param ruoyiSseMessageSender SSE消息发送器
         * @return 交由 Spring 管理的 RedisSseMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RedisSseMessageConsumer ruoyiSseRedisMessageConsumer(RedisSseMessageSender ruoyiSseMessageSender) {
            return new RedisSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

    /**
     * 装配RocketMQSSE消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "rocketmq")
    public static class RocketMQSseMessageSenderConfiguration {

        /**
         * 注册RocketMQSSE消息发送器。
         *
         * @param ruoyiSseEmitterSessionManager SSE 连接管理器
         * @param sseProperties SSE 配置项
         * @param rocketMQTemplate RocketMQ消息发送模板
         * @return 交由 Spring 管理的 RocketMQSseMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RocketMQSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                              SseProperties sseProperties, RocketMQTemplate rocketMQTemplate) {
            String topic = sseProperties.getSenderRocketmq().getTopic();
            Assert.hasText(topic, "ruoyi.sse.sender-rocketmq.topic 不能为空");
            return new RocketMQSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), rocketMQTemplate, topic);
        }

        /**
         * 注册RocketMQSSE消息消费者。
         *
         * @param ruoyiSseMessageSender SSE消息发送器
         * @return 交由 Spring 管理的 RocketMQSseMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RocketMQSseMessageConsumer ruoyiSseRocketMQMessageConsumer(RocketMQSseMessageSender ruoyiSseMessageSender) {
            return new RocketMQSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

    /**
     * 装配RabbitMQSSE消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "rabbitmq")
    public static class RabbitMQSseMessageSenderConfiguration {

        /**
         * 注册RabbitMQSSE消息发送器。
         *
         * @param ruoyiSseEmitterSessionManager SSE 连接管理器
         * @param sseProperties SSE 配置项
         * @param rabbitTemplate RabbitMQ消息发送模板
         * @param ruoyiSseTopicExchange SSE消息主题交换机
         * @return 交由 Spring 管理的 RabbitMQSseMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public RabbitMQSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                              SseProperties sseProperties, RabbitTemplate rabbitTemplate,
                                                              @Qualifier("ruoyiSseTopicExchange") TopicExchange ruoyiSseTopicExchange) {
            return new RabbitMQSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), rabbitTemplate, ruoyiSseTopicExchange);
        }

        /**
         * 注册RabbitMQSSE消息消费者。
         *
         * @param ruoyiSseMessageSender SSE消息发送器
         * @return 交由 Spring 管理的 RabbitMQSseMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public RabbitMQSseMessageConsumer ruoyiSseRabbitMQMessageConsumer(RabbitMQSseMessageSender ruoyiSseMessageSender) {
            return new RabbitMQSseMessageConsumer(ruoyiSseMessageSender);
        }

        /**
         * 创建 SSE 使用的 Topic Exchange。
         *
         * @param sseProperties SSE 配置项
         * @return 交由 Spring 管理的 TopicExchange 实例
         * @since 1.0.0
         */
        @Bean
        public TopicExchange ruoyiSseTopicExchange(SseProperties sseProperties) {
            String exchange = sseProperties.getSenderRabbitmq().getExchange();
            Assert.hasText(exchange, "ruoyi.sse.sender-rabbitmq.exchange 不能为空");
            return new TopicExchange(exchange,
                    true,  // durable: 是否持久化
                    false);  // exclusive: 是否排它
        }

    }

    /**
     * 装配KafkaSSE消息发送器组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "kafka")
    public static class KafkaSseMessageSenderConfiguration {

        /**
         * 注册KafkaSSE消息发送器。
         *
         * @param ruoyiSseEmitterSessionManager SSE 连接管理器
         * @param sseProperties SSE 配置项
         * @param kafkaTemplate Kafka消息发送模板
         * @return 交由 Spring 管理的 KafkaSseMessageSender 实例
         * @since 1.0.0
         */
        @Bean
        public KafkaSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties, KafkaTemplate<Object, Object> kafkaTemplate) {
            String topic = sseProperties.getSenderKafka().getTopic();
            Assert.hasText(topic, "ruoyi.sse.sender-kafka.topic 不能为空");
            return new KafkaSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), kafkaTemplate, topic);
        }

        /**
         * 注册KafkaSSE消息消费者。
         *
         * @param ruoyiSseMessageSender SSE消息发送器
         * @return 交由 Spring 管理的 KafkaSseMessageConsumer 实例
         * @since 1.0.0
         */
        @Bean
        public KafkaSseMessageConsumer ruoyiSseKafkaMessageConsumer(KafkaSseMessageSender ruoyiSseMessageSender) {
            return new KafkaSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

}
