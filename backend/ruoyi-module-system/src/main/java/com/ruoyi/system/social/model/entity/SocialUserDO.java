package com.ruoyi.system.social.model.entity;

import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 社交（三方）用户，映射表 {@code system_social_user}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_social_user", autoResultMap = true)
@KeySequence("system_social_user_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 社交平台的类型。
     * <p>
     * 枚举 {@link SocialTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;

    /**
     * 社交 OpenID。
     *
     * @since 1.0.0
     */
    private String openid;
    /**
     * 社交 token。
     *
     * @since 1.0.0
     */
    private String token;
    /**
     * 原始 Token 数据，一般是 JSON 格式。
     *
     * @since 1.0.0
     */
    private String rawTokenInfo;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 用户头像。
     *
     * @since 1.0.0
     */
    private String avatar;
    /**
     * 原始用户数据，一般是 JSON 格式。
     *
     * @since 1.0.0
     */
    private String rawUserInfo;

    /**
     * 最后一次的认证 code。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 最后一次的认证 state。
     *
     * @since 1.0.0
     */
    private String state;

}


