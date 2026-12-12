package com.ruoyi.system.sms.api.dto.code;

import com.ruoyi.common.validation.InEnum;
import com.ruoyi.common.validation.Mobile;
import com.ruoyi.system.sms.model.enums.SmsSceneEnum;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 短信验证码的发送 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsCodeSendReqDTO {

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
     * 发送 IP。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "发送 IP 不能为空")
    private String createIp;

}
