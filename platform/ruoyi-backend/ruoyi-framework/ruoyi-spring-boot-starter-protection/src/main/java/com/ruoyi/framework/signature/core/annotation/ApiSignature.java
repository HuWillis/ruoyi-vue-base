package com.ruoyi.framework.signature.core.annotation;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;


/**
 * HTTP API 签名注解。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiSignature {

    /**
     * 同一个请求多长时间内有效 默认 60 秒。
     *
     * @return 等待超时阈值
     * @since 1.0.0
     */
    int timeout() default 60;

    /**
     * 时间单位，默认为 SECONDS 秒。
     *
     * @return 时间参数使用的单位
     * @since 1.0.0
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    // ========================== 签名参数 ==========================

    /**
     * 提示信息，签名失败的提示。
     *
     * @return 校验失败时使用的消息模板
     * @see GlobalErrorCodeConstants#BAD_REQUEST
     * @since 1.0.0
     */
    String message() default "签名不正确"; // 为空时，使用 BAD_REQUEST 错误提示

    /**
     * 签名字段：appId 应用ID。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String appId() default "appId";

    /**
     * 签名字段：timestamp 时间戳。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String timestamp() default "timestamp";

    /**
     * 签名字段：nonce 随机数，10 位以上。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String nonce() default "nonce";

    /**
     * sign 客户端签名。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String sign() default "sign";

}
