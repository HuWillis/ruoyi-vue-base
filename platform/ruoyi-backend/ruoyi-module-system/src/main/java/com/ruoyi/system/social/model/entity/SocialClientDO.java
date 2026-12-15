package com.ruoyi.system.social.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import me.zhyd.oauth.config.AuthConfig;

/**
 * 社交客户端持久化对象，映射表 {@code system_social_client}。
 * <p>
 * 对应 {@link AuthConfig} 配置，满足不同租户，有自己的客户端配置，实现社交（三方）登录
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_social_client", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialClientDO extends TenantBaseDO {

    /**
     * 编号，自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "social_client_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long socialClientId;
    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 社交类型。
     * <p>
     * 枚举 {@link SocialTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer socialType;
    /**
     * 用户类型。
     * <p>
     * 目的：不同用户类型，对应不同的小程序，需要自己的配置
     * <p>
     * 枚举 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

    /**
     * 客户端 id。
     *
     * @since 1.0.0
     */
    private String clientId;
    /**
     * 客户端 Secret。
     *
     * @since 1.0.0
     */
    private String clientSecret;

    /**
     * 代理编号。
     * <p>
     * 目前只有部分“社交类型”在使用：
     * 1. 企业微信：对应授权方的网页应用 ID
     *
     * @since 1.0.0
     */
    private String agentId;

    /**
     * publicKey 公钥。
     * <p>
     * 目前只有部分“社交类型”在使用：
     * 1. 支付宝：支付宝公钥
     *
     * @since 1.0.0
     */
    private String publicKey;

}
