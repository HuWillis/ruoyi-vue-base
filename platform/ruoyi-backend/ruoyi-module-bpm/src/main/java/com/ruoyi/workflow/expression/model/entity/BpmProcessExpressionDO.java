package com.ruoyi.workflow.expression.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * BPM 流程表达式持久化对象，映射表 {@code bpm_process_expression}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("bpm_process_expression")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmProcessExpressionDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "process_expression_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long processExpressionId;
    /**
     * 表达式名字。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 表达式状态。
     * <p>
     * 枚举 {@link com.ruoyi.common.enums.CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 表达式。
     *
     * @since 1.0.0
     */
    private String expression;

}