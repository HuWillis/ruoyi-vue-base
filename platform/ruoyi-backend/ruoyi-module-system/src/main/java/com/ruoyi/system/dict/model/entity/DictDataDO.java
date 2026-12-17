package com.ruoyi.system.dict.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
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
@Data
@EqualsAndHashCode(callSuper = true)
public class DictDataDO extends TenantBaseDO {

    /**
     * 字典数据编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "dict_data_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long dictDataId;
    /**
     * 字典排序。
     *
     * @since 1.0.0
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer sort;
    /**
     * 字典标签。
     *
     * @since 1.0.0
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String remark;

}
