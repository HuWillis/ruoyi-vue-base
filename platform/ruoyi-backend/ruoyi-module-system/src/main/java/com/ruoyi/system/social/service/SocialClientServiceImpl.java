package com.ruoyi.system.social.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaSubscribeService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import cn.binarywang.wx.miniapp.config.impl.WxMaRedisBetterConfigImpl;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.cache.CacheUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.social.api.dto.SocialWxQrcodeReqDTO;
import com.ruoyi.system.social.api.dto.SocialWxaSubscribeMessageSendReqDTO;
import com.ruoyi.system.social.model.vo.client.SocialClientPageReqVO;
import com.ruoyi.system.social.model.vo.client.SocialClientSaveReqVO;
import com.ruoyi.system.common.constants.DictTypeConstants;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.system.social.model.entity.SocialClientDO;
import com.ruoyi.system.social.mapper.SocialClientMapper;
import com.ruoyi.system.common.constants.RedisKeyConstants;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import com.ruoyi.system.social.integration.justauth.core.AuthRequestFactory;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaProperties;
import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.xkcoding.justauth.autoconfigure.JustAuthProperties;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.subscribemsg.TemplateInfo;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.redis.RedisTemplateWxRedisOps;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;
import me.zhyd.oauth.cache.AuthStateCache;
import me.zhyd.oauth.config.AuthConfig;
import me.zhyd.oauth.exception.AuthException;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.request.AuthAlipayRequest;
import me.zhyd.oauth.request.AuthRequest;
import me.zhyd.oauth.utils.AuthStateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.convertMap;
import static com.ruoyi.common.util.collection.MapUtils.findAndThen;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 社交应用服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Slf4j
public class SocialClientServiceImpl implements SocialClientService {

    /**
     * 小程序码要打开的小程序版本。
     * <p>
     * 1. release：正式版
     * 2. trial：体验版
     * 3. developer：开发版
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.wxa-code.env-version:release}")
    public String envVersion;
    /**
     * 订阅消息跳转小程序类型。
     * <p>
     * 1. developer：开发版
     * 2. trial：体验版
     * 3. formal：正式版
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.wxa-subscribe-message.miniprogram-state:formal}")
    public String miniprogramState;


    /**
     * 认证请求工厂。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 justauth.enable 配置项，可以关闭 AuthRequestFactory 的功能，所以这里只能不强制注入
    private AuthRequestFactory authRequestFactory;

    /**
     * 微信公众号服务。
     *
     * @since 1.0.0
     */
    @Autowired(required = false)
    private WxMpService wxMpService;
    /**
     * 微信公众号配置。
     *
     * @since 1.0.0
     */
    @Resource
    private WxMpProperties wxMpProperties;
    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate; // WxMpService 需要使用到，所以在 Service 注入了它
    /**
     * 缓存 WxMpService 对象。
     * <p>
     * key：使用微信公众号的 appId + secret 拼接，即 {@link SocialClientDO} 的 clientId 和 clientSecret 属性。
     * 为什么 key 使用这种格式？因为 {@link SocialClientDO} 在管理后台可以变更，通过这个 key 存储它的单例。
     * <p>
     * 为什么要做 WxMpService 缓存？因为 WxMpService 构建成本比较大，所以尽量保证它是单例。
     *
     * @since 1.0.0
     */
    private final LoadingCache<String, WxMpService> wxMpServiceCache = CacheUtils.buildAsyncReloadingCache(
            Duration.ofSeconds(10L),
            new CacheLoader<String, WxMpService>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                @NonNull
                public WxMpService load(@NonNull String key) {
                    String[] keys = key.split(":");
                    return buildWxMpService(keys[0], keys[1]);
                }

            });

    /**
     * 微信小程序服务。
     *
     * @since 1.0.0
     */
    @Autowired(required = false)
    private WxMaService wxMaService;
    /**
     * 微信小程序配置。
     *
     * @since 1.0.0
     */
    @Resource
    private WxMaProperties wxMaProperties;
    /**
     * 缓存 WxMaService 对象。
     * <p>
     * 说明同 {@link #wxMpServiceCache} 变量
     *
     * @since 1.0.0
     */
    private final LoadingCache<String, WxMaService> wxMaServiceCache = CacheUtils.buildAsyncReloadingCache(
            Duration.ofSeconds(10L),
            new CacheLoader<String, WxMaService>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                @NonNull
                public WxMaService load(@NonNull String key) {
                    String[] keys = key.split(":");
                    return buildWxMaService(keys[0], keys[1]);
                }

            });

    /**
     * 第三方应用数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialClientMapper socialClientMapper;

    /** 校验当前租户新选的用户类型。 */
    @Resource
    private DictDataApi dictDataApi;

    /**
     * JustAuth 全局配置；配置类不受 justauth.enabled 控制，始终存在。按请求合并配置时只读取，不修改。
     *
     * @since 1.0.0
     */
    @Resource
    private JustAuthProperties justAuthProperties;
    /**
     * 认证状态缓存。
     *
     * @since 1.0.0
     */
    @Resource
    private AuthStateCache authStateCache;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getAuthorizeUrl(Integer socialType, Integer userType, String redirectUri) {
        // 获得对应的 AuthRequest 实现：构造时即使用本次回调地址，换取令牌时需传入同一个
        AuthRequest authRequest = buildAuthRequest(socialType, userType, redirectUri);
        // 生成跳转地址
        return authRequest.authorize(AuthStateUtils.createState());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AuthUser getAuthUser(Integer socialType, Integer userType, String code, String state, String redirectUri) {
        // 构建请求：网页授权传入发起授权时的回调地址，换取令牌时使用同一个
        AuthRequest authRequest = buildAuthRequest(socialType, userType, redirectUri);
        AuthCallback authCallback = AuthCallback.builder().code(code).auth_code(code).state(state).build();
        // 执行请求
        AuthResponse<?> authResponse = authRequest.login(authCallback);
        // 日志不记录授权码和令牌
        log.info("[getAuthUser][请求社交平台 type({}) state({}) code({}) msg({})]", socialType, state,
                authResponse.getCode(), authResponse.getMsg());
        if (!authResponse.ok()) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, authResponse.getMsg());
        }
        // 部分平台获取用户信息失败时，仍然返回成功，但没有用户标识。例如说，钉钉新版登录缺少权限时，接口返回 403，但 JustAuth 不校验
        AuthUser authUser = (AuthUser) authResponse.getData();
        if (authUser == null || StrUtil.isBlank(authUser.getUuid())) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, "未获取到用户标识");
        }
        return authUser;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Integer> getAvailableSocialTypeList(Integer userType) {
        // 未开启 JustAuth 时，没有可用的社交平台
        if (authRequestFactory == null) {
            return Collections.emptyList();
        }
        // 1. 一次查询该用户类型的社交应用，按社交平台类型分组
        Map<Integer, SocialClientDO> clientMap = convertMap(socialClientMapper.selectListByUserType(userType),
                SocialClientDO::getSocialType);
        // 2. 逐个平台合并有效配置，配置完整时可发起授权
        List<Integer> socialTypes = new ArrayList<>();
        for (SocialTypeEnum socialType : SocialTypeEnum.values()) {
            SocialClientDO client = clientMap.get(socialType.getType());
            AuthConfig authConfig = buildAuthConfig(socialType, client);
            if (isAuthConfigComplete(socialType, authConfig, client)) {
                socialTypes.add(socialType.getType());
            }
        }
        return socialTypes;
    }

    /**
     * 合并社交平台的有效授权配置。
     * <p>
     * 以配置文件中的全局配置为基础并复制一份，不修改共享的全局配置；
     * 社交应用启用时，覆盖 clientId、clientSecret，以及非空的 agentId；未启用时使用全局配置
     *
     * @param socialType 社交平台的类型
     * @param client 该用户类型的社交应用，可为 null
     * @return 授权配置；全局未配置且没有启用的社交应用时返回 null
     * @since 1.0.0
     */
    @VisibleForTesting
    AuthConfig buildAuthConfig(SocialTypeEnum socialType, SocialClientDO client) {
        // 1. 复制全局配置；没有全局配置时，由启用的社交应用单独提供配置
        AuthConfig defaultConfig = justAuthProperties.getType().get(socialType.getSource());
        boolean clientEnabled = client != null && Objects.equals(client.getStatus(), CommonStatusEnum.ENABLE.getStatus());
        if (defaultConfig == null && !clientEnabled) {
            return null;
        }
        AuthConfig authConfig;
        if (defaultConfig == null) {
            authConfig = new AuthConfig();
        } else {
            authConfig = ReflectUtil.newInstance(defaultConfig.getClass());
            BeanUtil.copyProperties(defaultConfig, authConfig);
        }
        // 2. 启用的社交应用覆盖密钥
        if (clientEnabled) {
            authConfig.setClientId(client.getClientId());
            authConfig.setClientSecret(client.getClientSecret());
            if (client.getAgentId() != null) { // 如果有 agentId 则修改 agentId
                authConfig.setAgentId(client.getAgentId());
            }
        }
        return authConfig;
    }

    /**
     * 判断授权配置是否完整，可以用于发起授权；只校验必填项，不请求社交平台。
     *
     * @param socialType 社交平台的类型
     * @param authConfig 合并后的授权配置，可为 null
     * @param client 该用户类型的社交应用，可为 null
     * @return 是否完整
     * @since 1.0.0
     */
    @SuppressWarnings("deprecation")
    private static boolean isAuthConfigComplete(SocialTypeEnum socialType, AuthConfig authConfig,
                                                SocialClientDO client) {
        if (authConfig == null || StrUtil.hasBlank(authConfig.getClientId(), authConfig.getClientSecret())) {
            return false;
        }
        // 企业微信需要 agentId
        if (socialType == SocialTypeEnum.WECHAT_ENTERPRISE) {
            return StrUtil.isNotBlank(authConfig.getAgentId());
        }
        // 支付宝小程序需要公钥：启用的社交应用使用其 publicKey，否则使用全局配置
        if (socialType == SocialTypeEnum.ALIPAY_MINI_PROGRAM) {
            boolean clientEnabled = client != null
                    && Objects.equals(client.getStatus(), CommonStatusEnum.ENABLE.getStatus());
            return StrUtil.isNotBlank(clientEnabled ? client.getPublicKey() : authConfig.getAlipayPublicKey());
        }
        return true;
    }

    /**
     * 构建 AuthRequest 对象，支持多租户配置。
     * <p>
     * 先合并全局配置和启用的社交应用配置，再构造 AuthRequest：构造时即校验凭据和回调地址
     *
     * @param socialType 社交类型
     * @param userType 用户类型
     * @param redirectUri 本次授权的回调地址；为空时使用合并后配置中的回调地址
     * @return AuthRequest 对象
     * @since 1.0.0
     */
    @VisibleForTesting
    AuthRequest buildAuthRequest(Integer socialType, Integer userType, String redirectUri) {
        // 1. 合并全局配置和启用的社交应用配置，配置不完整时不可用
        if (authRequestFactory == null) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, "社交登录未启用");
        }
        SocialTypeEnum socialTypeEnum = SocialTypeEnum.valueOfType(socialType);
        if (socialTypeEnum == null) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, "社交平台未开启");
        }
        SocialClientDO client = socialClientMapper.selectBySocialTypeAndUserType(socialType, userType);
        AuthConfig authConfig = buildAuthConfig(socialTypeEnum, client);
        if (!isAuthConfigComplete(socialTypeEnum, authConfig, client)) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, "社交平台未配置");
        }
        // 2. 设置本次授权的回调地址
        if (redirectUri != null) {
            authConfig.setRedirectUri(redirectUri);
        }
        // 3. 构造 AuthRequest：构造时校验凭据和回调地址，例如回调地址为空或不是 HTTP 地址，按授权失败返回
        try {
            if (SocialTypeEnum.ALIPAY_MINI_PROGRAM == socialTypeEnum && client != null
                    && Objects.equals(client.getStatus(), CommonStatusEnum.ENABLE.getStatus())) {
                // 特殊：如果是支付宝的小程序，多了 publicKey 属性，可见 AuthConfig 里的 alipayPublicKey 字段说明
                return new AuthAlipayRequest(authConfig, client.getPublicKey());
            }
            // 其它平台：复制一份全局配置，只把本次合并后的授权配置放入，再按原有方式构造；不修改共享的全局配置
            JustAuthProperties properties = BeanUtil.copyProperties(justAuthProperties, JustAuthProperties.class);
            properties.setType(Collections.singletonMap(socialTypeEnum.getSource(), authConfig));
            return new AuthRequestFactory(properties, authStateCache).get(socialTypeEnum.getSource());
        } catch (AuthException ex) {
            throw exception(SOCIAL_USER_AUTH_FAILURE, ex.getMessage());
        }
    }

    // =================== 微信公众号独有 ===================

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @SneakyThrows
    public WxJsapiSignature createWxMpJsapiSignature(Integer userType, String url) {
        WxMpService service = getWxMpService(userType);
        return service.createJsapiSignature(url);
    }

    /**
     * 获取 clientId + clientSecret 对应的 WxMpService 对象。
     *
     * @param userType 用户类型
     * @return WxMpService 对象
     * @since 1.0.0
     */
    @VisibleForTesting
    WxMpService getWxMpService(Integer userType) {
        // 第一步，查询 DB 的配置项，获得对应的 WxMpService 对象
        SocialClientDO client = socialClientMapper.selectBySocialTypeAndUserType(
                SocialTypeEnum.WECHAT_MP.getType(), userType);
        if (client != null && Objects.equals(client.getStatus(), CommonStatusEnum.ENABLE.getStatus())) {
            return wxMpServiceCache.getUnchecked(client.getClientId() + ":" + client.getClientSecret());
        }
        // 第二步，不存在 DB 配置项，则使用 application-*.yaml 对应的 WxMpService 对象
        if (wxMpService == null) {
            throw exception(SOCIAL_CLIENT_NOT_EXISTS);
        }
        return wxMpService;
    }

    /**
     * 创建 clientId + clientSecret 对应的 WxMpService 对象。
     *
     * @param clientId 微信公众号 appId
     * @param clientSecret 微信公众号 secret
     * @return WxMpService 对象
     * @since 1.0.0
     */
    public WxMpService buildWxMpService(String clientId, String clientSecret) {
        // 第一步，创建 WxMpRedisConfigImpl 对象
        WxMpRedisConfigImpl configStorage = new WxMpRedisConfigImpl(
                new RedisTemplateWxRedisOps(stringRedisTemplate),
                wxMpProperties.getConfigStorage().getKeyPrefix());
        configStorage.setAppId(clientId);
        configStorage.setSecret(clientSecret);

        // 第二步，创建 WxMpService 对象
        WxMpService service = new WxMpServiceImpl();
        service.setWxMpConfigStorage(configStorage);
        return service;
    }

    // =================== 微信小程序独有 ===================

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public WxMaPhoneNumberInfo getWxMaPhoneNumberInfo(Integer userType, String phoneCode) {
        WxMaService service = getWxMaService(userType);
        try {
            return service.getUserService().getPhoneNumber(phoneCode);
        } catch (WxErrorException e) {
            log.error("[getPhoneNumber][userType({}) phoneCode({}) 获得手机号失败]", userType, phoneCode, e);
            throw exception(SOCIAL_CLIENT_WEIXIN_MINI_APP_PHONE_CODE_ERROR);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public byte[] getWxaQrcode(SocialWxQrcodeReqDTO reqVO) {
        WxMaService service = getWxMaService(UserTypeEnum.MEMBER.getValue());
        try {
            return service.getQrcodeService().createWxaCodeUnlimitBytes(
                    ObjUtil.defaultIfEmpty(reqVO.getScene(), SocialWxQrcodeReqDTO.SCENE),
                    reqVO.getPath(),
                    ObjUtil.defaultIfNull(reqVO.getCheckPath(), SocialWxQrcodeReqDTO.CHECK_PATH),
                    envVersion,
                    ObjUtil.defaultIfNull(reqVO.getWidth(), SocialWxQrcodeReqDTO.WIDTH),
                    ObjUtil.defaultIfNull(reqVO.getAutoColor(), SocialWxQrcodeReqDTO.AUTO_COLOR),
                    null,
                    ObjUtil.defaultIfNull(reqVO.getHyaline(), SocialWxQrcodeReqDTO.HYALINE));
        } catch (WxErrorException e) {
            log.error("[getWxQrcode][reqVO({}) 获得小程序码失败]", reqVO, e);
            throw exception(SOCIAL_CLIENT_WEIXIN_MINI_APP_QRCODE_ERROR);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Cacheable(cacheNames = RedisKeyConstants.WXA_SUBSCRIBE_TEMPLATE, key = "#userType",
            unless = "#result == null")
    public List<TemplateInfo> getSubscribeTemplateList(Integer userType) {
        WxMaService service = getWxMaService(userType);
        try {
            WxMaSubscribeService subscribeService = service.getSubscribeService();
            return subscribeService.getTemplateList();
        } catch (WxErrorException e) {
            log.error("[getSubscribeTemplate][userType({}) 获得小程序订阅消息模版]", userType, e);
            throw exception(SOCIAL_CLIENT_WEIXIN_MINI_APP_SUBSCRIBE_TEMPLATE_ERROR);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void sendSubscribeMessage(SocialWxaSubscribeMessageSendReqDTO reqDTO, String templateId, String openId) {
        WxMaService service = getWxMaService(reqDTO.getUserType());
        try {
            WxMaSubscribeService subscribeService = service.getSubscribeService();
            subscribeService.sendSubscribeMsg(buildMessageSendReqDTO(reqDTO, templateId, openId));
        } catch (WxErrorException e) {
            log.error("[sendSubscribeMessage][reqVO({}) templateId({}) openId({}) 发送小程序订阅消息失败]", reqDTO, templateId, openId, e);
            throw exception(SOCIAL_CLIENT_WEIXIN_MINI_APP_SUBSCRIBE_MESSAGE_ERROR);
        }
    }

    /**
     * 构建发送消息请求参数。
     *
     * @param reqDTO 请求
     * @param templateId 模版编号
     * @param openId 会员 openId
     * @return 微信小程序订阅消息请求参数
     * @since 1.0.0
     */
    private WxMaSubscribeMessage buildMessageSendReqDTO(SocialWxaSubscribeMessageSendReqDTO reqDTO,
                                                        String templateId, String openId) {
        // 设置订阅消息基本参数
        WxMaSubscribeMessage subscribeMessage = new WxMaSubscribeMessage().setLang(WxMaConstants.MiniProgramLang.ZH_CN)
                .setMiniprogramState(miniprogramState).setTemplateId(templateId).setToUser(openId).setPage(reqDTO.getPage());
        // 设置具体消息参数
        Map<String, String> messages = reqDTO.getMessages();
        if (CollUtil.isNotEmpty(messages)) {
            reqDTO.getMessages().keySet().forEach(key -> findAndThen(messages, key, value ->
                    subscribeMessage.addData(new WxMaSubscribeMessage.MsgData(key, value))));
        }
        return subscribeMessage;
    }

    /**
     * 获取 clientId + clientSecret 对应的 WxMpService 对象。
     *
     * @param userType 用户类型
     * @return WxMpService 对象
     * @since 1.0.0
     */
    @VisibleForTesting
    WxMaService getWxMaService(Integer userType) {
        // 第一步，查询 DB 的配置项，获得对应的 WxMaService 对象
        SocialClientDO client = socialClientMapper.selectBySocialTypeAndUserType(
                SocialTypeEnum.WECHAT_MINI_PROGRAM.getType(), userType);
        if (client != null && Objects.equals(client.getStatus(), CommonStatusEnum.ENABLE.getStatus())) {
            return wxMaServiceCache.getUnchecked(client.getClientId() + ":" + client.getClientSecret());
        }
        // 第二步，不存在 DB 配置项，则使用 application-*.yaml 对应的 WxMaService 对象
        if (wxMaService == null) {
            throw exception(SOCIAL_CLIENT_NOT_EXISTS);
        }
        return wxMaService;
    }

    /**
     * 创建 clientId + clientSecret 对应的 WxMaService 对象。
     *
     * @param clientId 微信小程序 appId
     * @param clientSecret 微信小程序 secret
     * @return WxMaService 对象
     * @since 1.0.0
     */
    private WxMaService buildWxMaService(String clientId, String clientSecret) {
        // 第一步，创建 WxMaRedisBetterConfigImpl 对象
        WxMaRedisBetterConfigImpl configStorage = new WxMaRedisBetterConfigImpl(
                new RedisTemplateWxRedisOps(stringRedisTemplate),
                wxMaProperties.getConfigStorage().getKeyPrefix());
        configStorage.setAppid(clientId);
        configStorage.setSecret(clientSecret);

        // 第二步，创建 WxMpService 对象
        WxMaService service = new WxMaServiceImpl();
        service.setWxMaConfig(configStorage);
        return service;
    }

    // =================== 客户端管理 ===================

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createSocialClient(SocialClientSaveReqVO createReqVO) {
        validateUserType(createReqVO.getUserType());
        validateSocialClientUnique(null, createReqVO.getUserType(), createReqVO.getSocialType());

        SocialClientDO client = BeanUtils.toBean(createReqVO, SocialClientDO.class);
        socialClientMapper.insert(client.setSocialClientId(null));
        return client.getSocialClientId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateSocialClient(SocialClientSaveReqVO updateReqVO) {
        SocialClientDO current = validateSocialClientExists(updateReqVO.getId());
        if (!Objects.equals(current.getUserType(), updateReqVO.getUserType())) {
            validateUserType(updateReqVO.getUserType());
        }
        // 校验重复
        validateSocialClientUnique(updateReqVO.getId(), updateReqVO.getUserType(), updateReqVO.getSocialType());

        SocialClientDO updateObj = BeanUtils.toBean(updateReqVO, SocialClientDO.class);
        socialClientMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteSocialClient(Long id) {
        validateSocialClientExists(id);
        socialClientMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteSocialClientList(List<Long> ids) {
        socialClientMapper.deleteByIds(ids);
    }

    /**
     * 校验第三方应用是否存在。
     *
     * @param id 编号
     * @return 当前租户已有的客户端配置
     * @since 1.0.0
     */
    private SocialClientDO validateSocialClientExists(Long id) {
        SocialClientDO current = socialClientMapper.selectById(id);
        if (current == null) {
            throw exception(SOCIAL_CLIENT_NOT_EXISTS);
        }
        return current;
    }

    /** 修改其他配置时允许保留停用的用户类型。 */
    private void validateUserType(Integer userType) {
        dictDataApi.validateDictDataList(DictTypeConstants.USER_TYPE, Collections.singleton(String.valueOf(userType)));
    }

    /**
     * 校验社交应用是否重复，需要保证 userType + socialType 唯一。
     * <p>
     * 原因是，不同端（userType）选择某个社交登录（socialType）时，需要通过 {@link #buildAuthRequest(Integer, Integer, String)} 构建对应的请求
     *
     * @param id 编号
     * @param userType 用户类型
     * @param socialType 社交类型
     * @since 1.0.0
     */
    private void validateSocialClientUnique(Long id, Integer userType, Integer socialType) {
        SocialClientDO client = socialClientMapper.selectBySocialTypeAndUserType(
                socialType, userType);
        if (client == null) {
            return;
        }
        if (id == null // 新增时，说明重复
                || ObjUtil.notEqual(id, client.getSocialClientId())) { // 更新时，如果 id 不一致，说明重复
            throw exception(SOCIAL_CLIENT_UNIQUE);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public SocialClientDO getSocialClient(Long id) {
        return socialClientMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<SocialClientDO> getSocialClientPage(SocialClientPageReqVO pageReqVO) {
        return socialClientMapper.selectPage(pageReqVO);
    }

}
