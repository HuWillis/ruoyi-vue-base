package com.ruoyi.system.auth.model.vo;

import com.ruoyi.common.validation.InEnum;
import com.ruoyi.common.validation.Mobile;
import com.ruoyi.system.sms.model.enums.SmsSceneEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 管理端发送手机验证码。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 发送手机验证码 Request VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSmsSendReqVO extends CaptchaVerificationReqVO {

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyiyuanma")
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    /**
     * 短信场景。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信场景", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "发送场景不能为空")
    @InEnum(SmsSceneEnum.class)
    private Integer scene;

}
