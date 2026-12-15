package com.ruoyi.system.sms.model.vo.channel;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端短信渠道分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 短信渠道分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsChannelPageReqVO extends PageParam {

    /**
     * 任务状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务状态", example = "1")
    private Integer status;

    /**
     * 短信签名，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信签名，模糊匹配", example = "芋道源码")
    private String signature;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "创建时间")
    private LocalDateTime[] createTime;

}
