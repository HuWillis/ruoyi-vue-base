package com.ruoyi.workflow.instance.model.vo;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionRespVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理端流程实例的。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程实例的 Response VO")
@Data
public class BpmProcessInstanceRespVO {

    /**
     * 流程实例的编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    /**
     * 流程名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 流程摘要。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程摘要")
    private List<KeyValue<String, String>> summary; // 只有流程表单，才有摘要！

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String category;
    /**
     * 流程分类名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "请假")
    private String categoryName;

    /**
     * 流程实例的状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status; // 参见 BpmProcessInstanceStatusEnum 枚举

    /**
     * 开始时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "发起时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    /**
     * 结束时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    /**
     * 持续时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "持续时间", example = "1000")
    private Long durationInMillis;

    /**
     * 提交的表单值。
     *
     * @since 1.0.0
     */
    @Schema(description = "提交的表单值", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> formVariables;

    /**
     * 业务标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "业务的唯一标识-例如说，请假申请的编号", example = "1")
    private String businessKey;

    /**
     * 发起流程的用户。
     *
     * @since 1.0.0
     */
    private UserSimpleBaseVO startUser;

    /**
     * 流程定义编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private String processDefinitionId;
    /**
     * 流程定义。
     *
     * @since 1.0.0
     */
    private BpmProcessDefinitionRespVO processDefinition;

    /**
     * 当前审批中的任务。
     *
     * @since 1.0.0
     */
    private List<Task> tasks; // 仅在流程实例分页才返回

    /**
     * 流程任务。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "流程任务")
    @Data
    public static class Task {

        /**
         * 流程任务的编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程任务的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private String id;

        /**
         * 任务名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
        private String name;

        /**
         * 任务办理人。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务分配人编号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2048")
        @JsonIgnore // 不返回，只是方便后续读取，赋值给 assigneeUser
        private Long assignee;

        /**
         * 任务分配人。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务分配人", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2048")
        private UserSimpleBaseVO assigneeUser;

    }

}
