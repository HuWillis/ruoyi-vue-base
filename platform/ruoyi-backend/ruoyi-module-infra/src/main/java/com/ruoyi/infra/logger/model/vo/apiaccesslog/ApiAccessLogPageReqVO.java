package com.ruoyi.infra.logger.model.vo.apiaccesslog;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端API 访问日志分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - API 访问日志分页 Request VO")
@Data
public class ApiAccessLogPageReqVO extends PageParam {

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
    @Schema(description = "用户类型", example = "2")
    private Integer userType;

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", example = "dashboard")
    private String applicationName;

    /**
     * 请求地址，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "请求地址，模糊匹配", example = "/xxx/yyy")
    private String requestUrl;

    /**
     * 起始时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "开始时间", example = "[2022-07-01 00:00:00, 2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] beginTime;

    /**
     * 执行时长,大于等于，单位：毫秒。
     *
     * @since 1.0.0
     */
    @Schema(description = "执行时长,大于等于，单位：毫秒", example = "100")
    private Integer duration;

    /**
     * 结果码。
     *
     * @since 1.0.0
     */
    @Schema(description = "结果码", example = "0")
    private Integer resultCode;

}
