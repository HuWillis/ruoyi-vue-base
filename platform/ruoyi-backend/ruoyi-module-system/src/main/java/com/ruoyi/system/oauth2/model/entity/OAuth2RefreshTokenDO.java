package com.ruoyi.system.oauth2.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OAuth2 刷新令牌，映射表 {@code system_oauth2_refresh_token}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_oauth2_refresh_token", autoResultMap = true)
// 由于 Oracle 的 SEQ 的名字长度有限制，所以就先用 system_oauth2_access_token_seq 吧，反正也没啥问题
@Data
public class OAuth2RefreshTokenDO extends TenantBaseDO {

    /**
     * 编号，数据库字典。
     *
     * @since 1.0.0
     */
    @TableId(value = "oauth2_refresh_token_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long oauth2RefreshTokenId;
    /**
     * 刷新令牌。
     *
     * @since 1.0.0
     */
    private String refreshToken;
    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     * <p>
     * 枚举 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 客户端编号。
     * <p>
     * 关联 {@link OAuth2ClientDO#getOauth2ClientId()}
     *
     * @since 1.0.0
     */
    private String clientId;
    /**
     * 授权范围。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scopes;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expiresTime;

}
