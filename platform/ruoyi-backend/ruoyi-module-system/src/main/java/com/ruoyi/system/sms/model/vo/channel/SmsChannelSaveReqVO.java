package com.ruoyi.system.sms.model.vo.channel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotNull;

/**
 * 管理端短信渠道创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 短信渠道创建/修改 Request VO")
@Data
public class SmsChannelSaveReqVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 短信签名。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信签名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
    @NotNull(message = "短信签名不能为空")
    private String signature;

    /**
     * 渠道编码，参见 SmsChannelEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "渠道编码，参见 SmsChannelEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "YUN_PIAN")
    @NotNull(message = "渠道编码不能为空")
    private String code;

    /**
     * 启用状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "启用状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "启用状态不能为空")
    private Integer status;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "好吃！")
    private String remark;

    /**
     * 短信 API 的账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信 API 的账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @NotNull(message = "短信 API 的账号不能为空")
    private String apiKey;

    /**
     * 短信 API 的密钥。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信 API 的密钥", example = "yuanma")
    private String apiSecret;

    /**
     * 短信发送回调 URL。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信发送回调 URL", example = "http://www.iocoder.cn")
    @URL(message = "回调 URL 格式不正确")
    private String callbackUrl;

}
