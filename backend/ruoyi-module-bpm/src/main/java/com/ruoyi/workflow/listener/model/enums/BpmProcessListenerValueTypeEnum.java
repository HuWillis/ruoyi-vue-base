package com.ruoyi.workflow.listener.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BPM 流程监听器的值类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmProcessListenerValueTypeEnum {

    /**
     * Java 类。
     *
     * @since 1.0.0
     */
    CLASS("class", "Java 类"),
    /**
     * 代理表达式。
     *
     * @since 1.0.0
     */
    DELEGATE_EXPRESSION("delegateExpression", "代理表达式"),
    /**
     * 表达式。
     *
     * @since 1.0.0
     */
    EXPRESSION("expression", "表达式");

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
