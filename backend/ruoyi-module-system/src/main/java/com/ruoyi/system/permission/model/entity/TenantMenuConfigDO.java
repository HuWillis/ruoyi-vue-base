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
 * 租户菜单展示偏好。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_tenant_menu_config")
@Data
@EqualsAndHashCode(callSuper = true)
public class TenantMenuConfigDO extends TenantBaseDO {

    /**
     * 记录编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "tenant_menu_config_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long tenantMenuConfigId;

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
     * 平台菜单编号。
     *
     * @since 1.0.0
     */
    private Long menuId;
}
