package com.ruoyi.system.oauth2.service;

import com.ruoyi.framework.security.spi.oauth2.OAuth2TokenCommonApi;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.security.spi.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import com.ruoyi.framework.security.spi.oauth2.dto.OAuth2AccessTokenCreateReqDTO;
import com.ruoyi.framework.security.spi.oauth2.dto.OAuth2AccessTokenRespDTO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * OAuth2.0 Token跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class OAuth2TokenApiImpl implements OAuth2TokenCommonApi {

    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2TokenService oauth2TokenService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenRespDTO createAccessToken(OAuth2AccessTokenCreateReqDTO reqDTO) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createAccessToken(
                reqDTO.getUserId(), reqDTO.getUserType(), reqDTO.getClientId(), reqDTO.getScopes());
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenCheckRespDTO checkAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.checkAccessToken(accessToken);
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenCheckRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenRespDTO removeAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.removeAccessToken(accessToken);
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void removeAccessToken(Long userId, Integer userType) {
        oauth2TokenService.removeAccessToken(userId, userType);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenRespDTO refreshAccessToken(String refreshToken, String clientId) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.refreshAccessToken(refreshToken, clientId);
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

}
