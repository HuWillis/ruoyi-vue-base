package com.ruoyi.framework.idempotent.core.redis;

import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 幂等 Redis DAO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
public class IdempotentRedisDAO {

    /**
     * 幂等操作。
     * <p>
     * KEY 格式：idempotent:%s // 参数为 uuid
     * VALUE 格式：String
     * 过期时间：不固定
     *
     * @since 1.0.0
     */
    private static final String IDEMPOTENT = "idempotent:%s";

    /**
     * Redis操作模板。
     *
     * @since 1.0.0
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * 仅在键不存在时写入指定值。
     *
     * @param key 键
     * @param timeout 超时时间
     * @param timeUnit 时间Unit
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    public Boolean setIfAbsent(String key, long timeout, TimeUnit timeUnit) {
        String redisKey = formatKey(key);
        return redisTemplate.opsForValue().setIfAbsent(redisKey, "", timeout, timeUnit);
    }

    /**
     * 删除指定记录。
     *
     * @param key 键
     * @since 1.0.0
     */
    public void delete(String key) {
        String redisKey = formatKey(key);
        redisTemplate.delete(redisKey);
    }

    /**
     * 按约定格式拼接缓存键。
     *
     * @param key 键
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String formatKey(String key) {
        return String.format(IDEMPOTENT, key);
    }

}
