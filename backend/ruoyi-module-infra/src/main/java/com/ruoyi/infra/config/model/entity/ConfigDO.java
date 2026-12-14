package com.ruoyi.infra.config.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.config.model.enums.ConfigTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 参数配置表，映射表 {@code infra_config}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_config")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigDO extends TenantBaseDO {

    /**
     * 参数主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "config_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long configId;
    /**
     * 参数分类。
     *
     * @since 1.0.0
     */
    private String category;
    /**
     * 参数名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 参数键名。
     * <p>
     * 支持多 DB 类型时，无法直接使用 key + @TableField("config_key") 来实现转换，原因是 "config_key" AS key 而存在报错
     *
     * @since 1.0.0
     */
    private String configKey;
    /**
     * 参数键值。
     *
     * @since 1.0.0
     */
    private String value;
    /**
     * 参数类型。
     * <p>
     * 枚举 {@link ConfigTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 是否可见。
     * <p>
     * 不可见的参数，一般是敏感参数，前端不可获取
     *
     * @since 1.0.0
     */
    private Boolean visible;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

}
