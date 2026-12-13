package com.ruoyi.system.tenant.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.mybatis.core.type.StringListTypeHandler;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户持久化对象，映射表 {@code system_tenant}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_tenant", autoResultMap = true)
@KeySequence("system_tenant_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TenantIgnore
public class TenantDO extends BaseDO {

    /**
     * 套餐编号 - 系统。
     *
     * @since 1.0.0
     */
    public static final Long PACKAGE_ID_SYSTEM = 0L;

    /**
     * 租户编号，自增。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 租户名，唯一。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 联系人的用户编号。
     * <p>
     * 关联 {@link AdminUserDO#getId()}
     *
     * @since 1.0.0
     */
    private Long contactUserId;
    /**
     * 联系人。
     *
     * @since 1.0.0
     */
    private String contactName;
    /**
     * 联系手机。
     *
     * @since 1.0.0
     */
    private String contactMobile;
    /**
     * 租户状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 绑定域名列表。
     * <p>
     * 1. 考虑到对微信小程序的兼容，也允许传递 appid
     * 2. 为什么是数组，考虑到管理后台、会员前台都有独立的域名，又或者多个管理后台
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> websites;
    /**
     * 租户套餐编号。
     * <p>
     * 关联 {@link TenantPackageDO#getId()}
     * 特殊逻辑：系统内置租户，不使用套餐，暂时使用 {@link #PACKAGE_ID_SYSTEM} 标识
     *
     * @since 1.0.0
     */
    private Long packageId;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expireTime;
    /**
     * 账号数量。
     *
     * @since 1.0.0
     */
    private Integer accountCount;

}
