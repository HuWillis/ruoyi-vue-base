package com.ruoyi.workflow.model.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批节点的操作按钮类型枚举。
 *
 * <p>
 * 与前端 SIMPLE 设计器的 OperationButtonType 枚举一致
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmOperationButtonTypeEnum implements ArrayValuable<Integer> {

    /**
     * 通过。
     *
     * @since 1.0.0
     */
    APPROVE(1, "通过"),
    /**
     * 拒绝。
     *
     * @since 1.0.0
     */
    REJECT(2, "拒绝"),
    /**
     * 转办。
     *
     * @since 1.0.0
     */
    TRANSFER(3, "转办"),
    /**
     * 委派。
     *
     * @since 1.0.0
     */
    DELEGATE(4, "委派"),
    /**
     * 加签。
     *
     * @since 1.0.0
     */
    ADD_SIGN(5, "加签"),
    /**
     * 退回。
     *
     * @since 1.0.0
     */
    RETURN(6, "退回"),
    /**
     * 抄送。
     *
     * @since 1.0.0
     */
    COPY(7, "抄送");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmOperationButtonTypeEnum::getType).toArray(Integer[]::new);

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
