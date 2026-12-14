package com.ruoyi.system.dept.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门表，映射表 {@code system_dept}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_dept")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeptDO extends TenantBaseDO {

    /**
     * 父级编号根节点。
     *
     * @since 1.0.0
     */
    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 部门ID。
     *
     * @since 1.0.0
     */
    @TableId(value = "dept_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long deptId;
    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 父部门ID。
     * <p>
     * 关联 {@link #deptId}
     *
     * @since 1.0.0
     */
    private Long parentId;
    /**
     * 显示顺序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 负责人。
     * <p>
     * 关联 {@link AdminUserDO#getUserId()}
     *
     * @since 1.0.0
     */
    private Long leaderUserId;
    /**
     * 联系电话。
     *
     * @since 1.0.0
     */
    private String phone;
    /**
     * 邮箱。
     *
     * @since 1.0.0
     */
    private String email;
    /**
     * 部门状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
