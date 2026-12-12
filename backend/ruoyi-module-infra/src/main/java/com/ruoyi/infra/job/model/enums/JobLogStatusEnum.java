package com.ruoyi.infra.job.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务日志的状态枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum JobLogStatusEnum {

    /**
     * 运行中。
     *
     * @since 1.0.0
     */
    RUNNING(0),
    /**
     * 成功。
     *
     * @since 1.0.0
     */
    SUCCESS(1),
    /**
     * 失败。
     *
     * @since 1.0.0
     */
    FAILURE(2);

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;

}
