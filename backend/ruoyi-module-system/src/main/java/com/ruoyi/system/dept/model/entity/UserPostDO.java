package com.ruoyi.system.dept.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户和岗位关联，映射表 {@code system_user_post}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_user_post")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserPostDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "user_post_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long userPostId;
    /**
     * 用户编号。
     * <p>
     * 关联 {@link AdminUserDO#getUserId()}
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 角色 ID。
     * <p>
     * 关联 {@link PostDO#getPostId()}
     *
     * @since 1.0.0
     */
    private Long postId;

}
