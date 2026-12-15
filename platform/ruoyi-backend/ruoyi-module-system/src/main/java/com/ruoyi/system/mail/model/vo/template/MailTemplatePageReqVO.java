package com.ruoyi.system.mail.model.vo.template;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端邮件模版分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮件模版分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailTemplatePageReqVO extends PageParam {

    /**
     * 状态，参见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举", example = "1")
    private Integer status;

    /**
     * 标识，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "标识，模糊匹配", example = "code_1024")
    private String code;

    /**
     * 名称，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "名称，模糊匹配", example = "芋头")
    private String name;

    /**
     * 账号编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "账号编号", example = "2048")
    private Long accountId;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
