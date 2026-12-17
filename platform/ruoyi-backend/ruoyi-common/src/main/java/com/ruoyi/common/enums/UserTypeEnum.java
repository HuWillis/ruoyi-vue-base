package com.ruoyi.common.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 全局用户类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
@DictEnum(type = "user_type", name = "用户类型",
        label = "name")
public enum UserTypeEnum implements ArrayValuable<Integer> {

    /**
     * 面向 c 端，普通用户。
     *
     * @since 1.0.0
     */
    @DictItem(selectable = false)
    MEMBER(1, "会员"),
    /**
     * 面向 b 端，管理后台。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 1)
    ADMIN(2, "管理员");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(UserTypeEnum::getValue).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer value;
    /**
     * 类型名。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param value 值
     * @return 全局用户类型枚举
     * @since 1.0.0
     */
    public static UserTypeEnum valueOf(Integer value) {
        return ArrayUtil.firstMatch(userType -> userType.getValue().equals(value), UserTypeEnum.values());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }
}
