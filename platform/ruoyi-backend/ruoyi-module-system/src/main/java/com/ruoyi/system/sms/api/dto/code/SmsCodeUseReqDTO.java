package com.ruoyi.system.sms.api.dto.code;

import com.ruoyi.common.validation.InEnum;
import com.ruoyi.common.validation.Mobile;
import com.ruoyi.system.sms.model.enums.SmsSceneEnum;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 短信验证码的使用 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsCodeUseReqDTO {

    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    @Mobile
    @NotEmpty(message = "手机号不能为空")
    private String mobile;
    /**
     * 发送场景。
     *
     * @since 1.0.0
     */
    @NotNull(message = "发送场景不能为空")
    @InEnum(SmsSceneEnum.class)
    private Integer scene;
    /**
     * 验证码。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "验证码")
    private String code;
    /**
     * 使用 IP。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "使用 IP 不能为空")
    private String usedIp;

}
