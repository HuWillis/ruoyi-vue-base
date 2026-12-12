package com.ruoyi.framework.ratelimiter.core.aop;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.framework.ratelimiter.core.annotation.RateLimiter;
import com.ruoyi.framework.ratelimiter.core.keyresolver.RateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.redis.RateLimiterRedisDAO;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;

/**
 * 拦截声明了 {@link RateLimiter} 注解的方法，实现限流操作。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Aspect
@Slf4j
public class RateLimiterAspect {

    /**
     * RateLimiterKeyResolver 集合。
     *
     * @since 1.0.0
     */
    private final Map<Class<? extends RateLimiterKeyResolver>, RateLimiterKeyResolver> keyResolvers;

    /**
     * 限流器的Redis读写操作。
     *
     * @since 1.0.0
     */
    private final RateLimiterRedisDAO rateLimiterRedisDAO;

    /**
     * 创建 RateLimiterAspect 实例并初始化键Resolvers、限流器RedisDAO。
     *
     * @param keyResolvers 参与处理的元素集合
     * @param rateLimiterRedisDAO 限流 Redis DAO
     * @since 1.0.0
     */
    public RateLimiterAspect(List<RateLimiterKeyResolver> keyResolvers, RateLimiterRedisDAO rateLimiterRedisDAO) {
        this.keyResolvers = CollectionUtils.convertMap(keyResolvers, RateLimiterKeyResolver::getClass);
        this.rateLimiterRedisDAO = rateLimiterRedisDAO;
    }

    /**
     * 执行前准备切点。
     *
     * @param joinPoint 切面连接点
     * @param rateLimiter 限流注解
     * @since 1.0.0
     */
    @Before("@annotation(rateLimiter)")
    public void beforePointCut(JoinPoint joinPoint, RateLimiter rateLimiter) {
        // 获得 RateLimiterKeyResolver 对象
        RateLimiterKeyResolver keyResolver = keyResolvers.get(rateLimiter.keyResolver());
        Assert.notNull(keyResolver, "找不到对应的 RateLimiterKeyResolver");
        // 解析 Key
        String key = keyResolver.resolver(joinPoint, rateLimiter);

        // 获取 1 次限流
        boolean success = rateLimiterRedisDAO.tryAcquire(key,
                rateLimiter.count(), rateLimiter.time(), rateLimiter.timeUnit());
        if (!success) {
            log.info("[beforePointCut][方法({}) 参数({}) 请求过于频繁]", joinPoint.getSignature().toString(), joinPoint.getArgs());
            String message = StrUtil.blankToDefault(rateLimiter.message(),
                    GlobalErrorCodeConstants.TOO_MANY_REQUESTS.getMsg());
            throw new ServiceException(GlobalErrorCodeConstants.TOO_MANY_REQUESTS.getCode(), message);
        }
    }

}

