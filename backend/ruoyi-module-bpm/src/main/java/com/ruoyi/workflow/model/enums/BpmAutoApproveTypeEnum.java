package com.ruoyi.workflow.model.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 自动去重的类型的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmAutoApproveTypeEnum implements ArrayValuable<Integer> {

    /**
     * 不自动通过。
     *
     * @since 1.0.0
     */
    NONE(0, "不自动通过"),
    /**
     * 仅审批一次，后续重复的审批节点均自动通过。
     *
     * @since 1.0.0
     */
    APPROVE_ALL(1, "仅审批一次，后续重复的审批节点均自动通过"),
    /**
     * 仅针对连续审批的节点自动通过。
     *
     * @since 1.0.0
     */
    APPROVE_SEQUENT(2, "仅针对连续审批的节点自动通过");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmAutoApproveTypeEnum::getType).toArray(Integer[]::new);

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
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}