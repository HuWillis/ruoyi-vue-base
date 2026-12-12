package com.ruoyi.infra.codegen.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代码生成器的字段过滤条件枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum CodegenColumnListConditionEnum {

    /**
     * 等于。
     *
     * @since 1.0.0
     */
    EQ("="),
    /**
     * 不等于。
     *
     * @since 1.0.0
     */
    NE("!="),
    /**
     * 大于。
     *
     * @since 1.0.0
     */
    GT(">"),
    /**
     * 大于或等于。
     *
     * @since 1.0.0
     */
    GTE(">="),
    /**
     * 小于。
     *
     * @since 1.0.0
     */
    LT("<"),
    /**
     * 小于或等于。
     *
     * @since 1.0.0
     */
    LTE("<="),
    /**
     * 模糊匹配。
     *
     * @since 1.0.0
     */
    LIKE("LIKE"),
    /**
     * 区间匹配。
     *
     * @since 1.0.0
     */
    BETWEEN("BETWEEN");

    /**
     * 条件。
     *
     * @since 1.0.0
     */
    private final String condition;

}
