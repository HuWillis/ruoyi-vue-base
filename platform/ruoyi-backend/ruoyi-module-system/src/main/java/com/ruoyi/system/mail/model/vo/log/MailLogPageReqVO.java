package com.ruoyi.system.mail.model.vo.log;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端邮箱日志分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮箱日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailLogPageReqVO extends PageParam {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", example = "30883")
    private Long userId;

    /**
     * 用户类型，参见 UserTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型，参见 UserTypeEnum 枚举", example = "2")
    private Integer userType;

    /**
     * 接收邮箱地址，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "接收邮箱地址，模糊匹配", example = "76854@qq.com")
    private String toMail;

    /**
     * 邮箱账号编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮箱账号编号", example = "18107")
    private Long accountId;

    /**
     * 模板编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编号", example = "5678")
    private Long templateId;

    /**
     * 发送状态，参见 MailSendStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送状态，参见 MailSendStatusEnum 枚举", example = "1")
    private Integer sendStatus;

    /**
     * 发送时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] sendTime;

}
