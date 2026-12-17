package com.ruoyi.common.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 兼容配置导出和操作日志中的布尔字符串。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "infra_boolean_string", name = "Boolean 是否类型")
public enum BooleanStringEnum {

    /**
     * 是。
     *
     * @since 1.0.0
     */
    @DictItem(label = "是", color = "danger", sort = 1)
    YES("true"),
    /**
     * 否。
     *
     * @since 1.0.0
     */
    @DictItem(label = "否", color = "info", sort = 1)
    NO("false");

    /**
     * 传输编码。
     *
     * @since 1.0.0
     */
    private final String value;
}
