package com.ruoyi.workflow.form.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端动态表单。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 动态表单 Response VO")
@Data
public class BpmFormRespVO {

    /**
     * 表单编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 表单名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotNull(message = "表单名称不能为空")
    private String name;

    /**
     * 表单的配置-JSON 字符串。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单的配置-JSON 字符串", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "表单的配置不能为空")
    private String conf;

    /**
     * 字段列表。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单项的数组-JSON 字符串的数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "表单项的数组不能为空")
    private List<String> fields;

    /**
     * 表单状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表单状态不能为空")
    private Integer status; // 参见 CommonStatusEnum 枚举

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是备注")
    private String remark;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
