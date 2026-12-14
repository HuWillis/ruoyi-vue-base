package com.ruoyi.workflow.instance.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.flowable.bpmn.model.FlowNode;
import org.flowable.task.api.history.HistoricTaskInstance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 流程抄送持久化对象，映射表 {@code bpm_process_instance_copy}。
 * <p>
 * 上游版本记录为 2024-01-22。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "bpm_process_instance_copy", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmProcessInstanceCopyDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "process_instance_copy_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long processInstanceCopyId;

    /**
     * 发起人 Id。
     * <p>
     * 冗余 ProcessInstance 的 startUserId 字段
     *
     * @since 1.0.0
     */
    private Long startUserId;
    /**
     * 流程名。
     * <p>
     * 冗余 ProcessInstance 的 name 字段
     *
     * @since 1.0.0
     */
    private String processInstanceName;
    /**
     * 流程实例的编号。
     * <p>
     * 关联 ProcessInstance 的 id 属性
     *
     * @since 1.0.0
     */
    private String processInstanceId;
    /**
     * 流程实例的流程定义编号。
     * <p>
     * 关联 ProcessInstance 的 processDefinitionId 属性
     *
     * @since 1.0.0
     */
    private String processDefinitionId;
    /**
     * 流程分类。
     * <p>
     * 冗余 ProcessInstance 的 category 字段
     *
     * @since 1.0.0
     */
    private String category;
    /**
     * 流程活动的编号。
     * <p>
     * 冗余 {@link FlowNode#getId()}，对应 BPMN XML 节点编号
     * 原因：用于查询抄送节点的表单字段权限。因为仿钉钉/飞书的抄送节点 (ServiceTask)，没有 taskId，只有 activityId
     *
     * @since 1.0.0
     */
    private String activityId;
    /**
     * 流程活动的名字。
     * <p>
     * 冗余 {@link FlowNode#getName()}
     *
     * @since 1.0.0
     */
    private String activityName;
    /**
     * 流程活动的编号。
     * <p>
     * 关联 {@link HistoricTaskInstance#getId()}
     *
     * @since 1.0.0
     */
    private String taskId;

    /**
     * 用户编号（被抄送的用户编号）
     * <p>
     * 关联 system_users 的 id 属性
     *
     * @since 1.0.0
     */
    private Long userId;

    /**
     * 抄送意见。
     *
     * @since 1.0.0
     */
    private String reason;

}
