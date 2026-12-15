package com.ruoyi.system.auth.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 电脑领取扫码登录结果 响应数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 扫码登录结果 Response VO")
@Data
public class AuthQrcodePollRespVO {

    /**
     * 扫码状态，参见 AuthQrcodeStatusEnum。
     *
     * @since 1.0.0
     */
    @Schema(description = "扫码状态，参见 AuthQrcodeStatusEnum", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    /**
     * 电脑独立登录结果，仅确认成功时返回。
     *
     * @since 1.0.0
     */
    @Schema(description = "电脑独立登录结果，仅确认成功时返回")
    @ToString.Exclude
    private AuthLoginRespVO login;

}
