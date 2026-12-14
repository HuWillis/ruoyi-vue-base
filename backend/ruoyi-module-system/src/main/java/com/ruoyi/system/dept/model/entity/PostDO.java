package com.ruoyi.system.dept.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位表，映射表 {@code system_post}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_post")
@KeySequence("system_post_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class PostDO extends TenantBaseDO {

    /**
     * 岗位序号。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 岗位名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 岗位编码。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 岗位排序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 状态。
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

}
