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
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OAuth2 授权码持久化对象，映射表 {@code system_oauth2_code}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_oauth2_code", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class OAuth2CodeDO extends TenantBaseDO {

    /**
     * 编号，数据库递增。
     *
     * @since 1.0.0
     */
    @TableId(value = "oauth2_code_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long oauth2CodeId;
    /**
     * 授权码。
     *
     * @since 1.0.0
     */
    private String code;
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
     * 关联 {@link OAuth2ClientDO#getClientId()}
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
     * 重定向地址。
     *
     * @since 1.0.0
     */
    private String redirectUri;
    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private String state;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expiresTime;

}
