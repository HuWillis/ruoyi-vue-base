package com.ruoyi.infra.job.model.vo;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端定时任务分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 定时任务分页 Request VO")
@Data
public class JobPageReqVO extends PageParam {

    /**
     * 任务名称，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务名称，模糊匹配", example = "测试任务")
    private String name;

    /**
     * 任务状态，参见 JobStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务状态，参见 JobStatusEnum 枚举", example = "1")
    private Integer status;

    /**
     * 处理器的名字，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的名字，模糊匹配", example = "sysUserSessionTimeoutJob")
    private String handlerName;

}
