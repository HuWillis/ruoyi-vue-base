package com.ruoyi.system.permission.model.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 数据范围枚举类。
 * <p>
 * 用于实现数据级别的权限
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum DataScopeEnum implements ArrayValuable<Integer> {

    /**
     * 全部数据权限。
     *
     * @since 1.0.0
     */
    ALL(1),

    /**
     * 指定部门数据权限。
     *
     * @since 1.0.0
     */
    DEPT_CUSTOM(2),
    /**
     * 部门数据权限。
     *
     * @since 1.0.0
     */
    DEPT_ONLY(3),
    /**
     * 部门及以下数据权限。
     *
     * @since 1.0.0
     */
    DEPT_AND_CHILD(4),

    /**
     * 仅本人数据权限。
     *
     * @since 1.0.0
     */
    SELF(5);

    /**
     * 范围。
     *
     * @since 1.0.0
     */
    private final Integer scope;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DataScopeEnum::getScope).toArray(Integer[]::new);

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
