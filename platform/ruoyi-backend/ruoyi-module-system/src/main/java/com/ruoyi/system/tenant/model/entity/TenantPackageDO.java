package com.ruoyi.system.tenant.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.Set;

/**
 * 租户套餐持久化对象，映射表 {@code system_tenant_package}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_tenant_package", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TenantIgnore
public class TenantPackageDO extends BaseDO {

    /**
     * 套餐编号，自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "tenant_package_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long tenantPackageId;
    /**
     * 套餐名，唯一。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 租户套餐状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;
    /**
     * 关联的菜单编号。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Set<Long> menuIds;

}
