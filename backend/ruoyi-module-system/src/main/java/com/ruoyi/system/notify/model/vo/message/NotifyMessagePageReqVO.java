package com.ruoyi.system.notify.model.vo.message;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端站内信分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 站内信分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class NotifyMessagePageReqVO extends PageParam {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", example = "25025")
    private Long userId;

    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型", example = "1")
    private Integer userType;

    /**
     * 模板编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编码", example = "test_01")
    private String templateCode;

    /**
     * 模版类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版类型", example = "2")
    private Integer templateType;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
