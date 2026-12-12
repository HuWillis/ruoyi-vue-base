package com.ruoyi.workflow.definition.model.vo;

import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端流程定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程定义 Response VO")
@Data
public class BpmProcessDefinitionRespVO extends BpmModelMetaInfoVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    /**
     * 版本号。
     *
     * @since 1.0.0
     */
    @Schema(description = "版本", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer version;

    /**
     * 流程名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 流程标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "youdao")
    private String key;

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", example = "1")
    private String category;
    /**
     * 流程分类名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类名字", example = "请假")
    private String categoryName;

    /**
     * 流程模型的类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程模型的类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer modelType; // 参见 BpmModelTypeEnum 枚举类

    /**
     * 模型编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程模型的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ABC")
    private String modelId;

    /**
     * 表单的配置-JSON 字符串。在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时，必须非空。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单的配置-JSON 字符串。在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时，必须非空", requiredMode = Schema.RequiredMode.REQUIRED)
    private String formConf;
    /**
     * 表单项的数组-JSON 字符串的数组。在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时，必须非空。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单项的数组-JSON 字符串的数组。在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时，必须非空", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> formFields;
    /**
     * 表单名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单名字", example = "请假表单")
    private String formName;

    /**
     * 中断状态-参见 SuspensionState 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "中断状态-参见 SuspensionState 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer suspensionState;

    /**
     * 部署时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "部署时间")
    private LocalDateTime deploymentTime; // 需要从对应的 Deployment 读取，非必须返回

    /**
     * BPMN流程定义文本。
     *
     * @since 1.0.0
     */
    @Schema(description = "BPMN XML")
    private String bpmnXml; // 需要从对应的 BpmnModel 读取，非必须返回

    /**
     * SIMPLE 设计器模型数据 json 格式。
     *
     * @since 1.0.0
     */
    @Schema(description = "SIMPLE 设计器模型数据 json 格式")
    private String simpleModel; // 非必须返回

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义排序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long sort;

    /**
     * BPMN UserTask 用户任务。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "BPMN UserTask 用户任务")
    @Data
    public static class UserTask {

        /**
         * 任务标识。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "sudo")
        private String id;

        /**
         * 任务名。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
        private String name;

    }

}
