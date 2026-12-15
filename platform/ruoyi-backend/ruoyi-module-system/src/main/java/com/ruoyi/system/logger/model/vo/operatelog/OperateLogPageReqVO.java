package com.ruoyi.system.logger.model.vo.operatelog;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端操作日志分页列表。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 操作日志分页列表 Request VO")
@Data
public class OperateLogPageReqVO extends PageParam {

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
    @Schema(description = "用户编号", example = "芋道")
    private Long userId;

    /**
     * 操作模块业务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作模块业务编号", example = "1")
    private Long bizId;

    /**
     * 操作模块，模拟匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作模块，模拟匹配", example = "订单")
    private String type;

    /**
     * 操作名，模拟匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作名，模拟匹配", example = "创建订单")
    private String subType;

    /**
     * 待执行操作。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作明细，模拟匹配", example = "修改编号为 1 的用户信息")
    private String action;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "开始时间", example = "[2022-07-01 00:00:00,2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
