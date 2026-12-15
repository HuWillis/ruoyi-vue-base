package com.ruoyi.framework.signature.config;

import com.ruoyi.framework.redis.config.RuoyiRedisAutoConfiguration;
import com.ruoyi.framework.signature.core.aop.ApiSignatureAspect;
import com.ruoyi.framework.signature.core.redis.ApiSignatureRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * HTTP API 签名的自动配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = RuoyiRedisAutoConfiguration.class)
public class RuoyiApiSignatureAutoConfiguration {

    /**
     * 在接口执行前校验请求签名。
     *
     * @param signatureRedisDAO HTTP API 签名 Redis DAO
     * @return 交由 Spring 管理的 ApiSignatureAspect 实例
     * @since 1.0.0
     */
    @Bean
    public ApiSignatureAspect signatureAspect(ApiSignatureRedisDAO signatureRedisDAO) {
        return new ApiSignatureAspect(signatureRedisDAO);
    }

    /**
     * 使用Redis保存签名随机串以识别重放。
     *
     * @param stringRedisTemplate 字符串缓存操作模板
     * @return 交由 Spring 管理的 ApiSignatureRedisDAO 实例
     * @since 1.0.0
     */
    @Bean
    public ApiSignatureRedisDAO signatureRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new ApiSignatureRedisDAO(stringRedisTemplate);
    }

}
