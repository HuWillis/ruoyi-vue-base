package com.ruoyi.workflow.instance.model.vo;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端流程实例抄送的分页 Item。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程实例抄送的分页 Item Response VO")
@Data
public class BpmProcessInstanceCopyRespVO {

    /**
     * 抄送主键。
     *
     * @since 1.0.0
     */
    @Schema(description = "抄送主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 发起人。
     *
     * @since 1.0.0
     */
    @Schema(description = "发起人", requiredMode = Schema.RequiredMode.REQUIRED)
    private UserSimpleBaseVO startUser;

    /**
     * 流程实例编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "A233")
    private String processInstanceId;
    /**
     * 流程实例的名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试")
    private String processInstanceName;
    /**
     * 流程实例的发起时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的发起时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime processInstanceStartTime;

    /**
     * 活动节点编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程活动的编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String activityId;
    /**
     * 流程活动的名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程活动的名字", requiredMode = Schema.RequiredMode.REQUIRED)
    private String activityName;

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程活动的编号")
    private String taskId;

    /**
     * 原因。
     *
     * @since 1.0.0
     */
    @Schema(description = "抄送人意见")
    private String reason;

    /**
     * 创建人。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建人", requiredMode = Schema.RequiredMode.REQUIRED)
    private UserSimpleBaseVO createUser;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "抄送时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    /**
     * 流程摘要。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程摘要", example = "[]")
    private List<KeyValue<String, String>> summary;

}
