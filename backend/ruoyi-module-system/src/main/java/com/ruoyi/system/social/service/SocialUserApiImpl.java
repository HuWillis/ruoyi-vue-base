package com.ruoyi.system.social.service;

import com.ruoyi.system.social.api.SocialUserApi;

import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserRespDTO;
import com.ruoyi.system.social.api.dto.SocialUserUnbindReqDTO;
import com.ruoyi.system.social.service.SocialUserService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 社交用户的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class SocialUserApiImpl implements SocialUserApi {

    /**
     * 第三方用户服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialUserService socialUserService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String bindSocialUser(SocialUserBindReqDTO reqDTO) {
        return socialUserService.bindSocialUser(reqDTO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void unbindSocialUser(SocialUserUnbindReqDTO reqDTO) {
        socialUserService.unbindSocialUser(reqDTO.getUserId(), reqDTO.getUserType(),
                reqDTO.getSocialType(), reqDTO.getOpenid());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public SocialUserRespDTO getSocialUserByUserId(Integer userType, Long userId, Integer socialType) {
        return socialUserService.getSocialUserByUserId(userType, userId, socialType);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public SocialUserRespDTO getSocialUserByCode(Integer userType, Integer socialType, String code, String state, String redirectUri) {
       return socialUserService.getSocialUserByCode(userType, socialType, code, state, redirectUri);
    }

}
