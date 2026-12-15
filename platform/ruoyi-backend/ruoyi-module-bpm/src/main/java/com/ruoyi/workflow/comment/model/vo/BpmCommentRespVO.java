package com.ruoyi.workflow.comment.model.vo;

import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端流程评论。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程评论 Response VO")
@Data
public class BpmCommentRespVO {

    /**
     * 评论编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "评论编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", example = "2048")
    private String taskId;

    /**
     * 任务。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务")
    private Task task;

    /**
     * 流程实例编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4096")
    private String processInstanceId;

    /**
     * 评论类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "评论类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private String type;

    /**
     * 评论内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "请关注报销发票附件")
    private String message;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    /**
     * 创建人。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建人")
    private UserSimpleBaseVO user;

    /**
     * 任务。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "任务")
    @Data
    public static class Task {

        /**
         * 任务编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
        private String id;

        /**
         * 任务名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "经理审批")
        private String name;

        /**
         * 任务节点标识。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务定义的标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "Activity_one")
        private String taskDefinitionKey;

    }

}
