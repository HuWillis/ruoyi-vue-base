package com.ruoyi.infra.logger.model.vo.apierrorlog;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端API 错误日志分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - API 错误日志分页 Request VO")
@Data
public class ApiErrorLogPageReqVO extends PageParam {

    /**
     * 可选的链路编号，完整匹配同一请求产生的日志。
     *
     * @since 1.0.0
     */
    @Schema(description = "链路编号，精确匹配", example = "4bf92f3577b34da6a3ce929d0e0e4736")
    private String traceId;

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", example = "666")
    private Long userId;

    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型", example = "1")
    private Integer userType;

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", example = "dashboard")
    private String applicationName;

    /**
     * 请求地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "请求地址", example = "/xx/yy")
    private String requestUrl;

    /**
     * 异常发生时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "异常发生时间")
    private LocalDateTime[] exceptionTime;

    /**
     * 处理状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理状态", example = "0")
    private Integer processStatus;

}
