package com.ruoyi.workflow.instance.model.vo;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

import java.util.Map;

/**
 * 管理端审批详情。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 审批详情 Request VO")
@Data
public class BpmApprovalDetailReqVO {

    /**
     * 流程定义编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的编号", example = "1024")
    private String processDefinitionId; // 使用场景：发起流程时，传流程定义 ID

    /**
     * 流程变量。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程变量")
    private Map<String, Object> processVariables; // 使用场景：同 processDefinitionId，用于流程预测

    /**
     * 流程变量。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程变量")
    private String processVariablesStr; // 解决 GET 无法传递对象的问题，最终转换成 processVariables 变量

    /**
     * 流程实例的编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的编号", example = "1024")
    private String processInstanceId;  // 使用场景：流程已发起时候传流程实例 ID

    /**
     * 活动节点编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程活动编号", example = "StartUserNode")
    private String activityId; // 用于获取表单权限。1）发起流程时，传“发起人节点” activityId 可获取发起人的表单权限；2）从抄送列表界面进来时，传抄送的 activityId 可获取抄送人的表单权限；

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程任务编号", example = "95f2f08b-621b-11ef-bf39-00ff4722db8b")
    private String taskId; // 用于获取表单权限。1）从待审批/已审批界面进来时，传递 taskId 任务编号，可获取任务节点的变得权限

    /**
     * 判断是否为有效流程参数。
     *
     * @return 符合“有效流程参数”条件时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "流程定义的编号和流程实例的编号不能同时为空")
    @JsonIgnore
    public boolean isValidProcessParam() {
        return StrUtil.isNotEmpty(processDefinitionId) || StrUtil.isNotEmpty(processInstanceId);
    }

}
