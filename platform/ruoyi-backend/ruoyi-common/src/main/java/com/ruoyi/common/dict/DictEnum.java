package com.ruoyi.common.dict;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将枚举注册为跨端字典。启动时读取一次枚举属性，展示配置不改变业务编码。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DictEnum {

    /**
     * 字典类型，须在所有模块内唯一。
     *
     * @return 跨模块唯一的类型编码
     * @since 1.0.0
     */
    String type();

    /**
     * 管理端显示的类型名。
     *
     * @return 字典管理页标题
     * @since 1.0.0
     */
    String name();

    /**
     * 系统和业务字典由模块声明，动态字典由租户维护。
     *
     * @return 系统字典或业务字典，默认系统字典
     * @since 1.0.0
     */
    Category category() default Category.SYSTEM;

    /**
     * 枚举编码的 JavaBean 属性名。
     *
     * @return 默认读取 value 属性
     * @since 1.0.0
     */
    String code() default "value";

    /**
     * 未单独设置标签时使用的 JavaBean 属性名。
     *
     * @return 默认读取 label 属性
     * @since 1.0.0
     */
    String label() default "label";

    /**
     * 保留已退出业务流程的编码，供历史回显。
     *
     * @return 不再用于选择的旧编码，默认为空
     * @since 1.0.0
     */
    DictItem[] history() default {};

    /**
     * 字典来源分类。
     *
     * @since 1.0.0
     */
    enum Category {
        /** 系统内置定义。 */
        SYSTEM,
        /** 业务模块定义。 */
        BUSINESS,
        /** 租户自定义。 */
        DYNAMIC
    }
}
