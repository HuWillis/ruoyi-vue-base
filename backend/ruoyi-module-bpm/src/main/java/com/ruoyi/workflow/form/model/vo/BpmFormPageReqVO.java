package com.ruoyi.workflow.form.model.vo;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端动态表单分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 动态表单分页 Request VO")
@Data
public class BpmFormPageReqVO extends PageParam {

    /**
     * 表单名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单名称", example = "芋道")
    private String name;

}
