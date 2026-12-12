package com.ruoyi.workflow.category.model.vo;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端BPM 流程分类分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - BPM 流程分类分页 Request VO")
@Data
public class BpmCategoryPageReqVO extends PageParam {

    /**
     * 分类名。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类名", example = "王五")
    private String name;

    /**
     * 分类标志。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类标志", example = "OA")
    private String code;

    /**
     * 分类状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类状态", example = "1")
    @InEnum(CommonStatusEnum.class)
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