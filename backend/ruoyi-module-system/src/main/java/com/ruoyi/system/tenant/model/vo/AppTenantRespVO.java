package com.ruoyi.system.tenant.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户 App - 租户 响应数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "用户 App - 租户 Response VO")
@Data
public class AppTenantRespVO {

    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 租户名。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

}
