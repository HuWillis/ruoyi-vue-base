package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 子流程多实例来源类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmChildProcessMultiInstanceSourceTypeEnum implements ArrayValuable<Integer> {

    /**
     * 固定数量。
     *
     * @since 1.0.0
     */
    FIXED_QUANTITY(1, "固定数量"),
    /**
     * 数字表单。
     *
     * @since 1.0.0
     */
    NUMBER_FORM(2, "数字表单"),
    /**
     * 多选表单。
     *
     * @since 1.0.0
     */
    MULTIPLE_FORM(3, "多选表单");

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmChildProcessMultiInstanceSourceTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 按类型值查找对应的枚举项。
     *
     * @param type 类型
     * @return BPM 子流程多实例来源类型枚举
     * @since 1.0.0
     */
    public static BpmChildProcessMultiInstanceSourceTypeEnum typeOf(Integer type) {
        return ArrayUtil.firstMatch(item -> item.getType().equals(type), values());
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
