package com.ruoyi.workflow.task.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 管理端通过流程任务的。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 通过流程任务的 Request VO")
@Data
public class BpmTaskApproveReqVO {

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotEmpty(message = "任务编号不能为空")
    private String id;

    /**
     * 原因。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批意见", example = "不错不错！")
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
     * 流程变量。
     *
     * @since 1.0.0
     */
    @Schema(description = "变量实例（动态表单）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> variables;

    /**
     * 下一个节点审批人。
     *
     * @since 1.0.0
     */
    @Schema(description = "下一个节点审批人", example = "{nodeId:[1, 2]}")
    private Map<String, List<Long>> nextAssignees; // 为什么是 Map，而不是 List 呢？因为下一个节点可能是多个，例如说并行网关的情况

    /**
     * 退回修改的批次编号，来自待办任务。任务退回修改过时必须传递。
     *
     * @since 1.0.0
     */
    @Schema(description = "退回修改的批次编号，来自待办任务。任务退回修改过时必须传递", example = "a1b2c3")
    private String revisionId;

}
