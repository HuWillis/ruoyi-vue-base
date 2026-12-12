package com.ruoyi.system.sms.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信的模板类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SmsTemplateTypeEnum {

    /**
     * 验证码。
     *
     * @since 1.0.0
     */
    VERIFICATION_CODE(1),
    /**
     * 通知。
     *
     * @since 1.0.0
     */
    NOTICE(2),
    /**
     * 营销。
     *
     * @since 1.0.0
     */
    PROMOTION(3),
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final int type;

}
