package com.ruoyi.system.dept.model.entity;

import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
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
@KeySequence("system_user_post_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class UserPostDO extends TenantBaseDO {

    /**
     * 自增主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 用户编号。
     * <p>
     * 关联 {@link AdminUserDO#getId()}
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 角色 ID。
     * <p>
     * 关联 {@link PostDO#getId()}
     *
     * @since 1.0.0
     */
    private Long postId;

}
