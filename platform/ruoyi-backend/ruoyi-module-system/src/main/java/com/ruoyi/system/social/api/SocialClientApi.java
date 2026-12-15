package com.ruoyi.system.social.api;

import com.ruoyi.system.social.api.dto.SocialWxaSubscribeTemplateRespDTO;
import com.ruoyi.system.social.api.dto.SocialWxJsapiSignatureRespDTO;
import com.ruoyi.system.social.api.dto.SocialWxPhoneNumberInfoRespDTO;
import com.ruoyi.system.social.api.dto.SocialWxQrcodeReqDTO;
import com.ruoyi.system.social.api.dto.SocialWxaSubscribeMessageSendReqDTO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 社交应用的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SocialClientApi {

    /**
     * 获取社交平台的授权 URL。
     *
     * @param socialType 社交平台的类型 {@link SocialTypeEnum}
     * @param userType 用户类型
     * @param redirectUri 重定向 URL
     * @return 社交平台的授权 URL
     * @since 1.0.0
     */
    String getAuthorizeUrl(Integer socialType, Integer userType, String redirectUri);

    /**
     * 获取指定用户类型下，已具备授权配置的社交平台类型列表。
     * <p>
     * 只返回平台类型，不包含任何凭据；只判断配置完整，不请求社交平台校验凭据
     *
     * @param userType 用户类型
     * @return 社交平台的类型列表 {@link SocialTypeEnum}；未开启 JustAuth 时返回空列表
     * @since 1.0.0
     */
    List<Integer> getAvailableSocialTypeList(Integer userType);

    /**
     * 创建微信公众号 JS SDK 初始化所需的签名。
     *
     * @param userType 用户类型
     * @param url 访问的 URL 地址
     * @return 签名
     * @since 1.0.0
     */
    SocialWxJsapiSignatureRespDTO createWxMpJsapiSignature(Integer userType, String url);

    //======================= 微信小程序独有 =======================

    /**
     * 获取微信小程序的手机信息。
     *
     * @param userType 用户类型
     * @param phoneCode 手机授权码
     * @return 手机信息
     * @since 1.0.0
     */
    SocialWxPhoneNumberInfoRespDTO getWxMaPhoneNumberInfo(Integer userType, String phoneCode);

    /**
     * 获取小程序二维码。
     *
     * @param reqVO 请求信息
     * @return 小程序二维码
     * @since 1.0.0
     */
    byte[] getWxaQrcode(@Valid SocialWxQrcodeReqDTO reqVO);

    /**
     * 获取微信小程订阅模板。
     *
     * @param userType 用户类型
     * @return 小程序订阅消息模版
     * @since 1.0.0
     */
    List<SocialWxaSubscribeTemplateRespDTO> getWxaSubscribeTemplateList(Integer userType);

    /**
     * 发送微信小程序订阅消息。
     *
     * @param reqDTO 请求
     * @since 1.0.0
     */
    void sendWxaSubscribeMessage(SocialWxaSubscribeMessageSendReqDTO reqDTO);

}
