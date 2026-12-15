package com.ruoyi.framework.redis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Cache 配置项，绑定配置前缀 {@code ruoyi.cache}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties("ruoyi.cache")
@Data
@Validated
public class RuoyiCacheProperties {

    /**
     * {@link #redisScanBatchSize} 默认值
     *
     * @since 1.0.0
     */
    private static final Integer REDIS_SCAN_BATCH_SIZE_DEFAULT = 30;

    /**
     * redis scan 一次返回数量。
     *
     * @since 1.0.0
     */
    private Integer redisScanBatchSize = REDIS_SCAN_BATCH_SIZE_DEFAULT;

}
