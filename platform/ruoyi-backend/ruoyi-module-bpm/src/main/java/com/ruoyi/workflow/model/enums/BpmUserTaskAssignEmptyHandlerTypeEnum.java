package com.ruoyi.workflow.model.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * BPM 用户任务的审批人为空时，处理类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Getter
public enum BpmUserTaskAssignEmptyHandlerTypeEnum implements ArrayValuable<Integer> {

    /**
     * 自动通过。
     *
     * @since 1.0.0
     */
    APPROVE(1),
    /**
     * 自动拒绝。
     *
     * @since 1.0.0
     */
    REJECT(2),
    /**
     * 指定人员审批。
     *
     * @since 1.0.0
     */
    ASSIGN_USER(3),
    /**
     * 转交给流程管理员。
     *
     * @since 1.0.0
     */
    ASSIGN_ADMIN(4),
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmUserTaskAssignEmptyHandlerTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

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
