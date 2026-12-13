package com.ruoyi.framework.desensitize.core.slider.annotation;

import com.ruoyi.framework.desensitize.core.base.annotation.DesensitizeBy;
import com.ruoyi.framework.desensitize.core.slider.handler.MobileDesensitization;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 手机号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@DesensitizeBy(handler = MobileDesensitization.class)
public @interface MobileDesensitize {

    /**
     * 前缀保留长度。
     *
     * @return 前缀保留的字符数
     * @since 1.0.0
     */
    int prefixKeep() default 3;

    /**
     * 后缀保留长度。
     *
     * @return 尾部保留的明文字符数
     * @since 1.0.0
     */
    int suffixKeep() default 4;

    /**
     * 替换规则，手机号;比如：13248765917 脱敏之后为 132****5917。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String replacer() default "*";

    /**
     * 是否禁用脱敏。
     * <p>
     * 支持 Spring EL 表达式，如果返回 true 则跳过脱敏
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String disable() default "";

}
