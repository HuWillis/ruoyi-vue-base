package com.ruoyi.system.notify.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;

/**
 * 站内信模版持久化对象，映射表 {@code system_notify_template}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_notify_template", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotifyTemplateDO extends TenantBaseDO {

    /**
     * ID。
     *
     * @since 1.0.0
     */
    @TableId(value = "notify_template_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long notifyTemplateId;
    /**
     * 模版名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 模版编码。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 模版类型。
     * <p>
     * 对应 system_notify_template_type 字典
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 发送人名称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 模版内容。
     *
     * @since 1.0.0
     */
    private String content;
    /**
     * 参数数组。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> params;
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
