package com.ruoyi.system.social.model.vo.client;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端社交客户端分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 社交客户端分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SocialClientPageReqVO extends PageParam {

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", example = "ruoyi商城")
    private String name;

    /**
     * 社交平台的类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "社交平台的类型", example = "31")
    private Integer socialType;

    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型", example = "2")
    private Integer userType;

    /**
     * 客户端标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "客户端编号", example = "145442115")
    private String clientId;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

}
