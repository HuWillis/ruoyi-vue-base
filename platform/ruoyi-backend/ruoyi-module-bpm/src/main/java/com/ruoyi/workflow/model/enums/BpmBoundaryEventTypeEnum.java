package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BPM 边界事件 (boundary event) 自定义类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmBoundaryEventTypeEnum {

    /**
     * 用户任务超时。
     *
     * @since 1.0.0
     */
    USER_TASK_TIMEOUT(1, "用户任务超时"),
    /**
     * 延迟器超时。
     *
     * @since 1.0.0
     */
    DELAY_TIMER_TIMEOUT(2, "延迟器超时"),
    /**
     * 子流程超时。
     *
     * @since 1.0.0
     */
    CHILD_PROCESS_TIMEOUT(3, "子流程超时");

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
     * @return 匹配的枚举项
     * @since 1.0.0
     */
    public static BpmBoundaryEventTypeEnum typeOf(Integer type) {
        return ArrayUtil.firstMatch(eventType -> eventType.getType().equals(type), values());
    }

}
