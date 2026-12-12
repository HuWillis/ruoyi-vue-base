package com.ruoyi.infra.logger.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API 异常数据的处理状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum ApiErrorLogProcessStatusEnum {

    /**
     * 未处理。
     *
     * @since 1.0.0
     */
    INIT(0, "未处理"),
    /**
     * 已处理。
     *
     * @since 1.0.0
     */
    DONE(1, "已处理"),
    /**
     * 已忽略。
     *
     * @since 1.0.0
     */
    IGNORE(2, "已忽略");

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;
    /**
     * 资源类型名。
     *
     * @since 1.0.0
     */
    private final String name;

}
