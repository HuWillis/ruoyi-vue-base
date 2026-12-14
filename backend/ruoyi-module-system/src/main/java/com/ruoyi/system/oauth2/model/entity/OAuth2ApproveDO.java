package com.ruoyi.system.oauth2.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * OAuth2 批准持久化对象，映射表 {@code system_oauth2_approve}。
 * <p>
 * 用户在 sso.vue 界面时，记录接受的 scope 列表
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_oauth2_approve", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class OAuth2ApproveDO extends TenantBaseDO {

    /**
     * 编号，数据库自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "oauth2_approve_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long oauth2ApproveId;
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
    private String scope;
    /**
     * 是否接受。
     * <p>
     * true - 接受
     * false - 拒绝
     *
     * @since 1.0.0
     */
    private Boolean approved;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expiresTime;

}
