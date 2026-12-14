package com.ruoyi.workflow.group.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * BPM 用户组，映射表 {@code bpm_user_group}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "bpm_user_group", autoResultMap = true)
@KeySequence("bpm_user_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmUserGroupDO extends TenantBaseDO {

    /**
     * 编号，自增。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 组名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private String description;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 成员用户编号数组。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Set<Long> userIds;

}
