package com.ruoyi.system.user.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理端用户精简信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户精简信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSimpleRespVO {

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
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String nickname;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "头像")
    private String avatar;
    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @Schema(description = "性别", example = "1")
    private Integer sex;

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门ID", example = "我是一个用户")
    private Long deptId;
    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门名称", example = "IT 部")
    private String deptName;

}
