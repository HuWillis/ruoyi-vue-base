package com.ruoyi.system.oauth2.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理端OAuth2 获取用户基本信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - OAuth2 获得用户基本信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2UserInfoRespVO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    private String username;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String nickname;

    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户邮箱", example = "ruoyi@iocoder.cn")
    private String email;
    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号码", example = "15601691300")
    private String mobile;

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户性别，参见 SexEnum 枚举类", example = "1")
    private Integer sex;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户头像", example = "https://www.iocoder.cn/xxx.png")
    private String avatar;

    /**
     * 所在部门。
     *
     * @since 1.0.0
     */
    private Dept dept;

    /**
     * 所属岗位数组。
     *
     * @since 1.0.0
     */
    private List<Post> posts;

    /**
     * 部门。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "部门")
    @Data
    public static class Dept {

        /**
         * 部门编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "部门编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Long id;

        /**
         * 部门名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "研发部")
        private String name;

    }

    /**
     * 岗位。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "岗位")
    @Data
    public static class Post {

        /**
         * 岗位编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "岗位编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Long id;

        /**
         * 岗位名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "岗位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "开发")
        private String name;

    }

}
