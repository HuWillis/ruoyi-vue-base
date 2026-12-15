package com.ruoyi.framework.mq.redis.config;

import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.mq.redis.core.interceptor.RedisMessageInterceptor;
import com.ruoyi.framework.redis.config.RuoyiRedisAutoConfiguration;
import io.opentelemetry.api.trace.Tracer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/**
 * Redis 消息队列 Producer 配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@AutoConfiguration(after = RuoyiRedisAutoConfiguration.class)
public class RuoyiRedisMQProducerAutoConfiguration {

    /**
     * 封装Redis消息发送与消费操作。
     *
     * @param redisTemplate Redis操作模板
     * @param tracers 应用中可选的链路追踪器
     * @param interceptors 参与处理的元素集合
     * @return 交由 Spring 管理的 RedisMQTemplate 实例
     * @since 1.0.0
     */
    @Bean
    public RedisMQTemplate redisMQTemplate(StringRedisTemplate redisTemplate, ObjectProvider<Tracer> tracers,
                                           List<RedisMessageInterceptor> interceptors) {
        RedisMQTemplate redisMQTemplate = new RedisMQTemplate(redisTemplate);
        redisMQTemplate.setTracer(tracers.getIfAvailable());
        // 添加拦截器
        interceptors.forEach(redisMQTemplate::addInterceptor);
        return redisMQTemplate;
    }

}
