package com.ruoyi.system.auth.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 管理后台 - 登录用户的权限信息 Response VO，额外包括用户信息和角色列表。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 登录用户的权限信息 Response VO，额外包括用户信息和角色列表")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthPermissionInfoRespVO {

    /**
     * 用户信息。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户信息", requiredMode = Schema.RequiredMode.REQUIRED)
    private UserVO user;

    /**
     * 角色标识数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "角色标识数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<String> roles;

    /**
     * 权限标识集合。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作权限数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<String> permissions;

    /**
     * 菜单树。
     *
     * @since 1.0.0
     */
    @Schema(description = "菜单树", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<MenuVO> menus;

    /**
     * 用户信息 VO。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "用户信息 VO")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserVO {

        /**
         * 用户编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long id;

        /**
         * 用户昵称。
         *
         * @since 1.0.0
         */
        @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
        private String nickname;

        /**
         * 头像地址。
         *
         * @since 1.0.0
         */
        @Schema(description = "用户头像", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/xx.jpg")
        private String avatar;

        /**
         * 部门编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "部门编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
        private Long deptId;

        /**
         * 用户账号。
         *
         * @since 1.0.0
         */
        @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
        private String username;

        /**
         * 用户邮箱。
         *
         * @since 1.0.0
         */
        @Schema(description = "用户邮箱", example = "ruoyi@iocoder.cn")
        private String email;

    }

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
    public static class MenuVO {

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
        private List<MenuVO> children;

    }

}
