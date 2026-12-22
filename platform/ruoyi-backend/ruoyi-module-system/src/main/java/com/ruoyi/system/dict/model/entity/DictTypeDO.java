package com.ruoyi.system.dict.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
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
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictTypeDO extends TenantBaseDO {

    /**
     * 字典主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "dict_type_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long dictTypeId;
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
     * 平台标准类型按枚举记录 SYSTEM 或 BUSINESS，动态模板及租户类型为 DYNAMIC。
     *
     * @since 1.0.0
     */
    private String category;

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
