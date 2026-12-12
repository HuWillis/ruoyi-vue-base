package com.ruoyi.system.permission.model.entity;

import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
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
@KeySequence("system_role_menu_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleMenuDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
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
