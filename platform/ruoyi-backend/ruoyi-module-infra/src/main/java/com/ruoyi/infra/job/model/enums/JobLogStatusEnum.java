package com.ruoyi.infra.job.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "infra_job_log_status", name = "定时任务日志状态",
        code = "status")
public enum JobLogStatusEnum {

    /**
     * 运行中。
     *
     * @since 1.0.0
     */
    @DictItem(label = "运行中", color = "primary", sort = 0)
    RUNNING(0),
    /**
     * 成功。
     *
     * @since 1.0.0
     */
    @DictItem(label = "成功", color = "success", sort = 1)
    SUCCESS(1),
    /**
     * 失败。
     *
     * @since 1.0.0
     */
    @DictItem(label = "失败", color = "warning", sort = 2)
    FAILURE(2);

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;

}
