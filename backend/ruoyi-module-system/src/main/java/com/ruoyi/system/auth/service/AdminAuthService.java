package com.ruoyi.system.auth.service;

import com.ruoyi.system.auth.model.vo.AuthLoginRespVO;
import com.ruoyi.system.auth.model.vo.AuthSmsLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthResetPasswordReqVO;
import com.ruoyi.system.auth.model.vo.AuthSocialLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthRegisterReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollReqVO;
import com.ruoyi.system.auth.model.vo.AuthSmsSendReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollRespVO;
import com.ruoyi.system.user.model.entity.AdminUserDO;

import jakarta.validation.Valid;

/**
 * 管理后台的认证服务接口。
 * <p>
 * 提供用户的登录、登出的能力
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface AdminAuthService {

    /**
     * 验证账号 + 密码。如果通过，则返回用户。
     *
     * @param username 账号
     * @param password 密码
     * @return 用户
     * @since 1.0.0
     */
    AdminUserDO authenticate(String username, String password);

    /**
     * 账号登录。
     *
     * @param reqVO 登录信息
     * @return 登录结果
     * @since 1.0.0
     */
    AuthLoginRespVO login(@Valid AuthLoginReqVO reqVO);

    /**
     * 轮询二维码，确认后登录并签发电脑端令牌。
     *
     * @param reqVO 二维码编号及领取凭证
     * @return 二维码状态及登录结果
     * @since 1.0.0
     */
    AuthQrcodePollRespVO qrcodeLogin(@Valid AuthQrcodePollReqVO reqVO);

    /**
     * 基于 token 退出登录。
     *
     * @param token 令牌
     * @param logType 登出类型
     * @since 1.0.0
     */
    void logout(String token, Integer logType);

    /**
     * 短信验证码发送。
     *
     * @param reqVO 发送请求
     * @since 1.0.0
     */
    void sendSmsCode(AuthSmsSendReqVO reqVO);

    /**
     * 短信登录。
     *
     * @param reqVO 登录信息
     * @return 登录结果
     * @since 1.0.0
     */
    AuthLoginRespVO smsLogin(AuthSmsLoginReqVO reqVO);

    /**
     * 社交快捷登录，使用 code 授权码。
     *
     * @param reqVO 登录信息
     * @return 登录结果
     * @since 1.0.0
     */
    AuthLoginRespVO socialLogin(@Valid AuthSocialLoginReqVO reqVO);

    /**
     * 刷新访问令牌。
     *
     * @param refreshToken 刷新令牌
     * @return 登录结果
     * @since 1.0.0
     */
    AuthLoginRespVO refreshToken(String refreshToken);

    /**
     * 用户注册。
     *
     * @param createReqVO 注册用户
     * @return 注册结果
     * @since 1.0.0
     */
    AuthLoginRespVO register(AuthRegisterReqVO createReqVO);

    /**
     * 重置密码。
     *
     * @param reqVO 验证码信息
     * @since 1.0.0
     */
    void resetPassword(AuthResetPasswordReqVO reqVO);

}
