package com.ruoyi.system.sms.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;

/**
 * 短信验证码配置属性，绑定配置前缀 {@code ruoyi.sms-code}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ruoyi.sms-code")
@Validated
@Data
public class SmsCodeProperties {

    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    @NotNull(message = "过期时间不能为空")
    private Duration expireTimes;
    /**
     * 短信发送频率。
     *
     * @since 1.0.0
     */
    @NotNull(message = "短信发送频率不能为空")
    private Duration sendFrequency;
    /**
     * 每日发送最大数量。
     *
     * @since 1.0.0
     */
    @NotNull(message = "每日发送最大数量不能为空")
    private Integer sendMaximumQuantityPerDay;
    /**
     * 每个 IP 每日发送最大数量，跨手机号累计，默认值为 20。
     *
     * @since 1.0.0
     */
    @NotNull(message = "每个 IP 每日发送最大数量不能为空")
    private Integer sendMaximumQuantityPerIpPerDay = 20;
    /**
     * 每个 IP 每小时发送最大数量，跨手机号累计，按自然小时计算，默认值为 10。
     * <p>
     * 默认为每日数量的一半，避免短时间内耗尽当日额度
     *
     * @since 1.0.0
     */
    @NotNull(message = "每个 IP 每小时发送最大数量不能为空")
    private Integer sendMaximumQuantityPerIpPerHour = 10;
    /**
     * 每个验证码最大校验错误次数，达到后验证码作废，需要重新获取，默认值为 5。
     *
     * @since 1.0.0
     */
    @NotNull(message = "验证码最大校验错误次数不能为空")
    private Integer validateMaximumQuantity = 5;
    /**
     * 验证码最小值。
     *
     * @since 1.0.0
     */
    @NotNull(message = "验证码最小值不能为空")
    private Integer beginCode;
    /**
     * 验证码最大值。
     *
     * @since 1.0.0
     */
    @NotNull(message = "验证码最大值不能为空")
    private Integer endCode;

}
