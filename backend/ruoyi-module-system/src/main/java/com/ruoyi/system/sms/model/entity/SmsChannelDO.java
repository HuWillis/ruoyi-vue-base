package com.ruoyi.system.sms.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.system.sms.gateway.enums.SmsChannelEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 短信渠道持久化对象，映射表 {@code system_sms_channel}。
 * <p>
 * 上游版本记录为 2021-01-25。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_sms_channel", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsChannelDO extends TenantBaseDO {

    /**
     * 渠道编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "sms_channel_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long smsChannelId;
    /**
     * 短信签名。
     *
     * @since 1.0.0
     */
    private String signature;
    /**
     * 渠道编码。
     * <p>
     * 枚举 {@link SmsChannelEnum}
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 启用状态。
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
     * 短信 API 的账号。
     *
     * @since 1.0.0
     */
    private String apiKey;
    /**
     * 短信 API 的密钥。
     *
     * @since 1.0.0
     */
    private String apiSecret;
    /**
     * 短信发送回调 URL。
     *
     * @since 1.0.0
     */
    private String callbackUrl;

}
