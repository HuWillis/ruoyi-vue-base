package com.ruoyi.workflow.listener.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "bpm_process_listener_value_type", name = "BPM 监听器值类型",
        category = DictEnum.Category.BUSINESS, code = "type", label = "name")
public enum BpmProcessListenerValueTypeEnum {

    /**
     * Java 类。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 1)
    CLASS("class", "Java 类"),
    /**
     * 代理表达式。
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 3)
    DELEGATE_EXPRESSION("delegateExpression", "代理表达式"),
    /**
     * 表达式。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 2)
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
