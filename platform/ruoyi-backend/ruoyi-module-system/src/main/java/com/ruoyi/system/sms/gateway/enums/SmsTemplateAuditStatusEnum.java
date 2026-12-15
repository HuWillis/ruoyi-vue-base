package com.ruoyi.system.sms.gateway.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信模板的审核状态枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum SmsTemplateAuditStatusEnum {

    /**
     * 审核中。
     *
     * @since 1.0.0
     */
    CHECKING(1),
    /**
     * 成功。
     *
     * @since 1.0.0
     */
    SUCCESS(2),
    /**
     * 失败。
     *
     * @since 1.0.0
     */
    FAIL(3);

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;

}
