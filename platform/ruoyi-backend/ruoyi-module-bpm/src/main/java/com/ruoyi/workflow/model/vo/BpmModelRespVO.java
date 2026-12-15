package com.ruoyi.workflow.model.vo;

import com.ruoyi.workflow.common.model.vo.dept.DeptSimpleBaseVO;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端流程模型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程模型 Response VO")
@Data
public class BpmModelRespVO extends BpmModelMetaInfoVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    /**
     * 流程标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "process_ruoyi")
    private String key;

    /**
     * 流程名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 流程图标。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程图标", example = "https://www.iocoder.cn/yudao.jpg")
    private String icon;

    /**
     * 流程分类编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类编号", example = "1")
    private String category;
    /**
     * 流程分类名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类名字", example = "请假")
    private String categoryName;

    /**
     * 表单名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单名字", example = "请假表单")
    private String formName;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    /**
     * 可发起的用户列表。
     *
     * @since 1.0.0
     */
    @Schema(description = "可发起的用户数组")
    private List<UserSimpleBaseVO> startUsers;

    /**
     * 可发起的部门数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "可发起的部门数组")
    private List<DeptSimpleBaseVO> startDepts;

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
    private BpmSimpleModelNodeVO simpleModel;

    /**
     * 最新部署的流程定义。
     *
     * @since 1.0.0
     */
    private BpmProcessDefinitionRespVO processDefinition;

}
