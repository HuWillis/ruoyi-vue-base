package com.ruoyi.system.sms.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_sms_template_type", name = "短信模板的类型",
        code = "type")
public enum SmsTemplateTypeEnum {

    /**
     * 验证码。
     *
     * @since 1.0.0
     */
    @DictItem(label = "验证码", color = "warning", sort = 1)
    VERIFICATION_CODE(1),
    /**
     * 通知。
     *
     * @since 1.0.0
     */
    @DictItem(label = "通知", color = "primary", sort = 2)
    NOTICE(2),
    /**
     * 营销。
     *
     * @since 1.0.0
     */
    @DictItem(label = "营销", color = "danger", sort = 0)
    PROMOTION(3),
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final int type;

}
