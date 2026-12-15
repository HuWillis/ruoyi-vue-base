package com.ruoyi.workflow.instance.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 管理端流程实例的创建。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程实例的创建 Request VO")
@Data
public class BpmProcessInstanceCreateReqVO {

    /**
     * 流程定义编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotEmpty(message = "流程定义编号不能为空")
    private String processDefinitionId;

    /**
     * 流程变量。
     *
     * @since 1.0.0
     */
    @Schema(description = "变量实例（动态表单）")
    private Map<String, Object> variables;

    /**
     * 发起人自选审批人 Map。
     *
     * @since 1.0.0
     */
    @Schema(description = "发起人自选审批人 Map", example = "{taskKey1: [1, 2]}")
    private Map<String, List<Long>> startUserSelectAssignees;

}
