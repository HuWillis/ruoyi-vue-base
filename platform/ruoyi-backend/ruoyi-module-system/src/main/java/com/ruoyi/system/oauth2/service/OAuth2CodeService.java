package com.ruoyi.system.oauth2.service;

import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;

import java.util.List;

/**
 * OAuth2.0 授权码服务接口。
 * <p>
 * 从功能上，和 Spring Security OAuth 的 JdbcAuthorizationCodeServices 的功能，提供授权码的操作
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface OAuth2CodeService {

    /**
     * 创建授权码。
     * <p>
     * 参考 JdbcAuthorizationCodeServices 的 createAuthorizationCode 方法
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param clientId 客户端编号
     * @param scopes 授权范围
     * @param redirectUri 重定向 URI
     * @param state 状态
     * @return 授权码的信息
     * @since 1.0.0
     */
    OAuth2CodeDO createAuthorizationCode(Long userId, Integer userType, String clientId,
                                         List<String> scopes, String redirectUri, String state);

    /**
     * 使用授权码。
     *
     * @param code 授权码
     * @return OAuth2 授权码持久化对象
     * @since 1.0.0
     */
    OAuth2CodeDO consumeAuthorizationCode(String code);

}
