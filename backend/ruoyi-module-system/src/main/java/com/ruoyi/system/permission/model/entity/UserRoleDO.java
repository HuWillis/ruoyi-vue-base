package com.ruoyi.system.permission.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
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
@Data
@EqualsAndHashCode(callSuper = true)
public class UserRoleDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "user_role_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long userRoleId;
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
