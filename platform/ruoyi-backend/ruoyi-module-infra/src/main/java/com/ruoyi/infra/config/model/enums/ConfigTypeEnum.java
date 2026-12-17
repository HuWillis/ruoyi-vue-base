package com.ruoyi.infra.config.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 配置类型的可选值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "infra_config_type", name = "参数类型",
        code = "type")
public enum ConfigTypeEnum {

    /**
     * 系统配置。
     *
     * @since 1.0.0
     */
    @DictItem(label = "系统内置", color = "danger", sort = 1)
    SYSTEM(1),
    /**
     * 自定义配置。
     *
     * @since 1.0.0
     */
    @DictItem(label = "自定义", color = "primary", sort = 2)
    CUSTOM(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
