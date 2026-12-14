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
 * 租户专属导航菜单，不定义服务端权限。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_tenant_menu")
@Data
@EqualsAndHashCode(callSuper = true)
public class TenantMenuDO extends TenantBaseDO {

    /**
     * 记录编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "tenant_menu_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long tenantMenuId;

    /**
     * 显示名称。
     *
     * @since 1.0.0
     */
    private String name;

    /**
     * 显示图标。
     *
     * @since 1.0.0
     */
    private String icon;

    /**
     * 显示顺序。
     *
     * @since 1.0.0
     */
    private Integer sort;

    /**
     * 是否展示。
     *
     * @since 1.0.0
     */
    private Boolean visible;

    /**
     * 父菜单编号。
     *
     * @since 1.0.0
     */
    private Long parentId;

    /**
     * 目录或页面类型。
     *
     * @since 1.0.0
     */
    private Integer type;

    /**
     * 路由地址。
     *
     * @since 1.0.0
     */
    private String path;

    /**
     * 已注册的前端组件路径。
     *
     * @since 1.0.0
     */
    private String component;

    /**
     * 组件名称。
     *
     * @since 1.0.0
     */
    private String componentName;

    /**
     * 启用状态。
     *
     * @since 1.0.0
     */
    private Integer status;

    /**
     * 是否缓存页面。
     *
     * @since 1.0.0
     */
    private Boolean keepAlive;

    /**
     * 是否始终显示。
     *
     * @since 1.0.0
     */
    private Boolean alwaysShow;
}
