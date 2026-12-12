package com.ruoyi.system.auth.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理端登录用户的菜单信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 登录用户的菜单信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthMenuRespVO {

    /**
     * 菜单名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private Long id;

    /**
     * 上级编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "父菜单 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long parentId;

    /**
     * 菜单名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 路径。
     *
     * @since 1.0.0
     */
    @Schema(description = "路由地址,仅菜单类型为菜单或者目录时，才需要传", example = "post")
    private String path;

    /**
     * 组件路径,仅菜单类型为菜单时，才需要传。
     *
     * @since 1.0.0
     */
    @Schema(description = "组件路径,仅菜单类型为菜单时，才需要传", example = "system/post/index")
    private String component;

    /**
     * 组件名。
     *
     * @since 1.0.0
     */
    @Schema(description = "组件名", example = "SystemUser")
    private String componentName;

    /**
     * 菜单图标,仅菜单类型为菜单或者目录时，才需要传。
     *
     * @since 1.0.0
     */
    @Schema(description = "菜单图标,仅菜单类型为菜单或者目录时，才需要传", example = "/menu/list")
    private String icon;

    /**
     * 是否可见。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否可见", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean visible;

    /**
     * 是否缓存。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否缓存", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean keepAlive;

    /**
     * 是否总是显示。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否总是显示", example = "false")
    private Boolean alwaysShow;

    /**
     * 子路由。
     *
     * @since 1.0.0
     */
    private List<AuthMenuRespVO> children;

}
