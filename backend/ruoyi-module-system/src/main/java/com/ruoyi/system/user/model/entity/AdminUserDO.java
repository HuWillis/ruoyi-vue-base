package com.ruoyi.system.user.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.common.model.SexEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 后台用户的数据库记录，保存账号资料、加密密码和组织关系，映射表 {@code system_users}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_users", autoResultMap = true) // 由于 SQL Server 的 system_user 是关键字，所以使用 system_users
@KeySequence("system_users_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDO extends TenantBaseDO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    private String username;
    /**
     * 加密后的密码。
     * <p>
     * 因为目前使用 {@link BCryptPasswordEncoder} 加密器，所以无需自己处理 salt 盐
     *
     * @since 1.0.0
     */
    private String password;
    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;
    /**
     * 部门 ID。
     *
     * @since 1.0.0
     */
    private Long deptId;
    /**
     * 岗位编号数组。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Set<Long> postIds;
    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    private String email;
    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    private String mobile;
    /**
     * 用户性别。
     * <p>
     * 枚举类 {@link SexEnum}
     *
     * @since 1.0.0
     */
    private Integer sex;
    /**
     * 用户头像。
     *
     * @since 1.0.0
     */
    private String avatar;
    /**
     * 帐号状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 最后登录IP。
     *
     * @since 1.0.0
     */
    private String loginIp;
    /**
     * 最后登录时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime loginDate;

}
