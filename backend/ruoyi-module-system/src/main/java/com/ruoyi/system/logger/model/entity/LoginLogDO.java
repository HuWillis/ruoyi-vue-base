package com.ruoyi.system.logger.model.entity;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.logger.model.enums.LoginLogTypeEnum;
import com.ruoyi.system.logger.model.enums.LoginResultEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 登录日志表，映射表 {@code system_login_log}。
 * <p>
 * 注意，包括登录和登出两种行为
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_login_log")
@KeySequence("system_login_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LoginLogDO extends TenantBaseDO {

    /**
     * 日志主键。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 日志类型。
     * <p>
     * 枚举 {@link LoginLogTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer logType;
    /**
     * 链路追踪编号。
     *
     * @since 1.0.0
     */
    private String traceId;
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
     * 用户账号。
     * <p>
     * 冗余，因为账号可以变更
     *
     * @since 1.0.0
     */
    private String username;
    /**
     * 登录结果。
     * <p>
     * 枚举 {@link LoginResultEnum}
     *
     * @since 1.0.0
     */
    private Integer result;
    /**
     * 用户 IP。
     *
     * @since 1.0.0
     */
    private String userIp;
    /**
     * 浏览器 UA。
     *
     * @since 1.0.0
     */
    private String userAgent;

}
