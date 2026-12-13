package com.ruoyi.system.dict.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据表，映射表 {@code system_dict_data}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_dict_data")
@KeySequence("system_dict_data_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@TenantIgnore
public class DictDataDO extends BaseDO {

    /**
     * 字典数据编号。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 字典排序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 字典标签。
     *
     * @since 1.0.0
     */
    private String label;
    /**
     * 字典值。
     *
     * @since 1.0.0
     */
    private String value;
    /**
     * 字典类型。
     * <p>
     * 冗余 {@link DictDataDO#getDictType()}
     *
     * @since 1.0.0
     */
    private String dictType;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 颜色类型。
     * <p>
     * 对应到 element-ui 为 default、primary、success、info、warning、danger
     *
     * @since 1.0.0
     */
    private String colorType;
    /**
     * css 样式。
     *
     * @since 1.0.0
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String cssClass;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

}
