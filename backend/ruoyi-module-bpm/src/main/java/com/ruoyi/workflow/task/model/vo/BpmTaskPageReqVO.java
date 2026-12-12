package com.ruoyi.workflow.task.model.vo;

import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 管理端流程任务的分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程任务的的分页 Request VO") // 待办、已办，都使用该分页
@Data
public class BpmTaskPageReqVO extends PageParam {

    /**
     * 流程任务名。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程任务名", example = "芋道")
    private String name;

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", example = "1")
    private String category;

    /**
     * 流程定义标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的标识", example = "2048")
    private String processDefinitionKey; // 精准匹配

    /**
     * 审批状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批状态", example = "1")
    @InEnum(BpmTaskStatusEnum.class)
    private Integer status; // 仅【已办】使用

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
