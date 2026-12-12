package com.ruoyi.system.social.api.dto;

import lombok.Data;

/**
 * 微信公众号 JSAPI 签名 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SocialWxJsapiSignatureRespDTO {

    /**
     * 微信公众号的 appId。
     *
     * @since 1.0.0
     */
    private String appId;
    /**
     * 匿名串。
     *
     * @since 1.0.0
     */
    private String nonceStr;
    /**
     * 时间戳。
     *
     * @since 1.0.0
     */
    private Long timestamp;
    /**
     * URL。
     *
     * @since 1.0.0
     */
    private String url;
    /**
     * 签名。
     *
     * @since 1.0.0
     */
    private String signature;

}
