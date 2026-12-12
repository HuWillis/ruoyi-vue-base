package com.ruoyi.workflow.listener.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BPM 流程监听器的类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmProcessListenerTypeEnum {

    /**
     * 执行监听器。
     *
     * @since 1.0.0
     */
    EXECUTION("execution", "执行监听器"),
    /**
     * 任务执行器。
     *
     * @since 1.0.0
     */
    TASK("task", "任务执行器");

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final String type;
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    private final String name;

}
