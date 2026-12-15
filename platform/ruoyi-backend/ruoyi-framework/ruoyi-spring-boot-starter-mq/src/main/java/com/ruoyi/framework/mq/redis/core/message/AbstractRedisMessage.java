package com.ruoyi.framework.mq.redis.core.message;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * Redis 消息抽象基类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public abstract class AbstractRedisMessage {

    /**
     * 头。
     *
     * @since 1.0.0
     */
    private Map<String, String> headers = new HashMap<>();

    /**
     * 获取请求头。
     *
     * @param key 键
     * @return 请求头
     * @since 1.0.0
     */
    public String getHeader(String key) {
        return headers.get(key);
    }

    /**
     * 添加请求头。
     *
     * @param key 键
     * @param value 值
     * @since 1.0.0
     */
    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

}
