package com.ruoyi.framework.dict.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 限定字段取值所属的字典类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({
        ElementType.METHOD,
        ElementType.FIELD,
        ElementType.ANNOTATION_TYPE,
        ElementType.CONSTRUCTOR,
        ElementType.PARAMETER,
        ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(
        validatedBy = {InDictValidator.class, InDictCollectionValidator.class}
)
public @interface InDict {

    /**
     * 数据字典 type。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    String type();

    /**
     * 指定校验失败时的提示信息。
     *
     * @return 校验失败时使用的消息模板
     * @since 1.0.0
     */
    String message() default "必须在指定范围 {value}";

    /**
     * 指定当前约束适用的校验组。
     *
     * @return 参与校验的分组类型
     * @since 1.0.0
     */
    Class<?>[] groups() default {};

    /**
     * 指定随校验约束传递的附加信息类型。
     *
     * @return 校验约束的附加信息类型
     * @since 1.0.0
     */
    Class<? extends Payload>[] payload() default {};

}
