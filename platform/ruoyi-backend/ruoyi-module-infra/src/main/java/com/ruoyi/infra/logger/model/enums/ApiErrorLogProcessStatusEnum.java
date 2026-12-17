package com.ruoyi.infra.logger.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "infra_api_error_log_process_status", name = "API 异常数据的处理状态",
        code = "status", label = "name")
public enum ApiErrorLogProcessStatusEnum {

    /**
     * 未处理。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 0)
    INIT(0, "未处理"),
    /**
     * 已处理。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 1)
    DONE(1, "已处理"),
    /**
     * 已忽略。
     *
     * @since 1.0.0
     */
    @DictItem(color = "danger", sort = 2)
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
