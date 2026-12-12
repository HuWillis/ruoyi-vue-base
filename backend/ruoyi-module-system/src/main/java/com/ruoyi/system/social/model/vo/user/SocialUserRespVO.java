package com.ruoyi.system.social.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端社交用户。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 社交用户 Response VO")
@Data
public class SocialUserRespVO {

    /**
     * 主键(自增策略)。
     *
     * @since 1.0.0
     */
    @Schema(description = "主键(自增策略)", requiredMode = Schema.RequiredMode.REQUIRED, example = "14569")
    private Long id;

    /**
     * 社交平台的类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "社交平台的类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
    private Integer type;

    /**
     * 社交 OpenID。
     *
     * @since 1.0.0
     */
    @Schema(description = "社交 openid", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
    private String openid;

    /**
     * 令牌。
     *
     * @since 1.0.0
     */
    @Schema(description = "社交 token", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
    private String token;

    /**
     * 原始 Token 数据，一般是 JSON 格式。
     *
     * @since 1.0.0
     */
    @Schema(description = "原始 Token 数据，一般是 JSON 格式", requiredMode = Schema.RequiredMode.REQUIRED, example = "{}")
    private String rawTokenInfo;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    private String nickname;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户头像", example = "https://www.iocoder.cn/xxx.png")
    private String avatar;

    /**
     * 原始用户数据，一般是 JSON 格式。
     *
     * @since 1.0.0
     */
    @Schema(description = "原始用户数据，一般是 JSON 格式", requiredMode = Schema.RequiredMode.REQUIRED, example = "{}")
    private String rawUserInfo;

    /**
     * 最后一次的认证 code。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后一次的认证 code", requiredMode = Schema.RequiredMode.REQUIRED, example = "666666")
    private String code;

    /**
     * 最后一次的认证 state。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后一次的认证 state", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    private String state;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    /**
     * 更新时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}
