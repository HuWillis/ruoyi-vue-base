package com.ruoyi.system.social.api.dto;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 取消绑定社交用户 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserBindReqDTO {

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
     * 授权码。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "授权码不能为空")
    private String code;
    /**
     * state。
     *
     * @since 1.0.0
     */
    @NotNull(message = "state 不能为空")
    private String state;
    /**
     * 发起授权时的回调地址。
     * <p>
     * 网页授权换取令牌时需与发起授权时一致；小程序等直接使用 code 的平台为空
     *
     * @since 1.0.0
     */
    private String redirectUri;

}
