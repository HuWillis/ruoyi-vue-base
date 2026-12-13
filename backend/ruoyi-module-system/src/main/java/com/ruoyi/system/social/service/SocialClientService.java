package com.ruoyi.system.social.service;

import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.social.api.dto.SocialWxQrcodeReqDTO;
import com.ruoyi.system.social.api.dto.SocialWxaSubscribeMessageSendReqDTO;
import com.ruoyi.system.social.model.vo.client.SocialClientPageReqVO;
import com.ruoyi.system.social.model.vo.client.SocialClientSaveReqVO;
import com.ruoyi.system.social.model.entity.SocialClientDO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import jakarta.validation.Valid;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.subscribemsg.TemplateInfo;
import me.zhyd.oauth.model.AuthUser;

import java.util.List;

/**
 * 社交应用服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SocialClientService {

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
     * 请求社交平台，获取授权的用户。
     *
     * @param socialType 社交平台的类型
     * @param userType 用户类型
     * @param code 授权码
     * @param state 授权 state
     * @param redirectUri 发起授权时的回调地址，换取令牌时需与其一致；为空时使用配置中的回调地址
     * @return 授权的用户
     * @since 1.0.0
     */
    AuthUser getAuthUser(Integer socialType, Integer userType, String code, String state, String redirectUri);

    /**
     * 获取指定用户类型下，已具备授权配置的社交平台类型列表。
     * <p>
     * 启用的社交应用覆盖配置文件中的全局配置，未启用时使用全局配置；只判断配置完整，不请求社交平台校验凭据
     *
     * @param userType 用户类型
     * @return 社交平台的类型列表 {@link SocialTypeEnum}；未开启 JustAuth 时返回空列表
     * @since 1.0.0
     */
    List<Integer> getAvailableSocialTypeList(Integer userType);

    // =================== 微信公众号独有 ===================

    /**
     * 创建微信公众号的 JS SDK 初始化所需的签名。
     *
     * @param userType 用户类型
     * @param url 访问的 URL 地址
     * @return 签名
     * @since 1.0.0
     */
    WxJsapiSignature createWxMpJsapiSignature(Integer userType, String url);

    // =================== 微信小程序独有 ===================

    /**
     * 获取微信小程序的手机信息。
     *
     * @param userType 用户类型
     * @param phoneCode 手机授权码
     * @return 手机信息
     * @since 1.0.0
     */
    WxMaPhoneNumberInfo getWxMaPhoneNumberInfo(Integer userType, String phoneCode);

    /**
     * 获取小程序二维码。
     *
     * @param reqVO 请求信息
     * @return 小程序二维码
     * @since 1.0.0
     */
    byte[] getWxaQrcode(SocialWxQrcodeReqDTO reqVO);

    /**
     * 获取微信小程订阅模板。
     * <p>
     * 缓存的目的：考虑到微信小程序订阅消息选择好模版后几乎不会变动，缓存增加查询效率
     *
     * @param userType 用户类型
     * @return 微信小程订阅模板
     * @since 1.0.0
     */
    List<TemplateInfo> getSubscribeTemplateList(Integer userType);

    /**
     * 发送微信小程序订阅消息。
     *
     * @param reqDTO 请求
     * @param templateId 模版编号
     * @param openId 会员 openId
     * @since 1.0.0
     */
    void sendSubscribeMessage(SocialWxaSubscribeMessageSendReqDTO reqDTO, String templateId, String openId);

    // =================== 客户端管理 ===================

    /**
     * 创建社交客户端。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createSocialClient(@Valid SocialClientSaveReqVO createReqVO);

    /**
     * 更新社交客户端。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateSocialClient(@Valid SocialClientSaveReqVO updateReqVO);

    /**
     * 删除社交客户端。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteSocialClient(Long id);

    /**
     * 批量删除社交客户端。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteSocialClientList(List<Long> ids);

    /**
     * 获取社交客户端。
     *
     * @param id 编号
     * @return 社交客户端
     * @since 1.0.0
     */
    SocialClientDO getSocialClient(Long id);

    /**
     * 获取社交客户端分页。
     *
     * @param pageReqVO 分页查询
     * @return 社交客户端分页
     * @since 1.0.0
     */
    PageResult<SocialClientDO> getSocialClientPage(SocialClientPageReqVO pageReqVO);

}
