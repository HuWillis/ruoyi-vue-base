package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 多人审批方式的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmUserTaskApproveMethodEnum implements ArrayValuable<Integer> {

    /**
     * 随机挑选一人审批。
     *
     * @since 1.0.0
     */
    RANDOM(1, "随机挑选一人审批", null),
    /**
     * 会签（按通过比例）。
     *
     * @since 1.0.0
     */
    RATIO(2, "多人会签(按通过比例)", "${ nrOfCompletedInstances/nrOfInstances >= %s}"),
    /**
     * 或签（通过只需一人，拒绝只需一人）。
     *
     * @since 1.0.0
     */
    ANY(3, "多人或签(一人通过或拒绝)", "${ nrOfCompletedInstances > 0 }"),
    /**
     * 依次审批。
     *
     * @since 1.0.0
     */
    SEQUENTIAL(4, "依次审批", "${ nrOfCompletedInstances >= nrOfInstances }");

    /**
     * 审批方式。
     *
     * @since 1.0.0
     */
    private final Integer method;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;
    /**
     * 完成表达式。
     *
     * @since 1.0.0
     */
    private final String completionCondition;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmUserTaskApproveMethodEnum::getMethod).toArray(Integer[]::new);

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param method 目标方法
     * @return BPM 多人审批方式的枚举
     * @since 1.0.0
     */
    public static BpmUserTaskApproveMethodEnum valueOf(Integer method) {
        return ArrayUtil.firstMatch(item -> item.getMethod().equals(method), values());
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
