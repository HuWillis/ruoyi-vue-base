package com.ruoyi.system.sms.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.sms.model.enums.SmsTemplateTypeEnum;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * 短信模板持久化对象，映射表 {@code system_sms_template}。
 * <p>
 * 上游版本记录为 2021-01-25。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_sms_template", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsTemplateDO extends TenantBaseDO {

    /**
     * 自增编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "sms_template_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long smsTemplateId;

    // ========= 模板相关字段 =========

    /**
     * 短信类型。
     * <p>
     * 枚举 {@link SmsTemplateTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 启用状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 模板编码，保证唯一。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 模板名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 模板内容。
     * <p>
     * 内容的参数，使用 {} 包括，例如 {name}
     *
     * @since 1.0.0
     */
    private String content;
    /**
     * 参数数组(自动根据内容生成)。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> params;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;
    /**
     * 短信 API 的模板编号。
     *
     * @since 1.0.0
     */
    private String apiTemplateId;

    // ========= 渠道相关字段 =========

    /**
     * 短信渠道编号。
     * <p>
     * 关联 {@link SmsChannelDO#getSmsChannelId()}
     *
     * @since 1.0.0
     */
    private Long channelId;
    /**
     * 短信渠道编码。
     * <p>
     * 冗余 {@link SmsChannelDO#getCode()}
     *
     * @since 1.0.0
     */
    private String channelCode;

}
