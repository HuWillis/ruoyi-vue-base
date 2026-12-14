package com.ruoyi.system.permission.model.entity;

import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户和角色关联，映射表 {@code system_user_role}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_user_role")
@KeySequence("system_user_role_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class UserRoleDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 角色 ID。
     *
     * @since 1.0.0
     */
    private Long roleId;

}
