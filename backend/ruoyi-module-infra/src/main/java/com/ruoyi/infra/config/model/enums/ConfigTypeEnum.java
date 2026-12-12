package com.ruoyi.infra.config.model.enums;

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
public enum ConfigTypeEnum {

    /**
     * 系统配置。
     *
     * @since 1.0.0
     */
    SYSTEM(1),
    /**
     * 自定义配置。
     *
     * @since 1.0.0
     */
    CUSTOM(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
