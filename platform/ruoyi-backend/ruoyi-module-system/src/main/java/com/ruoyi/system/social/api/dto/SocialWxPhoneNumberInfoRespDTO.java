package com.ruoyi.system.social.api.dto;

import lombok.Data;

/**
 * 微信小程序的手机信息 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SocialWxPhoneNumberInfoRespDTO {

    /**
     * 用户绑定的手机号（国外手机号会有区号）
     *
     * @since 1.0.0
     */
    private String phoneNumber;

    /**
     * 没有区号的手机号。
     *
     * @since 1.0.0
     */
    private String purePhoneNumber;
    /**
     * 区号。
     *
     * @since 1.0.0
     */
    private String countryCode;

}
