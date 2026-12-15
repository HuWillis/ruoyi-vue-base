package com.ruoyi.framework.apilog.core.annotation;

import com.ruoyi.framework.apilog.core.enums.OperateTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 访问日志注解。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiAccessLog {

    // ========== 开关字段 ==========

    /**
     * 是否记录访问日志。
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean enable() default true;
    /**
     * 是否记录请求参数。
     * <p>
     * 默认记录，主要考虑请求数据一般不大。可手动设置为 false 进行关闭
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean requestEnable() default true;
    /**
     * 是否记录响应结果。
     * <p>
     * 默认不记录，主要考虑响应数据可能比较大。可手动设置为 true 进行打开
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean responseEnable() default false;
    /**
     * 敏感参数数组。
     * <p>
     * 添加后，请求参数、响应结果不会记录该参数
     *
     * @return 脱敏后的键集合
     * @since 1.0.0
     */
    String[] sanitizeKeys() default {};

    // ========== 模块字段 ==========

    /**
     * 操作模块。
     * <p>
     * 为空时，会尝试读取 {@link io.swagger.v3.oas.annotations.tags.Tag#name()} 属性
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String operateModule() default "";
    /**
     * 操作名。
     * <p>
     * 为空时，会尝试读取 {@link io.swagger.v3.oas.annotations.Operation#summary()} 属性
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String operateName() default "";
    /**
     * 操作分类。
     * <p>
     * 实际并不是数组，因为枚举不能设置 null 作为默认值
     *
     * @return 操作日志的操作类型
     * @since 1.0.0
     */
    OperateTypeEnum[] operateType() default {};

}
