package com.ruoyi.workflow.category.model.vo;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端BPM 流程分类新增/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - BPM 流程分类新增/修改 Request VO")
@Data
public class BpmCategorySaveReqVO {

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
    @NotEmpty(message = "分类名不能为空")
    private String name;

    /**
     * 说明。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类描述", example = "你猜")
    private String description;

    /**
     * 分类标志。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类标志", requiredMode = Schema.RequiredMode.REQUIRED, example = "OA")
    @NotEmpty(message = "分类标志不能为空")
    private String code;

    /**
     * 分类状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "分类状态不能为空")
    @InEnum(CommonStatusEnum.class)
    private Integer status;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "分类排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "分类排序不能为空")
    private Integer sort;

}