package com.ruoyi.system.oauth2.model.vo.client;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.ruoyi.common.model.PageParam;

/**
 * 管理端OAuth2 客户端分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - OAuth2 客户端分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OAuth2ClientPageReqVO extends PageParam {

    /**
     * 应用名，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名，模糊匹配", example = "土豆")
    private String name;

    /**
     * 状态，参见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举", example = "1")
    private Integer status;

}
