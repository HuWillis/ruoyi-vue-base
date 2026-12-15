package com.ruoyi.system.logger.model.vo.loginlog;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端登录日志分页列表。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 登录日志分页列表 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginLogPageReqVO extends PageParam {

    /**
     * 可选的链路编号，完整匹配同一请求产生的日志。
     *
     * @since 1.0.0
     */
    @Schema(description = "链路编号，精确匹配", example = "4bf92f3577b34da6a3ce929d0e0e4736")
    private String traceId;

    /**
     * 用户IP地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户 IP，模拟匹配", example = "127.0.0.1")
    private String userIp;

    /**
     * 用户账号，模拟匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号，模拟匹配", example = "芋道")
    private String username;

    /**
     * 操作状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作状态", example = "true")
    private Boolean status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "登录时间", example = "[2022-07-01 00:00:00,2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
