package com.ruoyi.system.sms.gateway.client.dto;

import com.ruoyi.system.sms.gateway.enums.SmsTemplateAuditStatusEnum;
import lombok.Data;

/**
 * 短信模板 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsTemplateRespDTO {

    /**
     * 模板编号。
     *
     * @since 1.0.0
     */
    private String id;
    /**
     * 短信内容。
     *
     * @since 1.0.0
     */
    private String content;
    /**
     * 审核状态。
     * <p>
     * 枚举 {@link SmsTemplateAuditStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer auditStatus;
    /**
     * 审核未通过的理由。
     *
     * @since 1.0.0
     */
    private String auditReason;

}
