package com.ruoyi.system.sms.model.vo.log;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端短信日志分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 短信日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsLogPageReqVO extends PageParam {

    /**
     * 渠道编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信渠道编号", example = "10")
    private Long channelId;

    /**
     * 模板编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编号", example = "20")
    private Long templateId;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号", example = "15601691300")
    private String mobile;

    /**
     * 发送状态，参见 SmsSendStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送状态，参见 SmsSendStatusEnum 枚举类", example = "1")
    private Integer sendStatus;

    /**
     * 发送时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "发送时间")
    private LocalDateTime[] sendTime;

    /**
     * 接收状态，参见 SmsReceiveStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "接收状态，参见 SmsReceiveStatusEnum 枚举类", example = "0")
    private Integer receiveStatus;

    /**
     * 接收时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "接收时间")
    private LocalDateTime[] receiveTime;

}
