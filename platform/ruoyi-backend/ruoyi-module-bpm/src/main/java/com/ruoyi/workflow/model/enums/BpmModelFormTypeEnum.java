package com.ruoyi.workflow.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 模型的表单类型的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_model_form_type", name = "流程的表单类型",
        category = DictEnum.Category.BUSINESS, code = "type", label = "name")
public enum BpmModelFormTypeEnum implements ArrayValuable<Integer> {

    /**
     * 对应 BpmFormDO。
     *
     * @since 1.0.0
     */
    @DictItem(sort = 10)
    NORMAL(10, "流程表单"),
    /**
     * 业务自己定义的表单，自己进行数据的存储。
     *
     * @since 1.0.0
     */
    @DictItem(sort = 20)
    CUSTOM(20, "业务表单")
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmModelFormTypeEnum::getType).toArray(Integer[]::new);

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
