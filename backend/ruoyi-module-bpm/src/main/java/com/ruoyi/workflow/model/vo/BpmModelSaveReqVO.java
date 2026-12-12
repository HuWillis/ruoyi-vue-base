package com.ruoyi.workflow.model.vo;

import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 管理端流程模型的保存。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程模型的保存 Request VO")
@Data
public class BpmModelSaveReqVO extends BpmModelMetaInfoVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private String id;

    /**
     * 流程标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "process_ruoyi")
    @NotEmpty(message = "流程标识不能为空")
    private String key;

    /**
     * 流程名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotEmpty(message = "流程名称不能为空")
    private String name;

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", example = "1")
    private String category;

    /**
     * BPMN流程定义文本。
     *
     * @since 1.0.0
     */
    @Schema(description = "BPMN XML")
    private String bpmnXml;

    /**
     * 仿钉钉流程设计模型对象。
     *
     * @since 1.0.0
     */
    @Schema(description = "仿钉钉流程设计模型对象")
    @Valid
    private BpmSimpleModelNodeVO simpleModel;

}
