package com.ruoyi.framework.ip.core.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 区域类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum AreaTypeEnum implements ArrayValuable<Integer> {

    /**
     * 国家。
     *
     * @since 1.0.0
     */
    COUNTRY(1, "国家"),
    /**
     * 省份。
     *
     * @since 1.0.0
     */
    PROVINCE(2, "省份"),
    /**
     * 城市。
     *
     * @since 1.0.0
     */
    CITY(3, "城市"),
    /**
     * 县、镇、区等。
     *
     * @since 1.0.0
     */
    DISTRICT(4, "地区"),
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(AreaTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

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
