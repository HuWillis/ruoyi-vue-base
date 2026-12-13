package com.ruoyi.system.social.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserRespDTO;
import com.ruoyi.system.social.model.vo.user.SocialUserPageReqVO;
import com.ruoyi.system.social.model.entity.SocialUserDO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 社交用户 Service 接口，例如说社交平台的授权登录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SocialUserService {

    /**
     * 获取指定用户的社交用户列表。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 社交用户列表
     * @since 1.0.0
     */
    List<SocialUserDO> getSocialUserList(Long userId, Integer userType);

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
     * @param userId 用户编号
     * @param userType 全局用户类型
     * @param socialType 社交平台的类型 {@link SocialTypeEnum}
     * @param openid 社交平台的 openid
     * @since 1.0.0
     */
    void unbindSocialUser(Long userId, Integer userType, Integer socialType, String openid);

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

    // ==================== 社交用户 CRUD ====================

    /**
     * 获取社交用户。
     *
     * @param id 编号
     * @return 社交用户
     * @since 1.0.0
     */
    SocialUserDO getSocialUser(Long id);

    /**
     * 获取社交用户分页。
     *
     * @param pageReqVO 分页查询
     * @return 社交用户分页
     * @since 1.0.0
     */
    PageResult<SocialUserDO> getSocialUserPage(SocialUserPageReqVO pageReqVO);

}
