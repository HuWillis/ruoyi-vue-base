package com.ruoyi.system.social.api;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserRespDTO;
import com.ruoyi.system.social.api.dto.SocialUserUnbindReqDTO;
import jakarta.validation.Valid;

/**
 * 社交用户的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SocialUserApi {

    /**
     * 绑定社交用户。
     *
     * @param reqDTO 绑定信息
     * @return 社交用户 OpenID
     * @since 1.0.0
     */
    String bindSocialUser(@Valid SocialUserBindReqDTO reqDTO);

    /**
     * 取消绑定社交用户。
     *
     * @param reqDTO 解绑
     * @since 1.0.0
     */
    void unbindSocialUser(@Valid SocialUserUnbindReqDTO reqDTO);

    /**
     * 获取社交用户，基于 userId。
     *
     * @param userType 用户类型
     * @param userId 用户编号
     * @param socialType 社交平台的类型
     * @return 社交用户
     * @since 1.0.0
     */
    SocialUserRespDTO getSocialUserByUserId(Integer userType, Long userId, Integer socialType);

    /**
     * 获取社交用户。
     * <p>
     * 在认证信息不正确的情况下，也会抛出 {@link ServiceException} 业务异常
     *
     * @param userType 用户类型
     * @param socialType 社交平台的类型
     * @param code 授权码
     * @param state 状态
     * @param redirectUri 发起授权时的回调地址，换取令牌时需与其一致；为空时使用配置中的回调地址
     * @return 社交用户
     * @since 1.0.0
     */
    SocialUserRespDTO getSocialUserByCode(Integer userType, Integer socialType, String code, String state, String redirectUri);

}
