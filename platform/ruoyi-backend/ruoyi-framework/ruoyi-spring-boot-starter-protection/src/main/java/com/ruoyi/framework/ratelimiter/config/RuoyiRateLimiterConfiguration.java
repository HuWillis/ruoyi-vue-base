package com.ruoyi.framework.ratelimiter.config;

import com.ruoyi.framework.ratelimiter.core.aop.RateLimiterAspect;
import com.ruoyi.framework.ratelimiter.core.keyresolver.RateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.impl.*;
import com.ruoyi.framework.ratelimiter.core.redis.RateLimiterRedisDAO;
import com.ruoyi.framework.redis.config.RuoyiRedisAutoConfiguration;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 装配限流切面和限流键解析器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = RuoyiRedisAutoConfiguration.class)
public class RuoyiRateLimiterConfiguration {

    /**
     * 在受限方法执行前检查访问频率。
     *
     * @param keyResolvers 参与处理的元素集合
     * @param rateLimiterRedisDAO 限流 Redis DAO
     * @return 交由 Spring 管理的 RateLimiterAspect 实例
     * @since 1.0.0
     */
    @Bean
    public RateLimiterAspect rateLimiterAspect(List<RateLimiterKeyResolver> keyResolvers, RateLimiterRedisDAO rateLimiterRedisDAO) {
        return new RateLimiterAspect(keyResolvers, rateLimiterRedisDAO);
    }

    /**
     * 使用Redis记录并判断限流额度。
     *
     * @param redissonClient Redisson客户端
     * @return 交由 Spring 管理的 RateLimiterRedisDAO 实例
     * @since 1.0.0
     */
    @Bean
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public RateLimiterRedisDAO rateLimiterRedisDAO(RedissonClient redissonClient) {
        return new RateLimiterRedisDAO(redissonClient);
    }

    // ========== 各种 RateLimiterRedisDAO Bean ==========

    /**
     * 按默认请求规则生成限流键。
     *
     * @return 交由 Spring 管理的 DefaultRateLimiterKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public DefaultRateLimiterKeyResolver defaultRateLimiterKeyResolver() {
        return new DefaultRateLimiterKeyResolver();
    }

    /**
     * 按登录用户生成限流键。
     *
     * @return 交由 Spring 管理的 UserRateLimiterKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public UserRateLimiterKeyResolver userRateLimiterKeyResolver() {
        return new UserRateLimiterKeyResolver();
    }

    /**
     * 按客户端IP生成限流键。
     *
     * @return 交由 Spring 管理的 ClientIpRateLimiterKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public ClientIpRateLimiterKeyResolver clientIpRateLimiterKeyResolver() {
        return new ClientIpRateLimiterKeyResolver();
    }

    /**
     * 按服务节点生成限流键。
     *
     * @return 交由 Spring 管理的 ServerNodeRateLimiterKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public ServerNodeRateLimiterKeyResolver serverNodeRateLimiterKeyResolver() {
        return new ServerNodeRateLimiterKeyResolver();
    }

    /**
     * 按配置的表达式生成限流键。
     *
     * @return 交由 Spring 管理的 ExpressionRateLimiterKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public ExpressionRateLimiterKeyResolver expressionRateLimiterKeyResolver() {
        return new ExpressionRateLimiterKeyResolver();
    }

}
