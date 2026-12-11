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
 * SSE 自动配置，默认关闭，通过 ruoyi.sse.enable=true 开启
 *
 * 1. 消息发送器按 ruoyi.sse.sender-type 创建，MQ 使用 ruoyi.sse.sender-xxx 配置，与 WebSocket 的发送器、消息、Consumer 相互独立
 * 2. Bean 名称统一使用 ruoyiSse 前缀，与 AI 等模块自有的 SSE 生成流隔离
 *
 * @author 芋道源码
 */
@AutoConfiguration(before = RuoyiRedisMQConsumerAutoConfiguration.class) // before RuoyiRedisMQConsumerAutoConfiguration 的原因是，需要保证 RedisSseMessageConsumer 先创建，才能创建 RedisMessageListenerContainer
@ConditionalOnProperty(prefix = "ruoyi.sse", name = "enable", havingValue = "true")
@EnableConfigurationProperties(SseProperties.class)
public class RuoyiSseAutoConfiguration {

    @Bean
    public SseEmitterSessionManager ruoyiSseEmitterSessionManager(SseProperties sseProperties) {
        return new SseEmitterSessionManager(sseProperties.getSendTimeout().toMillis());
    }

    @Bean
    public SseHeartbeatScheduler ruoyiSseHeartbeatScheduler(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                            SseProperties sseProperties) {
        return new SseHeartbeatScheduler(ruoyiSseEmitterSessionManager,
                sseProperties.getHeartbeatInterval().toMillis(), sseProperties.getSendTimeout().toMillis());
    }

    @Bean
    public SseController ruoyiSseController(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                            SseProperties sseProperties) {
        return new SseController(ruoyiSseEmitterSessionManager, sseProperties);
    }

    // ==================== Sender 相关 ====================

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "local", matchIfMissing = true)
    public static class LocalSseMessageSenderConfiguration {

        @Bean
        public LocalSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties) {
            return new LocalSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures());
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "redis")
    public static class RedisSseMessageSenderConfiguration {

        @Bean
        public RedisSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties, RedisMQTemplate redisMQTemplate) {
            return new RedisSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), redisMQTemplate);
        }

        @Bean
        public RedisSseMessageConsumer ruoyiSseRedisMessageConsumer(RedisSseMessageSender ruoyiSseMessageSender) {
            return new RedisSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "rocketmq")
    public static class RocketMQSseMessageSenderConfiguration {

        @Bean
        public RocketMQSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                              SseProperties sseProperties, RocketMQTemplate rocketMQTemplate) {
            String topic = sseProperties.getSenderRocketmq().getTopic();
            Assert.hasText(topic, "ruoyi.sse.sender-rocketmq.topic 不能为空");
            return new RocketMQSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), rocketMQTemplate, topic);
        }

        @Bean
        public RocketMQSseMessageConsumer ruoyiSseRocketMQMessageConsumer(RocketMQSseMessageSender ruoyiSseMessageSender) {
            return new RocketMQSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "rabbitmq")
    public static class RabbitMQSseMessageSenderConfiguration {

        @Bean
        public RabbitMQSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                              SseProperties sseProperties, RabbitTemplate rabbitTemplate,
                                                              @Qualifier("ruoyiSseTopicExchange") TopicExchange ruoyiSseTopicExchange) {
            return new RabbitMQSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), rabbitTemplate, ruoyiSseTopicExchange);
        }

        @Bean
        public RabbitMQSseMessageConsumer ruoyiSseRabbitMQMessageConsumer(RabbitMQSseMessageSender ruoyiSseMessageSender) {
            return new RabbitMQSseMessageConsumer(ruoyiSseMessageSender);
        }

        /**
         * 创建 SSE 使用的 Topic Exchange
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

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "ruoyi.sse", name = "sender-type", havingValue = "kafka")
    public static class KafkaSseMessageSenderConfiguration {

        @Bean
        public KafkaSseMessageSender ruoyiSseMessageSender(SseEmitterSessionManager ruoyiSseEmitterSessionManager,
                                                           SseProperties sseProperties, KafkaTemplate<Object, Object> kafkaTemplate) {
            String topic = sseProperties.getSenderKafka().getTopic();
            Assert.hasText(topic, "ruoyi.sse.sender-kafka.topic 不能为空");
            return new KafkaSseMessageSender(ruoyiSseEmitterSessionManager,
                    sseProperties.getSendTimeout().toMillis(), sseProperties.getMaxSendFailures(), kafkaTemplate, topic);
        }

        @Bean
        public KafkaSseMessageConsumer ruoyiSseKafkaMessageConsumer(KafkaSseMessageSender ruoyiSseMessageSender) {
            return new KafkaSseMessageConsumer(ruoyiSseMessageSender);
        }

    }

}
