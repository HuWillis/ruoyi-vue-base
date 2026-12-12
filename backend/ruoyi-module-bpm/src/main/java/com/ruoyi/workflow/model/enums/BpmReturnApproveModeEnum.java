package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 用户任务退回后的审批方式枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmReturnApproveModeEnum implements ArrayValuable<Integer> {

    /**
     * 默认：流程跳转到退回的节点，从该节点重新依次审批。
     *
     * @since 1.0.0
     */
    RESTART(1, "重新依次审批"),
    /**
     * 任务不跳转，退回节点的处理人修改表单后，回到当前节点继续审批。仅单人审批的节点生效，否则仍 RESTART。
     *
     * @since 1.0.0
     */
    RESUME_SOURCE(2, "从当前节点审批");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmReturnApproveModeEnum::getType).toArray(Integer[]::new);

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
     * 按类型值查找对应的枚举项。
     *
     * @param type 类型
     * @return BPM 用户任务退回后的审批方式枚举
     * @since 1.0.0
     */
    public static BpmReturnApproveModeEnum typeOf(Integer type) {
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
