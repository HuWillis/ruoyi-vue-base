package com.ruoyi.system.sms.model.vo.template;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 管理端短信模板的发送。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 短信模板的发送 Request VO")
@Data
public class SmsTemplateSendReqVO {

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "15601691300")
    @NotNull(message = "手机号不能为空")
    private String mobile;

    /**
     * 模板编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_01")
    @NotNull(message = "模板编码不能为空")
    private String templateCode;

    /**
     * 模板参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板参数")
    private Map<String, Object> templateParams;

}
