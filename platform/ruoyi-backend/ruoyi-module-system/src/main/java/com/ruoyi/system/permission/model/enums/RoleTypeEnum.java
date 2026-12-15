package com.ruoyi.system.permission.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色类型的可选值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum RoleTypeEnum {

    /**
     * 内置角色。
     *
     * @since 1.0.0
     */
    SYSTEM(1),
    /**
     * 自定义角色。
     *
     * @since 1.0.0
     */
    CUSTOM(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
