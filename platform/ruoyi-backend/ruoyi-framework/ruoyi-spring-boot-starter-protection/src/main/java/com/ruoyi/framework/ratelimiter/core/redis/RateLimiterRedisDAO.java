package com.ruoyi.framework.ratelimiter.core.redis;

import lombok.AllArgsConstructor;
import org.redisson.api.*;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 限流 Redis DAO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
public class RateLimiterRedisDAO {

    /**
     * 限流操作。
     * <p>
     * KEY 格式：rate_limiter:%s // 参数为 uuid
     * VALUE 格式：String
     * 过期时间：不固定
     *
     * @since 1.0.0
     */
    private static final String RATE_LIMITER = "rate_limiter:%s";

    /**
     * Redisson客户端。
     *
     * @since 1.0.0
     */
    private final RedissonClient redissonClient;

    /**
     * 尝试获取限流许可。
     *
     * @param key 键
     * @param count 数量
     * @param time 时间
     * @param timeUnit 时间Unit
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    public Boolean tryAcquire(String key, int count, int time, TimeUnit timeUnit) {
        // 1. 获得 RRateLimiter，并设置 rate 速率
        RRateLimiter rateLimiter = getRRateLimiter(key, count, time, timeUnit);
        // 2. 尝试获取 1 个
        return rateLimiter.tryAcquire();
    }

    /**
     * 按约定格式拼接缓存键。
     *
     * @param key 键
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String formatKey(String key) {
        return String.format(RATE_LIMITER, key);
    }

    /**
     * 获取Redisson限流器。
     *
     * @param key 键
     * @param count 数量
     * @param time 时间
     * @param timeUnit 时间Unit
     * @return 当前键对应的限流器
     * @since 1.0.0
     */
    private RRateLimiter getRRateLimiter(String key, long count, int time, TimeUnit timeUnit) {
        String redisKey = formatKey(key);
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(redisKey);
        long rateInterval = timeUnit.toSeconds(time);
        Duration duration = Duration.ofSeconds(rateInterval);
        // 1. 如果不存在，设置 rate 速率
        RateLimiterConfig config = rateLimiter.getConfig();
        if (config == null) {
            rateLimiter.trySetRate(RateType.OVERALL, count, duration);
            // 原因参见 https://t.zsxq.com/lcR0W
            rateLimiter.expire(duration);
            return rateLimiter;
        }
        // 2. 如果存在，并且配置相同，则直接返回
        if (config.getRateType() == RateType.OVERALL
                && Objects.equals(config.getRate(), count)
                && Objects.equals(config.getRateInterval(), TimeUnit.SECONDS.toMillis(rateInterval))) {
            return rateLimiter;
        }
        // 3. 如果存在，并且配置不同，则进行新建
        rateLimiter.setRate(RateType.OVERALL, count, duration);
        // 原因参见 https://t.zsxq.com/lcR0W
        rateLimiter.expire(duration);
        return rateLimiter;
    }

}
