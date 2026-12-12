package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 仿钉钉的流程器设计器条件节点的条件类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmSimpleModeConditionTypeEnum implements ArrayValuable<Integer> {

    /**
     * 条件表达式。
     *
     * @since 1.0.0
     */
    EXPRESSION(1, "条件表达式"),
    /**
     * 条件规则。
     *
     * @since 1.0.0
     */
    RULE(2, "条件规则");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmSimpleModeConditionTypeEnum::getType).toArray(Integer[]::new);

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
     * 查找与给定值对应的枚举项。
     *
     * @param type 类型
     * @return 仿钉钉的流程器设计器条件节点的条件类型
     * @since 1.0.0
     */
    public static BpmSimpleModeConditionTypeEnum valueOf(Integer type) {
        return ArrayUtil.firstMatch(nodeType -> nodeType.getType().equals(type), values());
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
