package com.ruoyi.infra.db.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.mybatis.core.type.EncryptTypeHandler;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据源配置，映射表 {@code infra_data_source_config}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "infra_data_source_config", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class DataSourceConfigDO extends TenantBaseDO {

    /**
     * 主键编号 - Master 数据源。
     *
     * @since 1.0.0
     */
    public static final Long ID_MASTER = 0L;

    /**
     * 主键编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "data_source_config_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long dataSourceConfigId;
    /**
     * 连接名。
     *
     * @since 1.0.0
     */
    private String name;

    /**
     * 数据源连接。
     *
     * @since 1.0.0
     */
    private String url;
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
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String password;

}
