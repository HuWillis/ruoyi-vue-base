package com.ruoyi.system.mail.model.entity;

import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 邮箱账号持久化对象，映射表 {@code system_mail_account}。
 * <p>
 * 用途：配置发送邮箱的账号
 * <p>
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_mail_account", autoResultMap = true)
@KeySequence("system_mail_account_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@TenantIgnore
public class MailAccountDO extends BaseDO {

    /**
     * 主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 邮箱。
     *
     * @since 1.0.0
     */
    private String mail;

    /**
     * 用户名。
     *
     * @since 1.0.0
     */
    private String username;
    /**
     * 密码。
     *
     * @since 1.0.0
     */
    private String password;
    /**
     * SMTP 服务器域名。
     *
     * @since 1.0.0
     */
    private String host;
    /**
     * SMTP 服务器端口。
     *
     * @since 1.0.0
     */
    private Integer port;
    /**
     * 是否开启 SSL。
     *
     * @since 1.0.0
     */
    private Boolean sslEnable;
    /**
     * 是否开启 STARTTLS。
     *
     * @since 1.0.0
     */
    private Boolean starttlsEnable;
    /**
     * SMTP 读取超时，单位：毫秒。
     * <p>
     * 0 表示不限制
     *
     * @since 1.0.0
     */
    private Integer timeout = 0;

}
