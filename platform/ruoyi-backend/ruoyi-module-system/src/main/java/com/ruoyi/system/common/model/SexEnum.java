package com.ruoyi.system.common.model;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_user_sex", name = "用户性别",
        code = "sex")
public enum SexEnum {

    /**
     * 男。
     *
     * @since 1.0.0
     */
    @DictItem(label = "男", color = "primary", sort = 1)
    MALE(1),
    /**
     * 女。
     *
     * @since 1.0.0
     */
    @DictItem(label = "女", color = "success", sort = 2)
    FEMALE(2),
    /* 未知 */
    /**
     * 未知类型。
     *
     * @since 1.0.0
     */
    @DictItem(label = "未知", selectable = false)
    UNKNOWN(0);

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    private final Integer sex;

}
