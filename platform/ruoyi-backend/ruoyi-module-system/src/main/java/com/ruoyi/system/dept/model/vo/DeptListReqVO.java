package com.ruoyi.system.dept.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端部门列表。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 部门列表 Request VO")
@Data
public class DeptListReqVO {

    /**
     * 部门名称，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门名称，模糊匹配", example = "芋道")
    private String name;

    /**
     * 展示状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "展示状态，参见 CommonStatusEnum 枚举类", example = "1")
    private Integer status;

}
