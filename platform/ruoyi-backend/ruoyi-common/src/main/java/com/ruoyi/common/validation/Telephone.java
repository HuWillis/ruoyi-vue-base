package com.ruoyi.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * 校验固定电话号码格式。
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
        validatedBy = TelephoneValidator.class
)
public @interface Telephone {

    /**
     * 指定校验失败时的提示信息。
     *
     * @return 校验失败时使用的消息模板
     * @since 1.0.0
     */
    String message() default "电话格式不正确";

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
