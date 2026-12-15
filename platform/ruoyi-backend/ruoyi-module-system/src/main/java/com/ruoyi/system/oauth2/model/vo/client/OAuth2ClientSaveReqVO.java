package com.ruoyi.system.oauth2.model.vo.client;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.json.JsonUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 管理端OAuth2 客户端创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - OAuth2 客户端创建/修改 Request VO")
@Data
public class OAuth2ClientSaveReqVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 客户端标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "客户端编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "tudou")
    @NotNull(message = "客户端编号不能为空")
    private String clientId;

    /**
     * 客户端密钥。
     *
     * @since 1.0.0
     */
    @Schema(description = "客户端密钥", requiredMode = Schema.RequiredMode.REQUIRED, example = "fan")
    @NotNull(message = "客户端密钥不能为空")
    private String secret;

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", requiredMode = Schema.RequiredMode.REQUIRED, example = "土豆")
    @NotNull(message = "应用名不能为空")
    private String name;

    /**
     * 应用图标。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用图标", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/xx.png")
    @NotNull(message = "应用图标不能为空")
    @URL(message = "应用图标的地址不正确")
    private String logo;

    /**
     * 说明。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用描述", example = "我是一个应用")
    private String description;

    /**
     * 状态，参见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 访问令牌的有效期。
     *
     * @since 1.0.0
     */
    @Schema(description = "访问令牌的有效期", requiredMode = Schema.RequiredMode.REQUIRED, example = "8640")
    @NotNull(message = "访问令牌的有效期不能为空")
    private Integer accessTokenValiditySeconds;

    /**
     * 刷新令牌的有效期。
     *
     * @since 1.0.0
     */
    @Schema(description = "刷新令牌的有效期", requiredMode = Schema.RequiredMode.REQUIRED, example = "8640000")
    @NotNull(message = "刷新令牌的有效期不能为空")
    private Integer refreshTokenValiditySeconds;

    /**
     * 可重定向的 URI 地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "可重定向的 URI 地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @NotNull(message = "可重定向的 URI 地址不能为空")
    private List<@NotEmpty(message = "重定向的 URI 不能为空") @URL(message = "重定向的 URI 格式不正确") String> redirectUris;

    /**
     * 授权类型，参见 OAuth2GrantTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "授权类型，参见 OAuth2GrantTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "password")
    @NotNull(message = "授权类型不能为空")
    private List<String> authorizedGrantTypes;

    /**
     * 授权范围。
     *
     * @since 1.0.0
     */
    @Schema(description = "授权范围", example = "user_info")
    private List<String> scopes;

    /**
     * 自动通过的授权范围。
     *
     * @since 1.0.0
     */
    @Schema(description = "自动通过的授权范围", example = "user_info")
    private List<String> autoApproveScopes;

    /**
     * 权限。
     *
     * @since 1.0.0
     */
    @Schema(description = "权限", example = "system:user:query")
    private List<String> authorities;

    /**
     * 资源。
     *
     * @since 1.0.0
     */
    @Schema(description = "资源", example = "1024")
    private List<String> resourceIds;

    /**
     * 附加信息。
     *
     * @since 1.0.0
     */
    @Schema(description = "附加信息", example = "{yunai: true}")
    private String additionalInformation;

    /**
     * 判断是否符合 AdditionalInformationJson 条件。
     *
     * @return 符合 AdditionalInformationJson 条件时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "附加信息必须是 JSON 格式")
    public boolean isAdditionalInformationJson() {
        return StrUtil.isEmpty(additionalInformation) || JsonUtils.isJson(additionalInformation);
    }

}
