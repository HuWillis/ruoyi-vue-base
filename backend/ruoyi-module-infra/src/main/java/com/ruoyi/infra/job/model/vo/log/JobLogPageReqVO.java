package com.ruoyi.infra.job.model.vo.log;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端定时任务日志分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 定时任务日志分页 Request VO")
@Data
public class JobLogPageReqVO extends PageParam {

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", example = "10")
    private Long jobId;

    /**
     * 处理器的名字，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的名字，模糊匹配")
    private String handlerName;

    /**
     * 起始时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "开始执行时间")
    private LocalDateTime beginTime;

    /**
     * 结束时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "结束执行时间")
    private LocalDateTime endTime;

    /**
     * 任务状态，参见 JobLogStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务状态，参见 JobLogStatusEnum 枚举")
    private Integer status;

}
