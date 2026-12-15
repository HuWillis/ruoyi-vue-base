package com.ruoyi.framework.ratelimiter.core.annotation;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.framework.idempotent.core.keyresolver.impl.ExpressionIdempotentKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.RateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.impl.ClientIpRateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.impl.DefaultRateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.impl.ServerNodeRateLimiterKeyResolver;
import com.ruoyi.framework.ratelimiter.core.keyresolver.impl.UserRateLimiterKeyResolver;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 限流注解。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

    /**
     * 限流的时间，默认为 1 秒。
     *
     * @return 配置的时间值
     * @since 1.0.0
     */
    int time() default 1;
    /**
     * 时间单位，默认为 SECONDS 秒。
     *
     * @return 时间参数使用的单位
     * @since 1.0.0
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 限流次数。
     *
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    int count() default 100;

    /**
     * 提示信息，请求过快的提示。
     *
     * @return 校验失败时使用的消息模板
     * @see GlobalErrorCodeConstants#TOO_MANY_REQUESTS
     * @since 1.0.0
     */
    String message() default ""; // 为空时，使用 TOO_MANY_REQUESTS 错误提示

    /**
     * 使用的 Key 解析器。
     *
     * @return 生成请求标识的解析器类型
     * @see DefaultRateLimiterKeyResolver 全局级别
     * @see UserRateLimiterKeyResolver 用户 ID 级别
     * @see ClientIpRateLimiterKeyResolver 用户 IP 级别
     * @see ServerNodeRateLimiterKeyResolver 服务器 Node 级别
     * @see ExpressionIdempotentKeyResolver 自定义表达式，通过 {@link #keyArg()} 计算
     * @since 1.0.0
     */
    Class<? extends RateLimiterKeyResolver> keyResolver() default DefaultRateLimiterKeyResolver.class;
    /**
     * 使用的 Key 参数。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String keyArg() default "";

}
