package com.ruoyi.framework.security.spi.oauth2.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * OAuth2.0 访问令牌的信息 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class OAuth2AccessTokenRespDTO implements Serializable {

    /**
     * 访问令牌。
     *
     * @since 1.0.0
     */
    private String accessToken;
    /**
     * 刷新令牌。
     *
     * @since 1.0.0
     */
    private String refreshToken;
    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expiresTime;

}
