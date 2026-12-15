package com.ruoyi.framework.encrypt.core.annotation;

import java.lang.annotation.*;

/**
 * HTTP API 加解密注解。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiEncrypt {

    /**
     * 是否对请求参数进行解密，默认 true。
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean request() default true;

    /**
     * 是否对响应结果进行加密，默认 true。
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean response() default true;

}
