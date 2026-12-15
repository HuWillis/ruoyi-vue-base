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
 * 角色和菜单关联，映射表 {@code system_role_menu}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_role_menu")
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleMenuDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "role_menu_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long roleMenuId;
    /**
     * 角色ID。
     *
     * @since 1.0.0
     */
    private Long roleId;
    /**
     * 菜单ID。
     *
     * @since 1.0.0
     */
    private Long menuId;

}
