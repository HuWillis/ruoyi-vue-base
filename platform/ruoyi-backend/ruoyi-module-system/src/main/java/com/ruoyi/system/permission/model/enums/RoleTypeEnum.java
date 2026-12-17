package com.ruoyi.system.permission.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_role_type", name = "角色类型",
        code = "type")
public enum RoleTypeEnum {

    /**
     * 内置角色。
     *
     * @since 1.0.0
     */
    @DictItem(label = "内置", color = "danger", sort = 1)
    SYSTEM(1),
    /**
     * 自定义角色。
     *
     * @since 1.0.0
     */
    @DictItem(label = "自定义", color = "primary", sort = 2)
    CUSTOM(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
