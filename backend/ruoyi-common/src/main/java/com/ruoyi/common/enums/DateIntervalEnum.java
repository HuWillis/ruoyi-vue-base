package com.ruoyi.common.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 时间间隔的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum DateIntervalEnum implements ArrayValuable<Integer> {

    /**
     * 特殊：字典里，暂时不会有这个枚举！！！因为大多数情况下，用不到这个间隔。
     *
     * @since 1.0.0
     */
    HOUR(0, "小时"),
    /**
     * 天。
     *
     * @since 1.0.0
     */
    DAY(1, "天"),
    /**
     * 周。
     *
     * @since 1.0.0
     */
    WEEK(2, "周"),
    /**
     * 月。
     *
     * @since 1.0.0
     */
    MONTH(3, "月"),
    /**
     * 季度。
     *
     * @since 1.0.0
     */
    QUARTER(4, "季度"),
    /**
     * 年。
     *
     * @since 1.0.0
     */
    YEAR(5, "年")
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DateIntervalEnum::getInterval).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer interval;
    /**
     * 名称。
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

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param interval 间隔值
     * @return 时间间隔的枚举
     * @since 1.0.0
     */
    public static DateIntervalEnum valueOf(Integer interval) {
        return ArrayUtil.firstMatch(item -> item.getInterval().equals(interval), DateIntervalEnum.values());
    }

}