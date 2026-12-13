package com.ruoyi.framework.desensitize.core.annotation;

import com.ruoyi.framework.desensitize.core.DesensitizeTest;
import com.ruoyi.framework.desensitize.core.handler.AddressHandler;
import com.ruoyi.framework.desensitize.core.base.annotation.DesensitizeBy;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 地址。
 * <p>
 * 用于 {@link DesensitizeTest} 测试使用
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@DesensitizeBy(handler = AddressHandler.class)
public @interface Address {

    /**
     * 替换匹配到的文本。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String replacer() default "*";

}
