package com.ruoyi.system.oauth2.model.enums;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * OAuth2 授权类型（模式）的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum OAuth2GrantTypeEnum {

    /**
     * 密码模式。
     *
     * @since 1.0.0
     */
    PASSWORD("password"),
    /**
     * 授权码模式。
     *
     * @since 1.0.0
     */
    AUTHORIZATION_CODE("authorization_code"),
    /**
     * 简化模式。
     *
     * @since 1.0.0
     */
    IMPLICIT("implicit"),
    /**
     * 客户端模式。
     *
     * @since 1.0.0
     */
    CLIENT_CREDENTIALS("client_credentials"),
    /**
     * 刷新模式。
     *
     * @since 1.0.0
     */
    REFRESH_TOKEN("refresh_token"),
    ;

    /**
     * 授权类型。
     *
     * @since 1.0.0
     */
    private final String grantType;

    /**
     * 按授权方式查找对应实现。
     *
     * @param grantType 授权类型
     * @return 指定授权方式的处理器
     * @since 1.0.0
     */
    public static OAuth2GrantTypeEnum getByGrantType(String grantType) {
        return ArrayUtil.firstMatch(o -> o.getGrantType().equals(grantType), values());
    }

}
