package com.ruoyi.system.notify.model.vo.template;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端站内信模版分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 站内信模版分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class NotifyTemplatePageReqVO extends PageParam {

    /**
     * 模版编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版编码", example = "test_01")
    private String code;

    /**
     * 模版名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版名称", example = "我是名称")
    private String name;

    /**
     * 状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举类", example = "1")
    private Integer status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
