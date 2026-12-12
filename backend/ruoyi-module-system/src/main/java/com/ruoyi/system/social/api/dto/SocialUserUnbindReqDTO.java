package com.ruoyi.system.social.api.dto;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.NoArgsConstructor;

/**
 * 社交绑定 Request DTO，使用 code 授权码。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SocialUserUnbindReqDTO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "用户编号不能为空")
    private Long userId;
    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @InEnum(UserTypeEnum.class)
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    /**
     * 社交平台的类型。
     *
     * @since 1.0.0
     */
    @InEnum(SocialTypeEnum.class)
    @NotNull(message = "社交平台的类型不能为空")
    private Integer socialType;

    /**
     * 社交平台的 OpenID。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "社交平台的 openid 不能为空")
    private String openid;

}
