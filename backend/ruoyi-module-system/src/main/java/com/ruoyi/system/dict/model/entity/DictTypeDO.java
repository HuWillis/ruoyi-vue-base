package com.ruoyi.system.dict.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 字典类型表，映射表 {@code system_dict_type}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_dict_type")
@KeySequence("system_dict_type_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class DictTypeDO extends BaseDO {

    /**
     * 字典主键。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 字典名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    private String type;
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

    /**
     * 删除时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime deletedTime;

}
