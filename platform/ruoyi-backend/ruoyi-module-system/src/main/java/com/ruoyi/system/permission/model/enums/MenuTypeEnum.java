package com.ruoyi.system.permission.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_menu_type", name = "菜单类型",
        code = "type")
public enum MenuTypeEnum {

    /**
     * 目录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "目录", sort = 1)
    DIR(1),
    /**
     * 菜单。
     *
     * @since 1.0.0
     */
    @DictItem(label = "菜单", sort = 2)
    MENU(2),
    /**
     * 按钮。
     *
     * @since 1.0.0
     */
    @DictItem(label = "按钮", sort = 3)
    BUTTON(3)
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
