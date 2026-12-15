package com.ruoyi.workflow.instance.model.vo;

import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionRespVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


/**
 * 管理端审批详情。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 审批详情 Response VO")
@Data
public class BpmApprovalDetailRespVO {

    /**
     * 流程实例的状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status; // 参见 BpmProcessInstanceStatusEnum 枚举

    /**
     * 活动节点列表。
     *
     * @since 1.0.0
     */
    @Schema(description = "活动节点列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ActivityNode> activityNodes;

    /**
     * 表单字段权限。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单字段权限")
    private Map<String, String> formFieldsPermission;

    /**
     * 待办任务。
     *
     * @since 1.0.0
     */
    @Schema(description = "待办任务")
    private BpmTaskRespVO todoTask;

    /**
     * 退回修改中的任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "退回修改中的任务编号", example = "1024") // 当前用户是修改人时返回，前端展示【重新提交】按钮
    private String revisionTaskId;

    /**
     * 退回修改的批次编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "退回修改的批次编号", example = "a1b2c3") // 与 revisionTaskId 一起返回，【重新提交】时传递
    private String revisionId;

    /**
     * 所属流程定义信息。
     *
     * @since 1.0.0
     */
    private BpmProcessDefinitionRespVO processDefinition;

    /**
     * 所属流程实例信息。
     *
     * @since 1.0.0
     */
    private BpmProcessInstanceRespVO processInstance;

    /**
     * 活动节点信息。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "活动节点信息")
    @Data
    public static class ActivityNode {

        /**
         * 节点编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "StartUserNode")
        private String id;

        /**
         * 节点名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "发起人")
        private String name;

        /**
         * 节点类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer nodeType; // 参见 BpmSimpleModelNodeType 枚举

        /**
         * 节点状态。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
        private Integer status; // 参见 BpmTaskStatusEnum 枚举

        /**
         * 开始时间。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点的开始时间")
        private LocalDateTime startTime;
        /**
         * 结束时间。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点的结束时间")
        private LocalDateTime endTime;

        /**
         * 审批节点的任务信息。
         *
         * @since 1.0.0
         */
        @Schema(description = "审批节点的任务信息")
        private List<ActivityNodeTask> tasks;

        /**
         * 候选人策略。
         *
         * @since 1.0.0
         */
        @Schema(description = "候选人策略", example = "35")
        private Integer candidateStrategy; // 参见 BpmTaskCandidateStrategyEnum 枚举。主要用于发起时，审批节点、抄送节点自选

        /**
         * 候选人用户编号 列表。
         *
         * @since 1.0.0
         */
        @Schema(description = "候选人用户 ID 列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1818")
        @JsonIgnore // 不返回，只是方便后续读取，赋值给 candidateUsers
        private List<Long> candidateUserIds;

        /**
         * 候选人用户列表。
         *
         * @since 1.0.0
         */
        @Schema(description = "候选人用户列表")
        private List<UserSimpleBaseVO> candidateUsers; // 只包含未生成 ApprovalTaskInfo 的用户列表

        /**
         * 流程编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程编号", example = "8761d8e0-0922-11f0-bd37-00ff1db677bf")
        private String processInstanceId; // 当且仅当，该节点是子流程节点时，才会有值（CallActivity 的 calledProcessInstanceId 字段）

    }

    /**
     * 活动节点的任务信息。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "活动节点的任务信息")
    @Data
    public static class ActivityNodeTask {

        /**
         * 任务编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private String id;

        /**
         * 任务所属人编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务所属人编号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1818")
        @JsonIgnore // 不返回，只是方便后续读取，赋值给 ownerUser
        private Long owner;

        /**
         * 任务所属人。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务所属人", example = "1024")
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
         * 任务分配人。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务分配人", example = "2048")
        private UserSimpleBaseVO assigneeUser;

        /**
         * 退回修改的目标节点编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "退回修改的目标节点编号")
        private String revisionTargetNode;

        /**
         * 退回修改的目标节点名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "退回修改的目标节点名称")
        private String revisionTargetNodeName;

        /**
         * 负责修订的任务办理人。
         *
         * @since 1.0.0
         */
        @JsonIgnore
        private Long revisionAssignee;

        /**
         * 退回修改的处理人。
         *
         * @since 1.0.0
         */
        @Schema(description = "退回修改的处理人")
        private UserSimpleBaseVO revisionAssigneeUser;

        /**
         * 任务状态。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer status;  // 参见 BpmTaskStatusEnum 枚举

        /**
         * 原因。
         *
         * @since 1.0.0
         */
        @Schema(description = "审批意见", example = "同意")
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

    }

}
