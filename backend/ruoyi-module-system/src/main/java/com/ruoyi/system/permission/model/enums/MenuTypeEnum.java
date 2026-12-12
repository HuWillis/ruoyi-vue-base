package com.ruoyi.system.permission.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 菜单类型枚举类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum MenuTypeEnum {

    /**
     * 目录。
     *
     * @since 1.0.0
     */
    DIR(1),
    /**
     * 菜单。
     *
     * @since 1.0.0
     */
    MENU(2),
    /**
     * 按钮。
     *
     * @since 1.0.0
     */
    BUTTON(3)
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
