package com.ruoyi.system.permission.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.permission.model.enums.DataScopeEnum;
import com.ruoyi.system.permission.model.enums.RoleTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * 角色持久化对象，映射表 {@code system_role}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_role", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleDO extends TenantBaseDO {

    /**
     * 角色ID。
     *
     * @since 1.0.0
     */
    @TableId(value = "role_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long roleId;
    /**
     * 角色名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 角色标识。
     * <p>
     * 枚举
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 角色排序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 角色状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 角色类型。
     * <p>
     * 枚举 {@link RoleTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

    /**
     * 数据范围。
     * <p>
     * 枚举 {@link DataScopeEnum}
     *
     * @since 1.0.0
     */
    private Integer dataScope;
    /**
     * 数据范围(指定部门数组)。
     * <p>
     * 适用于 {@link #dataScope} 的值为 {@link DataScopeEnum#DEPT_CUSTOM} 时
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Set<Long> dataScopeDeptIds;

}
