package com.ruoyi.infra.job.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端定时任务创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 定时任务创建/修改 Request VO")
@Data
public class JobSaveReqVO {

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", example = "1024")
    private Long id;

    /**
     * 任务名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试任务")
    @NotEmpty(message = "任务名称不能为空")
    private String name;

    /**
     * 处理器的名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "sysUserSessionTimeoutJob")
    @NotEmpty(message = "处理器的名字不能为空")
    private String handlerName;

    /**
     * 处理器的参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的参数", example = "ruoyi")
    private String handlerParam;

    /**
     * CRON 表达式。
     *
     * @since 1.0.0
     */
    @Schema(description = "CRON 表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0/10 * * * * ? *")
    @NotEmpty(message = "CRON 表达式不能为空")
    private String cronExpression;

    /**
     * 重试次数。
     *
     * @since 1.0.0
     */
    @Schema(description = "重试次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @NotNull(message = "重试次数不能为空")
    private Integer retryCount;

    /**
     * 重试间隔。
     *
     * @since 1.0.0
     */
    @Schema(description = "重试间隔", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    @NotNull(message = "重试间隔不能为空")
    private Integer retryInterval;

    /**
     * 监控超时时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "监控超时时间", example = "1000")
    private Integer monitorTimeout;

    /**
     * 调度范围，1 为平台，2 为逐租户，3 为本租户。
     *
     * @since 1.0.0
     */
    private Integer jobType;

}
