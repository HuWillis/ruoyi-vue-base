package com.ruoyi.framework.idempotent.config;

import com.ruoyi.framework.idempotent.core.aop.IdempotentAspect;
import com.ruoyi.framework.idempotent.core.keyresolver.impl.DefaultIdempotentKeyResolver;
import com.ruoyi.framework.idempotent.core.keyresolver.impl.ExpressionIdempotentKeyResolver;
import com.ruoyi.framework.idempotent.core.keyresolver.IdempotentKeyResolver;
import com.ruoyi.framework.idempotent.core.keyresolver.impl.UserIdempotentKeyResolver;
import com.ruoyi.framework.idempotent.core.redis.IdempotentRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import com.ruoyi.framework.redis.config.RuoyiRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/**
 * 装配幂等校验切面和请求标识解析器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = RuoyiRedisAutoConfiguration.class)
public class RuoyiIdempotentConfiguration {

    /**
     * 拦截标记为幂等的请求并检查重复提交。
     *
     * @param keyResolvers 参与处理的元素集合
     * @param idempotentRedisDAO 幂等 Redis DAO
     * @return 交由 Spring 管理的 IdempotentAspect 实例
     * @since 1.0.0
     */
    @Bean
    public IdempotentAspect idempotentAspect(List<IdempotentKeyResolver> keyResolvers, IdempotentRedisDAO idempotentRedisDAO) {
        return new IdempotentAspect(keyResolvers, idempotentRedisDAO);
    }

    /**
     * 使用Redis记录幂等键的占用状态。
     *
     * @param stringRedisTemplate 字符串缓存操作模板
     * @return 交由 Spring 管理的 IdempotentRedisDAO 实例
     * @since 1.0.0
     */
    @Bean
    public IdempotentRedisDAO idempotentRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new IdempotentRedisDAO(stringRedisTemplate);
    }

    // ========== 各种 IdempotentKeyResolver Bean ==========

    /**
     * 按默认请求规则生成幂等键。
     *
     * @return 交由 Spring 管理的 DefaultIdempotentKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public DefaultIdempotentKeyResolver defaultIdempotentKeyResolver() {
        return new DefaultIdempotentKeyResolver();
    }

    /**
     * 按登录用户生成幂等键。
     *
     * @return 交由 Spring 管理的 UserIdempotentKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public UserIdempotentKeyResolver userIdempotentKeyResolver() {
        return new UserIdempotentKeyResolver();
    }

    /**
     * 按配置的表达式生成幂等键。
     *
     * @return 交由 Spring 管理的 ExpressionIdempotentKeyResolver 实例
     * @since 1.0.0
     */
    @Bean
    public ExpressionIdempotentKeyResolver expressionIdempotentKeyResolver() {
        return new ExpressionIdempotentKeyResolver();
    }

}
