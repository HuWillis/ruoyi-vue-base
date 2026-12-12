package com.ruoyi.workflow.common.model.vo.dept;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 部门精简信息 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "部门精简信息 VO")
@Data
public class DeptSimpleBaseVO {

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;
    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "技术部")
    private String name;

}