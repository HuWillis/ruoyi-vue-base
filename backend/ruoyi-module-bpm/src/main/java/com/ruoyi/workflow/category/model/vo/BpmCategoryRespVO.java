package com.ruoyi.workflow.category.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端BPM 流程分类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - BPM 流程分类 Response VO")
@Data
public class BpmCategoryRespVO {

    /**
     * 分类编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3167")
    private Long id;

    /**
     * 分类名。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String name;

    /**
     * 分类标志。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类标志", requiredMode = Schema.RequiredMode.REQUIRED, example = "OA")
    private String code;

    /**
     * 说明。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    private String description;

    /**
     * 分类状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}