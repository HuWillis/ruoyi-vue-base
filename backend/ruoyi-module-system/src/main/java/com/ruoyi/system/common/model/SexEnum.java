package com.ruoyi.system.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别的枚举值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SexEnum {

    /**
     * 男。
     *
     * @since 1.0.0
     */
    MALE(1),
    /**
     * 女。
     *
     * @since 1.0.0
     */
    FEMALE(2),
    /* 未知 */
    /**
     * 未知类型。
     *
     * @since 1.0.0
     */
    UNKNOWN(0);

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    private final Integer sex;

}
