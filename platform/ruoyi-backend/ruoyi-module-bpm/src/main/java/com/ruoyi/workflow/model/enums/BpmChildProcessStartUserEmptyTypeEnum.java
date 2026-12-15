package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 当子流程发起人为空时类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmChildProcessStartUserEmptyTypeEnum implements ArrayValuable<Integer> {

    /**
     * 同主流程发起人。
     *
     * @since 1.0.0
     */
    MAIN_PROCESS_START_USER(1, "同主流程发起人"),
    /**
     * 子流程管理员。
     *
     * @since 1.0.0
     */
    CHILD_PROCESS_ADMIN(2, "子流程管理员"),
    /**
     * 主流程管理员。
     *
     * @since 1.0.0
     */
    MAIN_PROCESS_ADMIN(3, "主流程管理员");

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
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmChildProcessStartUserEmptyTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 按类型值查找对应的枚举项。
     *
     * @param type 类型
     * @return BPM 当子流程发起人为空时类型枚举
     * @since 1.0.0
     */
    public static BpmChildProcessStartUserEmptyTypeEnum typeOf(Integer type) {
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
