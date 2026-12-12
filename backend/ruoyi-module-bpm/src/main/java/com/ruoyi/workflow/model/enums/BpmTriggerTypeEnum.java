package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM Simple 触发器类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmTriggerTypeEnum implements ArrayValuable<Integer> {

    /**
     * BPM => 业务，流程继续执行，无需等待业务。
     *
     * @since 1.0.0
     */
    HTTP_REQUEST(1, "发起 HTTP 请求"),
    /**
     * BPM => 业务 => BPM，流程卡主，等待业务回调。
     *
     * @since 1.0.0
     */
    HTTP_CALLBACK(2, "接收 HTTP 回调"),

    /**
     * 更新流程表单数据。
     *
     * @since 1.0.0
     */
    FORM_UPDATE(10, "更新流程表单数据"),
    /**
     * 删除流程表单数据。
     *
     * @since 1.0.0
     */
    FORM_DELETE(11, "删除流程表单数据"),
    ;

    /**
     * 触发器执行动作类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

    /**
     * 触发器执行动作描述。
     *
     * @since 1.0.0
     */
    private final String desc;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmTriggerTypeEnum::getType).toArray(Integer[]::new);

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
     * 按类型值查找对应的枚举项。
     *
     * @param type 类型
     * @return BPM Simple 触发器类型枚举
     * @since 1.0.0
     */
    public static BpmTriggerTypeEnum typeOf(Integer type) {
        return ArrayUtil.firstMatch(item -> item.getType().equals(type), values());
    }
}
