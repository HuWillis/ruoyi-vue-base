package com.ruoyi.workflow.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 模型的类型的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_model_type", name = "BPM 流程模型类型",
        category = DictEnum.Category.BUSINESS, code = "type", label = "name")
public enum BpmModelTypeEnum implements ArrayValuable<Integer> {

    /**
     * BPMN 设计器。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 10)
    BPMN(10, "BPMN 设计器"), // https://bpmn.io/toolkit/bpmn-js/
    /**
     * 参考钉钉、飞书工作流的设计器。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 20)
    SIMPLE(20, "SIMPLE 设计器");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmModelTypeEnum::getType).toArray(Integer[]::new);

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