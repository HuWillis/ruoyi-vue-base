package com.ruoyi.workflow.task.model.vo;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理端流程任务。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程任务 Response VO")
@Data
public class BpmTaskRespVO {

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    /**
     * 任务名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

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
     * 任务状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status; // 参见 BpmTaskStatusEnum 枚举

    /**
     * 原因。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批理由", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private String reason;

    /**
     * 签名。
     *
     * @since 1.0.0
     */
    @Schema(description = "签名", example = "https://www.iocoder.cn/sign.png")
    private String signPicUrl;

    /**
     * 附件。
     *
     * @since 1.0.0
     */
    @Schema(description = "附件", example = "[https://test.yudao.iocoder.cn/20260609/test.txt]")
    private List<String> attachments;

    /**
     * 任务负责人编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务负责人编号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2048")
    @JsonIgnore // 不返回，只是方便后续读取，赋值给 ownerUser
    private Long owner;
    /**
     * 负责人的用户信息。
     *
     * @since 1.0.0
     */
    private UserSimpleBaseVO ownerUser;

    /**
     * 任务办理人。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务分配人编号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2048")
    @JsonIgnore // 不返回，只是方便后续读取，赋值给 assigneeUser
    private Long assignee;
    /**
     * 审核的用户信息。
     *
     * @since 1.0.0
     */
    private UserSimpleBaseVO assigneeUser;

    /**
     * 任务节点标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务定义的标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "Activity_one")
    private String taskDefinitionKey;

    /**
     * 所属流程实例编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "所属流程实例编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8888")
    private String processInstanceId;
    /**
     * 所属流程实例。
     *
     * @since 1.0.0
     */
    private ProcessInstance processInstance;

    /**
     * 父任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "父任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String parentTaskId;
    /**
     * 子任务列表（由加签生成）
     *
     * @since 1.0.0
     */
    @Schema(description = "子任务列表（由加签生成）", requiredMode = Schema.RequiredMode.REQUIRED, example = "childrenTask")
    private List<BpmTaskRespVO> children; // 由加签生成，包含多层子任务

    /**
     * 表单编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单编号", example = "1024")
    private Long formId;
    /**
     * 表单名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单名字", example = "请假表单")
    private String formName;
    /**
     * 表单的配置，JSON 字符串。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单的配置，JSON 字符串")
    private String formConf;
    /**
     * 表单项的数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单项的数组")
    private List<String> formFields;
    /**
     * 提交的表单值。
     *
     * @since 1.0.0
     */
    @Schema(description = "提交的表单值", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> formVariables;
    /**
     * 操作按钮设置值。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作按钮设置值")
    private Map<Integer, OperationButtonSetting> buttonsSetting;

    /**
     * 是否需要签名。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否需要签名", example = "false")
    private Boolean signEnable;

    /**
     * 是否填写审批意见。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否填写审批意见", example = "false")
    private Boolean reasonRequire;

    /**
     * 退回修改的批次编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "退回修改的批次编号", example = "a1b2c3") // 待办任务退回修改过时返回，审批时传递
    private String revisionId;

    /**
     * 节点类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "节点类型", example = "10")
    private Integer nodeType; // 参见 BpmSimpleModelNodeTypeEnum 枚举。

    /**
     * 流程实例。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @Schema(description = "流程实例")
    public static class ProcessInstance {

        /**
         * 流程实例编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程实例编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private String id;

        /**
         * 流程实例名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程实例名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
        private String name;

        /**
         * 创建时间。
         *
         * @since 1.0.0
         */
        @Schema(description = "提交时间", requiredMode = Schema.RequiredMode.REQUIRED)
        private LocalDateTime createTime;

        /**
         * 流程定义编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程定义的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
        private String processDefinitionId;

        /**
         * 流程摘要。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程摘要", example = "[]")
        private List<KeyValue<String, String>> summary; // 只有流程表单，才有摘要！

        /**
         * 发起人的用户信息。
         *
         * @since 1.0.0
         */
        private UserSimpleBaseVO startUser;

    }

    /**
     * 操作按钮设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @Schema(description = "操作按钮设置")
    public static class OperationButtonSetting {

        /**
         * 显示名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "显示名称", example = "审批")
        private String displayName;

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否启用", example = "true")
        private Boolean enable;
    }

}
