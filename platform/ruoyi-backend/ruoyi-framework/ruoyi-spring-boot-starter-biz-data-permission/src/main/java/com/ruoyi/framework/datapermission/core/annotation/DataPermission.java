package com.ruoyi.framework.datapermission.core.annotation;

import com.ruoyi.framework.datapermission.core.rule.DataPermissionRule;

import java.lang.annotation.*;

/**
 * 数据权限注解。
 * <p>
 * 可声明在类或者方法上，标识使用的数据权限规则
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {

    /**
     * 当前类或方法是否开启数据权限。
     * <p>
     * 即使不添加 @DataPermission 注解，默认是开启状态
     * 可通过设置 enable 为 false 禁用
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    boolean enable() default true;

    /**
     * 生效的数据权限规则数组，优先级高于 {@link #excludeRules()}。
     *
     * @return 需要启用的规则类型
     * @since 1.0.0
     */
    Class<? extends DataPermissionRule>[] includeRules() default {};

    /**
     * 排除的数据权限规则数组，优先级最低。
     *
     * @return 需要排除的规则类型
     * @since 1.0.0
     */
    Class<? extends DataPermissionRule>[] excludeRules() default {};

}
