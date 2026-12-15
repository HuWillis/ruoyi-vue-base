package com.ruoyi.workflow.task.model.enums;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程任务的加签类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmTaskSignTypeEnum {

    /**
     * 向前加签，需要前置任务审批完成，才回到原审批人。
     *
     * @since 1.0.0
     */
    BEFORE("before", "向前加签"),
    /**
     * 向后加签，需要后置任务全部审批完，才会通过原审批人节点。
     *
     * @since 1.0.0
     */
    AFTER("after", "向后加签");

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final String type;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 根据类型值获取名称。
     *
     * @param type 类型
     * @return 处理后的字符串，无结果时为 null
     * @since 1.0.0
     */
    public static String nameOfType(String type) {
        for (BpmTaskSignTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value.name;
            }
        }
        return null;
    }

    /**
     * 根据给定参数创建实例。
     *
     * @param type 类型
     * @return 流程任务的加签类型枚举
     * @since 1.0.0
     */
    public static BpmTaskSignTypeEnum of(String type) {
        return ArrayUtil.firstMatch(value -> value.getType().equals(type), values());
    }

}
