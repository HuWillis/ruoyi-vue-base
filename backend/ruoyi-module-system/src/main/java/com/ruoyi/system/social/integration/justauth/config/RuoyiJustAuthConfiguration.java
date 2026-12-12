package com.ruoyi.system.social.integration.justauth.config;

import com.ruoyi.system.social.integration.justauth.core.AuthRequestFactory;
import com.xkcoding.justauth.autoconfigure.JustAuthProperties;
import com.xkcoding.justauth.support.cache.RedisStateCache;
import me.zhyd.oauth.cache.AuthStateCache;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * JustAuth 配置类 TODO 芋艿：等 justauth 1.4.1 版本发布！！！
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({JustAuthProperties.class})
public class RuoyiJustAuthConfiguration {

    /**
     * 按第三方平台配置创建授权请求。
     *
     * @param properties 配置属性
     * @param authStateCache 认证状态缓存
     * @return 交由 Spring 管理的 AuthRequestFactory 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnProperty(
            prefix = "justauth",
            value = {"enabled"},
            havingValue = "true",
            matchIfMissing = true
    )
    public AuthRequestFactory authRequestFactory(JustAuthProperties properties, AuthStateCache authStateCache) {
        return new AuthRequestFactory(properties, authStateCache);
    }

    /**
     * 暂存第三方授权请求的状态值。
     *
     * @param justAuthRedisCacheTemplate 第三方登录状态缓存
     * @param justAuthProperties 第三方登录配置
     * @return 交由 Spring 管理的 AuthStateCache 实例
     * @since 1.0.0
     */
    @Bean
    public AuthStateCache authStateCache(RedisTemplate<String, String> justAuthRedisCacheTemplate,
                                         JustAuthProperties justAuthProperties) {
        return new RedisStateCache(justAuthRedisCacheTemplate, justAuthProperties.getCache());
    }

}
