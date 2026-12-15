package com.ruoyi.framework.security.spi.oauth2.dto;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.validation.InEnum;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * OAuth2.0 访问令牌创建 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class OAuth2AccessTokenCreateReqDTO implements Serializable {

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
    @NotNull(message = "用户类型不能为空")
    @InEnum(value = UserTypeEnum.class, message = "用户类型必须是 {value}")
    private Integer userType;
    /**
     * 客户端编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "客户端编号不能为空")
    private String clientId;
    /**
     * 授权范围。
     *
     * @since 1.0.0
     */
    private List<String> scopes;

}
