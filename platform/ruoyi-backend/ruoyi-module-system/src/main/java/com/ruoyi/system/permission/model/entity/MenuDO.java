package com.ruoyi.system.permission.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单持久化对象，映射表 {@code system_menu}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_menu")
@Data
@EqualsAndHashCode(callSuper = true)
@TenantIgnore
public class MenuDO extends BaseDO {

    /**
     * 菜单编号 - 根节点。
     *
     * @since 1.0.0
     */
    public static final Long ID_ROOT = 0L;

    /**
     * 菜单编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "menu_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long menuId;

    /**
     * 是否为当前租户自建导航，由服务端根据来源表判定。
     *
     * @since 1.0.0
     */
    @TableField(exist = false)
    private boolean tenantNavigation;
    /**
     * 菜单名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 权限标识。
     * <p>
     * 一般格式为：${系统}:${模块}:${操作}
     * 例如说：system:admin:add，即 system 服务的添加管理员。
     * <p>
     * 当我们把该 MenuDO 赋予给角色后，意味着该角色有该资源：
     * - 对于后端，配合 @PreAuthorize 注解，配置 API 接口需要该权限，从而对 API 接口进行权限控制。
     * - 对于前端，配合前端标签，配置按钮是否展示，避免用户没有该权限时，结果可以看到该操作。
     *
     * @since 1.0.0
     */
    private String permission;
    /**
     * 菜单类型。
     * <p>
     * 枚举 {@link MenuTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 显示顺序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 父菜单ID。
     *
     * @since 1.0.0
     */
    private Long parentId;
    /**
     * 路由地址。
     * <p>
     * 如果 path 为 http(s) 时，则它是外链
     *
     * @since 1.0.0
     */
    private String path;
    /**
     * 菜单图标。
     *
     * @since 1.0.0
     */
    private String icon;
    /**
     * 组件路径。
     *
     * @since 1.0.0
     */
    private String component;
    /**
     * 组件名。
     *
     * @since 1.0.0
     */
    private String componentName;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 是否可见。
     * <p>
     * 只有菜单、目录使用
     * 当设置为 true 时，该菜单不会展示在侧边栏，但是路由还是存在。例如，一些独立的编辑页面 /edit/1024 等等
     *
     * @since 1.0.0
     */
    private Boolean visible;
    /**
     * 是否缓存。
     * <p>
     * 只有菜单、目录使用，否使用 Vue 路由的 keep-alive 特性
     * 注意：如果开启缓存，则必须填写 {@link #componentName} 属性，否则无法缓存
     *
     * @since 1.0.0
     */
    private Boolean keepAlive;
    /**
     * 是否总是显示。
     * <p>
     * 如果为 false 时，当该菜单只有一个子菜单时，不展示自己，直接展示子菜单
     *
     * @since 1.0.0
     */
    private Boolean alwaysShow;

}
