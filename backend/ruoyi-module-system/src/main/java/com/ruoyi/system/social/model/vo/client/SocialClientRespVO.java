package com.ruoyi.system.social.model.vo.client;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端社交客户端。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 社交客户端 Response VO")
@Data
public class SocialClientRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "27162")
    private Long id;

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi商城")
    private String name;

    /**
     * 社交平台的类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "社交平台的类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "31")
    private Integer socialType;

    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer userType;

    /**
     * 客户端标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "客户端编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "wwd411c69a39ad2e54")
    private String clientId;

    /**
     * 客户端密钥。
     *
     * @since 1.0.0
     */
    @Schema(description = "客户端密钥", requiredMode = Schema.RequiredMode.REQUIRED, example = "peter")
    private String clientSecret;

    /**
     * 授权方的网页应用编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "授权方的网页应用编号", example = "2000045")
    private String agentId;

    /**
     * publicKey 公钥。
     *
     * @since 1.0.0
     */
    @Schema(description = "publicKey 公钥", example = "2000045")
    private String publicKey;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
