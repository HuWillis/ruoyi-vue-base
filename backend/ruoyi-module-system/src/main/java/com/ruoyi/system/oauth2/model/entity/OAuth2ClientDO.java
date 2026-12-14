package com.ruoyi.system.oauth2.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.system.oauth2.model.enums.OAuth2GrantTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * OAuth2 客户端持久化对象，映射表 {@code system_oauth2_client}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_oauth2_client", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class OAuth2ClientDO extends TenantBaseDO {

    /**
     * 编号，数据库自增。
     * <p>
     * 由于 SQL Server 在存储 String 主键有点问题，所以暂时使用 Long 类型
     *
     * @since 1.0.0
     */
    @TableId(value = "oauth2_client_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long oauth2ClientId;
    /**
     * 客户端编号。
     *
     * @since 1.0.0
     */
    private String clientId;
    /**
     * 客户端密钥。
     *
     * @since 1.0.0
     */
    private String secret;
    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 应用图标。
     *
     * @since 1.0.0
     */
    private String logo;
    /**
     * 应用描述。
     *
     * @since 1.0.0
     */
    private String description;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 访问令牌的有效期。
     *
     * @since 1.0.0
     */
    private Integer accessTokenValiditySeconds;
    /**
     * 刷新令牌的有效期。
     *
     * @since 1.0.0
     */
    private Integer refreshTokenValiditySeconds;
    /**
     * 可重定向的 URI 地址。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> redirectUris;
    /**
     * 授权类型（模式）
     * <p>
     * 枚举 {@link OAuth2GrantTypeEnum}
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> authorizedGrantTypes;
    /**
     * 授权范围。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scopes;
    /**
     * 自动授权的 Scope。
     * <p>
     * code 授权时，如果 scope 在这个范围内，则自动通过
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> autoApproveScopes;
    /**
     * 权限。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> authorities;
    /**
     * 资源。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> resourceIds;
    /**
     * 附加信息，JSON 格式。
     *
     * @since 1.0.0
     */
    private String additionalInformation;

}
