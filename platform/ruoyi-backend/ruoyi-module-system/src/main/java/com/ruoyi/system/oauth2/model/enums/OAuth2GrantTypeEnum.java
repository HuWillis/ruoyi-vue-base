package com.ruoyi.system.oauth2.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_oauth2_grant_type", name = "OAuth 2.0 授权类型",
        code = "grantType")
public enum OAuth2GrantTypeEnum {

    /**
     * 密码模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "password", color = "default", sort = 1)
    PASSWORD("password"),
    /**
     * 授权码模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "authorization_code", color = "primary", sort = 2)
    AUTHORIZATION_CODE("authorization_code"),
    /**
     * 简化模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "implicit", color = "success", sort = 3)
    IMPLICIT("implicit"),
    /**
     * 客户端模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "client_credentials", color = "default", sort = 4)
    CLIENT_CREDENTIALS("client_credentials"),
    /**
     * 刷新模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "refresh_token", color = "info", sort = 5)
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
