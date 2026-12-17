package com.ruoyi.common.dict;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 枚举项的可选展示配置。默认沿用枚举标签及声明顺序。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DictItem {

    /**
     * 仅历史项需要显式填写编码。
     *
     * @return 历史编码，枚举项直接读取枚举属性
     * @since 1.0.0
     */
    String code() default "";

    /**
     * 自定义默认标签。
     *
     * @return 未指定时沿用枚举标签
     * @since 1.0.0
     */
    String label() default "";

    /**
     * 默认标签颜色。
     *
     * @return 标签样式，默认无颜色
     * @since 1.0.0
     */
    String color() default "";

    /**
     * 非负排序，负数表示使用声明顺序。
     *
     * @return 默认值 -1 按声明顺序排列
     * @since 1.0.0
     */
    int sort() default -1;

    /**
     * 内部值或历史值可回显，不作为新增选项。
     *
     * @return 允许选择时返回 true，默认允许
     * @since 1.0.0
     */
    boolean selectable() default true;
}
