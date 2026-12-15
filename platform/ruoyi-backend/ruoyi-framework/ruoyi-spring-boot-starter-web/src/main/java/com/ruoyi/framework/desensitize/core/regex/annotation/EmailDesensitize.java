package com.ruoyi.framework.desensitize.core.regex.annotation;

import com.ruoyi.framework.desensitize.core.base.annotation.DesensitizeBy;
import com.ruoyi.framework.desensitize.core.regex.handler.EmailDesensitizationHandler;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 邮箱脱敏注解。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@DesensitizeBy(handler = EmailDesensitizationHandler.class)
public @interface EmailDesensitize {

    /**
     * 匹配的正则表达式。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String regex() default "(^.)[^@]*(@.*$)";

    /**
     * 替换规则，邮箱;
     * <p>
     * 比如：example@gmail.com 脱敏之后为 e****@gmail.com
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String replacer() default "$1****$2";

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
