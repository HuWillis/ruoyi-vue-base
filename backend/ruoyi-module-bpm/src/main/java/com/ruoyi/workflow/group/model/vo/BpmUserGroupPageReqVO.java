package com.ruoyi.workflow.group.model.vo;

import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.util.date.DateUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 管理端用户组分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户组分页 Request VO")
@Data
public class BpmUserGroupPageReqVO extends PageParam {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 组名。
     *
     * @since 1.0.0
     */
    @Schema(description = "组名", example = "芋道")
    private String name;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @DateTimeFormat(pattern = DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "创建时间")
    private LocalDateTime[] createTime;

}
