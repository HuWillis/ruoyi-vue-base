package com.ruoyi.system.sms.gateway.property;

import com.ruoyi.system.sms.gateway.enums.SmsChannelEnum;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 短信渠道配置类。
 * <p>
 * 上游版本记录为 2021/1/25 17:01。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@Validated
public class SmsChannelProperties {

    /**
     * 渠道编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "短信渠道 ID 不能为空")
    private Long id;
    /**
     * 短信签名。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "短信签名不能为空")
    private String signature;
    /**
     * 渠道编码。
     * <p>
     * 枚举 {@link SmsChannelEnum}
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "渠道编码不能为空")
    private String code;
    /**
     * 短信 API 的账号。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "短信 API 的账号不能为空")
    private String apiKey;
    /**
     * 短信 API 的密钥。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "短信 API 的密钥不能为空")
    private String apiSecret;
    /**
     * 短信发送回调 URL。
     *
     * @since 1.0.0
     */
    private String callbackUrl;

}
