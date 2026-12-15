package com.ruoyi.system.social.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 社交用户的绑定，映射表 {@code system_social_user_bind}。
 * <p>
 * 即 {@link SocialUserDO} 与 UserDO 的关联表
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_social_user_bind", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserBindDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "social_user_bind_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long socialUserBindId;
    /**
     * 关联的用户编号。
     * <p>
     * 关联 UserDO 的编号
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
     * 社交平台的用户编号。
     * <p>
     * 关联 {@link SocialUserDO#getSocialUserId()}
     *
     * @since 1.0.0
     */
    private Long socialUserId;
    /**
     * 社交平台的类型。
     * <p>
     * 冗余 {@link SocialUserDO#getType()}
     *
     * @since 1.0.0
     */
    private Integer socialType;

}
