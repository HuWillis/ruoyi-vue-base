package com.ruoyi.system.social.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.util.ReflectUtil;
import com.google.common.collect.ImmutableList;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataApiImpl;
import com.ruoyi.system.dict.service.DictDataServiceImpl;
import com.ruoyi.system.dict.service.DictTypeServiceImpl;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.social.model.vo.client.SocialClientPageReqVO;
import com.ruoyi.system.social.model.vo.client.SocialClientSaveReqVO;
import com.ruoyi.system.social.model.entity.SocialClientDO;
import com.ruoyi.system.social.mapper.SocialClientMapper;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import com.ruoyi.system.social.integration.justauth.core.AuthRequestFactory;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaProperties;
import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import com.xkcoding.justauth.autoconfigure.JustAuthProperties;
import jakarta.annotation.Resource;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.zhyd.oauth.cache.AuthDefaultStateCache;
import me.zhyd.oauth.cache.AuthStateCache;
import me.zhyd.oauth.config.AuthConfig;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.request.AuthRequest;
import me.zhyd.oauth.request.AuthWechatMiniProgramRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link SocialClientServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({SocialClientServiceImpl.class, SocialClientServiceImplTest.JustAuthTestConfiguration.class,
        DictCatalog.class, DictDataServiceImpl.class, DictTypeServiceImpl.class, DictDataApiImpl.class})
public class SocialClientServiceImplTest extends BaseDbUnitTest {

    /**
     * 授权完成后的回调地址。
     *
     * @since 1.0.0
     */
    private static final String REDIRECT_URI = "https://cms.test:8443/portal/social-login";

    /**
     * 第三方应用服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialClientServiceImpl socialClientService;

    /**
     * 第三方应用数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialClientMapper socialClientMapper;
    /**
     * 第三方登录配置。
     *
     * @since 1.0.0
     */
    @Resource
    private JustAuthProperties justAuthProperties;

    /**
     * 只用于表示已开启 JustAuth；请求由 Service 按本次合并后的配置另行构造。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AuthRequestFactory authRequestFactory;

    /**
     * 模拟微信公众号服务的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private WxMpService wxMpService;
    /**
     * 模拟微信公众号配置的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private WxMpProperties wxMpProperties;
    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 模拟微信小程序服务的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private WxMaService wxMaService;
    /**
     * 模拟微信小程序配置的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private WxMaProperties wxMaProperties;

    /**
     * 记录测试期间构造的配置实例。
     *
     * @since 1.0.0
     */
    private final List<JustAuthProperties> constructedProperties = new ArrayList<>();

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        justAuthProperties.getType().clear();
    }

    /**
     * 验证 getAuthorizeUrl 在 justAuthDisabled 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAuthorizeUrl_justAuthDisabled() {
        Integer socialType = SocialTypeEnum.WECHAT_MP.getType();
        Integer userType = UserTypeEnum.ADMIN.getValue();
        String redirectUri = "https://example.invalid";
        // mock 关闭 JustAuth 后，可选的请求工厂未注入
        ReflectUtil.setFieldValue(socialClientService, "authRequestFactory", null);
        try {
            // 调用、断言
            assertServiceException(() -> socialClientService.getAuthorizeUrl(socialType, userType, redirectUri),
                    SOCIAL_USER_AUTH_FAILURE, "社交登录未启用");
        } finally {
            ReflectUtil.setFieldValue(socialClientService, "authRequestFactory", authRequestFactory);
        }
    }

    /**
     * 核对 getAuthorizeUrl 在 sameRedirectUriForAccessToken 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAuthorizeUrl_sameRedirectUriForAccessToken() {
        // 使用真实的 SDK Request 在本地构造授权地址和换取令牌地址，不请求社交平台，不代表真实平台授权通过
        for (SocialTypeEnum socialType : ImmutableList.of(SocialTypeEnum.QQ, SocialTypeEnum.WEIBO)) {
            // 准备参数：没有全局配置，只有启用的会员社交应用
            Integer userType = UserTypeEnum.MEMBER.getValue();
            insertClient(socialType.getType(), userType, CommonStatusEnum.ENABLE.getStatus());

            String authorizeUrl = socialClientService.getAuthorizeUrl(socialType.getType(), userType, REDIRECT_URI);
            AuthRequest authRequest = socialClientService.buildAuthRequest(socialType.getType(), userType, REDIRECT_URI);
            String accessTokenUrl = ReflectUtil.invoke(authRequest, "accessTokenUrl", "C1");

            // 断言：授权地址和换取令牌地址的 redirect_uri 都是本次回调地址，凭据来自社交应用
            assertEquals(REDIRECT_URI, getQueryParam(authorizeUrl, "redirect_uri"), socialType.name());
            assertEquals(REDIRECT_URI, getQueryParam(accessTokenUrl, "redirect_uri"), socialType.name());
            assertEquals("db-id", getQueryParam(authorizeUrl, "client_id"), socialType.name());
            assertNotNull(getQueryParam(authorizeUrl, "state"), socialType.name());
        }
    }

    /**
     * 验证 getAuthUser 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_success() {
        Integer socialType = SocialTypeEnum.WECHAT_MP.getType();
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        String code = randomString();
        String state = randomString();
        putDefaultConfig("WECHAT_MP");
        // mock 方法（AuthResponse）
        AuthRequest authRequest = mock(AuthRequest.class);
        AuthUser authUser = randomPojo(AuthUser.class);
        when(authRequest.login(argThat(authCallback -> {
            assertEquals(code, authCallback.getCode());
            assertEquals(state, authCallback.getState());
            return true;
        }))).thenReturn(new AuthResponse<>(2000, null, authUser));

        try (MockedConstruction<AuthRequestFactory> ignored = mockAuthRequest(authRequest)) {
            AuthUser result = socialClientService.getAuthUser(socialType, userType, code, state, null);
            assertSame(authUser, result);
        }
    }

    /**
     * 验证 getAuthUser 失败时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_fail() {
        Integer socialType = SocialTypeEnum.WECHAT_MP.getType();
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        putDefaultConfig("WECHAT_MP");
        // mock 方法（AuthResponse）
        AuthRequest authRequest = mock(AuthRequest.class);
        when(authRequest.login(any())).thenReturn(new AuthResponse<>(0, "模拟失败", null));

        try (MockedConstruction<AuthRequestFactory> ignored = mockAuthRequest(authRequest)) {
            // 调用并断言
            assertServiceException(
                    () -> socialClientService.getAuthUser(socialType, userType, randomString(), randomString(), null),
                    SOCIAL_USER_AUTH_FAILURE, "模拟失败");
        }
    }

    /**
     * 验证 getAuthUser 在 uuidBlank 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_uuidBlank() {
        Integer socialType = SocialTypeEnum.DINGTALK.getType();
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        putDefaultConfig("DINGTALK_V2");
        for (String uuid : new String[]{null, " "}) {
            // mock 方法（AuthResponse）：获取用户信息失败时，JustAuth 仍然返回成功，但 uuid 为空
            AuthRequest authRequest = mock(AuthRequest.class);
            when(authRequest.login(any())).thenReturn(new AuthResponse<>(2000, null,
                    randomPojo(AuthUser.class, o -> o.setUuid(uuid))));

            try (MockedConstruction<AuthRequestFactory> ignored = mockAuthRequest(authRequest)) {
                // 调用并断言
                assertServiceException(
                        () -> socialClientService.getAuthUser(socialType, userType, randomString(), randomString(), null),
                        SOCIAL_USER_AUTH_FAILURE, "未获取到用户标识");
            }
        }
    }

    /**
     * 核对 getAuthUser 在 redirectUri 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAuthUser_redirectUri() {
        // 准备参数：微博只有启用的社交应用，换取令牌时传入发起授权时的回调地址
        Integer socialType = SocialTypeEnum.WEIBO.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        insertClient(socialType, userType, CommonStatusEnum.ENABLE.getStatus());
        AuthRequest authRequest = mock(AuthRequest.class);
        AuthUser authUser = randomPojo(AuthUser.class);
        when(authRequest.login(any())).thenReturn(new AuthResponse<>(2000, null, authUser));

        try (MockedConstruction<AuthRequestFactory> ignored = mockAuthRequest(authRequest)) {
            AuthUser result = socialClientService.getAuthUser(socialType, userType, "C1", "S1", REDIRECT_URI);
            // 断言：按本次合并后的配置构造，回调地址为传入的值
            assertSame(authUser, result);
            AuthConfig config = constructedProperties.get(0).getType().get("WEIBO");
            assertEquals("db-id", config.getClientId());
            assertEquals(REDIRECT_URI, config.getRedirectUri());
        }
    }

    /**
     * 核对 buildAuthRequest 在 globalConfig 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_globalConfig() {
        // 准备参数：QQ 只有全局配置，没有社交应用
        Integer socialType = SocialTypeEnum.QQ.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        AuthConfig defaultConfig = putDefaultConfig("QQ");

        // 调用：未传回调地址时使用全局回调地址；传入时使用本次回调地址
        String globalUrl = socialClientService.buildAuthRequest(socialType, userType, null).authorize("S1");
        String requestUrl = socialClientService.buildAuthRequest(socialType, userType, REDIRECT_URI).authorize("S2");

        // 断言：使用全局凭据，不修改共享的全局配置
        assertEquals("global-id", getQueryParam(globalUrl, "client_id"));
        assertEquals("https://global.test/callback", getQueryParam(globalUrl, "redirect_uri"));
        assertEquals(REDIRECT_URI, getQueryParam(requestUrl, "redirect_uri"));
        assertEquals("https://global.test/callback", defaultConfig.getRedirectUri());
        assertSame(defaultConfig, justAuthProperties.getType().get("QQ"));
        assertEquals(1, justAuthProperties.getType().size());
    }

    /**
     * 核对 buildAuthRequest 在 clientDisable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_clientDisable() {
        // 准备参数：社交应用未启用，回落全局配置
        Integer socialType = SocialTypeEnum.QQ.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        putDefaultConfig("QQ");
        insertClient(socialType, userType, CommonStatusEnum.DISABLE.getStatus());

        String url = socialClientService.buildAuthRequest(socialType, userType, REDIRECT_URI).authorize("S1");
        assertEquals("global-id", getQueryParam(url, "client_id"));
    }

    /**
     * 验证 buildAuthRequest 在 clientEnable 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_clientEnable() {
        // 准备参数：启用的社交应用覆盖全局配置的密钥
        Integer socialType = SocialTypeEnum.QQ.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        AuthConfig defaultConfig = putDefaultConfig("QQ");
        insertClient(socialType, userType, CommonStatusEnum.ENABLE.getStatus());

        String url = socialClientService.buildAuthRequest(socialType, userType, REDIRECT_URI).authorize("S1");
        // 断言：覆盖副本，不修改共享的全局配置
        assertEquals("db-id", getQueryParam(url, "client_id"));
        assertEquals("global-id", defaultConfig.getClientId());
        assertEquals("global-secret", defaultConfig.getClientSecret());
        assertNull(defaultConfig.getAgentId());
    }

    /**
     * 验证 buildAuthRequest 在 miniProgram 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_miniProgram() {
        // 准备参数：微信小程序没有回调地址
        Integer socialType = SocialTypeEnum.WECHAT_MINI_PROGRAM.getType();
        AuthConfig defaultConfig = AuthConfig.builder().clientId("wx-id").clientSecret("wx-secret").build();
        justAuthProperties.getType().put("WECHAT_MINI_PROGRAM", defaultConfig);

        AuthRequest authRequest = socialClientService.buildAuthRequest(socialType, UserTypeEnum.MEMBER.getValue(), null);
        // 断言：仍按小程序构造；不校验回调地址的设置只作用于本次副本
        assertInstanceOf(AuthWechatMiniProgramRequest.class, authRequest);
        assertFalse(defaultConfig.isIgnoreCheckRedirectUri());
    }

    /**
     * 验证 buildAuthRequest 在 notConfigured 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_notConfigured() {
        // 准备参数：没有全局配置，社交应用未启用
        Integer socialType = SocialTypeEnum.WEIBO.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        insertClient(socialType, userType, CommonStatusEnum.DISABLE.getStatus());

        // 调用并断言：业务错误，不构造 AuthRequest
        assertServiceException(() -> socialClientService.buildAuthRequest(socialType, userType, null),
                SOCIAL_USER_AUTH_FAILURE, "社交平台未配置");
    }

    /**
     * 核对 getAuthorizeUrl 在 illegalRedirectUri 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildAuthRequest_illegalRedirectUri() {
        // 使用真实的 SDK Request 在本地构造，不请求社交平台
        // 准备参数：QQ 只有启用的会员社交应用
        Integer userType = UserTypeEnum.MEMBER.getValue();
        Integer qq = SocialTypeEnum.QQ.getType();
        insertClient(qq, userType, CommonStatusEnum.ENABLE.getStatus());

        // 调用并断言：回调地址为空或不是 HTTP 地址时，SDK 构造失败按授权失败返回，不作为系统异常
        for (String redirectUri : ImmutableList.of("", "javascript:alert(1)")) {
            assertAuthFailure(() -> socialClientService.getAuthorizeUrl(qq, userType, redirectUri));
            assertAuthFailure(() -> socialClientService.getAuthUser(qq, userType, "C1", "S1", redirectUri));
        }
        // 调用并断言：正常回调地址不受影响
        assertEquals(REDIRECT_URI, getQueryParam(socialClientService.getAuthorizeUrl(qq, userType, REDIRECT_URI),
                "redirect_uri"));
    }

    /**
     * 核对认证失败。
     *
     * @param runnable 待执行任务
     * @since 1.0.0
     */
    private static void assertAuthFailure(Runnable runnable) {
        ServiceException exception = assertThrows(ServiceException.class, runnable::run);
        assertEquals(SOCIAL_USER_AUTH_FAILURE.getCode(), exception.getCode());
    }

    /**
     * 验证 getAvailableSocialTypeList 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testJustAuthDisabled() {
        // 准备参数：未开启 JustAuth 时没有 AuthRequestFactory
        Object factory = ReflectUtil.getFieldValue(socialClientService, "authRequestFactory");
        ReflectUtil.setFieldValue(socialClientService, "authRequestFactory", null);
        try {
            // 调用并断言
            assertTrue(socialClientService.getAvailableSocialTypeList(UserTypeEnum.MEMBER.getValue()).isEmpty());
            assertServiceException(() -> socialClientService.buildAuthRequest(SocialTypeEnum.QQ.getType(),
                    UserTypeEnum.MEMBER.getValue(), null), SOCIAL_USER_AUTH_FAILURE, "社交登录未启用");
        } finally {
            ReflectUtil.setFieldValue(socialClientService, "authRequestFactory", factory);
        }
    }

    /**
     * 核对 getAvailableSocialTypeList 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAvailableSocialTypeList() {
        Integer userType = UserTypeEnum.MEMBER.getValue();
        // 公众号：全局配置完整
        putDefaultConfig("WECHAT_MP");
        // 企业微信：全局配置缺少 agentId
        putDefaultConfig("WECHAT_ENTERPRISE");
        // QQ：只有启用的社交应用
        insertClient(SocialTypeEnum.QQ.getType(), userType, CommonStatusEnum.ENABLE.getStatus());
        // 微博：社交应用未启用，且没有全局配置
        insertClient(SocialTypeEnum.WEIBO.getType(), userType, CommonStatusEnum.DISABLE.getStatus());
        // 开放平台：只为管理员启用
        insertClient(SocialTypeEnum.WECHAT_OPEN.getType(), UserTypeEnum.ADMIN.getValue(), CommonStatusEnum.ENABLE.getStatus());
        // 支付宝小程序：启用的社交应用缺少公钥
        socialClientMapper.insert(insertClient(SocialTypeEnum.ALIPAY_MINI_PROGRAM.getType(), userType,
                CommonStatusEnum.ENABLE.getStatus(), false));

        List<Integer> socialTypes = socialClientService.getAvailableSocialTypeList(userType);
        // 断言：按平台定义顺序返回配置完整的平台
        assertEquals(ImmutableList.of(SocialTypeEnum.WECHAT_MP.getType(), SocialTypeEnum.QQ.getType()), socialTypes);
        verify(authRequestFactory, never()).get(anyString());
    }

    /**
     * 保存默认配置。
     *
     * @param source 源数据
     * @return 第三方认证客户端的配置
     * @since 1.0.0
     */
    private AuthConfig putDefaultConfig(String source) {
        AuthConfig config = AuthConfig.builder().clientId("global-id").clientSecret("global-secret")
                .redirectUri("https://global.test/callback").build();
        justAuthProperties.getType().put(source, config);
        return config;
    }

    /**
     * 拦截 Service 按本次配置构造的 AuthRequestFactory，返回指定的 AuthRequest，并记录构造时传入的配置。
     *
     * @param authRequest 认证请求
     * @return 按当前测试场景配置的 MockedConstruction 模拟对象
     * @since 1.0.0
     */
    private MockedConstruction<AuthRequestFactory> mockAuthRequest(AuthRequest authRequest) {
        constructedProperties.clear();
        return mockConstruction(AuthRequestFactory.class, (factory, context) -> {
            constructedProperties.add((JustAuthProperties) context.arguments().get(0));
            when(factory.get(anyString())).thenReturn(authRequest);
        });
    }

    /**
     * 获取查询参数。
     *
     * @param url 访问地址
     * @param name 名称
     * @return 查询参数
     * @since 1.0.0
     */
    private static String getQueryParam(String url, String name) {
        CharSequence value = UrlBuilder.of(url, StandardCharsets.UTF_8).getQuery().get(name);
        return value == null ? null : value.toString();
    }

    /**
     * 写入测试用的客户端记录。
     *
     * @param socialType 社交平台的类型
     * @param userType 用户类型
     * @param status 状态
     * @since 1.0.0
     */
    private void insertClient(Integer socialType, Integer userType, Integer status) {
        socialClientMapper.insert(insertClient(socialType, userType, status, true));
    }

    /**
     * 写入测试用的客户端记录。
     *
     * @param socialType 社交平台的类型
     * @param userType 用户类型
     * @param status 状态
     * @param publicKey publicKey 公钥
     * @return 社交客户端持久化对象
     * @since 1.0.0
     */
    private static SocialClientDO insertClient(Integer socialType, Integer userType, Integer status, boolean publicKey) {
        return randomPojo(SocialClientDO.class, o -> o.setSocialClientId(null).setSocialType(socialType).setUserType(userType)
                .setStatus(status).setClientId("db-id").setClientSecret("db-secret").setAgentId("1001")
                .setPublicKey(publicKey ? "db-public-key" : ""));
    }

    // =================== 微信公众号独有 ===================

    /**
     * 验证 createWxMpJsapiSignature 的处理行为。
     *
     * @throws WxErrorException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateWxMpJsapiSignature() throws WxErrorException {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        String url = randomString();
        WxJsapiSignature signature = randomPojo(WxJsapiSignature.class);
        when(wxMpService.createJsapiSignature(eq(url))).thenReturn(signature);

        WxJsapiSignature result = socialClientService.createWxMpJsapiSignature(userType, url);
        assertSame(signature, result);
    }

    /**
     * 验证 getWxMpService 在 clientNull 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMpService_clientNull() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();

        WxMpService result = socialClientService.getWxMpService(userType);
        assertSame(wxMpService, result);
    }

    /**
     * 验证 getWxMpService 在 clientDisable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMpService_clientDisable() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        SocialClientDO client = randomPojo(SocialClientDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())
                .setUserType(userType).setSocialType(SocialTypeEnum.WECHAT_MP.getType()));
        socialClientMapper.insert(client);

        WxMpService result = socialClientService.getWxMpService(userType);
        assertSame(wxMpService, result);
    }

    /**
     * 核对 getWxMpService 在 clientEnable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMpService_clientEnable() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        SocialClientDO client = randomPojo(SocialClientDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setUserType(userType).setSocialType(SocialTypeEnum.WECHAT_MP.getType()));
        socialClientMapper.insert(client);
        WxMpProperties.ConfigStorage configStorage = mock(WxMpProperties.ConfigStorage.class);
        when(wxMpProperties.getConfigStorage()).thenReturn(configStorage);

        WxMpService result = socialClientService.getWxMpService(userType);
        assertNotSame(wxMpService, result);
        assertEquals(client.getClientId(), result.getWxMpConfigStorage().getAppId());
        assertEquals(client.getClientSecret(), result.getWxMpConfigStorage().getSecret());
    }

    // =================== 微信小程序独有 ===================

    /**
     * 验证 getWxMaPhoneNumberInfo 正常输入时的处理结果。
     *
     * @throws WxErrorException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetWxMaPhoneNumberInfo_success() throws WxErrorException {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        String phoneCode = randomString();
        WxMaUserService userService = mock(WxMaUserService.class);
        when(wxMaService.getUserService()).thenReturn(userService);
        WxMaPhoneNumberInfo phoneNumber = randomPojo(WxMaPhoneNumberInfo.class);
        when(userService.getPhoneNumber(eq(phoneCode))).thenReturn(phoneNumber);

        WxMaPhoneNumberInfo result = socialClientService.getWxMaPhoneNumberInfo(userType, phoneCode);
        assertSame(phoneNumber, result);
    }

    /**
     * 验证 getWxMaPhoneNumberInfo 在 exception 场景下的处理行为。
     *
     * @throws WxErrorException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetWxMaPhoneNumberInfo_exception() throws WxErrorException {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        String phoneCode = randomString();
        WxMaUserService userService = mock(WxMaUserService.class);
        when(wxMaService.getUserService()).thenReturn(userService);
        WxErrorException wxErrorException = new WxErrorException(new NullPointerException());
        when(userService.getPhoneNumber(eq(phoneCode))).thenThrow(wxErrorException);

        // 调用并断言异常
        assertServiceException(() -> socialClientService.getWxMaPhoneNumberInfo(userType, phoneCode),
                SOCIAL_CLIENT_WEIXIN_MINI_APP_PHONE_CODE_ERROR);
    }

    /**
     * 验证 getWxMaService 在 clientNull 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMaService_clientNull() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();

        WxMaService result = socialClientService.getWxMaService(userType);
        assertSame(wxMaService, result);
    }

    /**
     * 验证 getWxMaService 在 clientDisable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMaService_clientDisable() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        SocialClientDO client = randomPojo(SocialClientDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())
                .setUserType(userType).setSocialType(SocialTypeEnum.WECHAT_MINI_PROGRAM.getType()));
        socialClientMapper.insert(client);

        WxMaService result = socialClientService.getWxMaService(userType);
        assertSame(wxMaService, result);
    }

    /**
     * 核对 getWxMaService 在 clientEnable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetWxMaService_clientEnable() {
        Integer userType = randomPojo(UserTypeEnum.class).getValue();
        SocialClientDO client = randomPojo(SocialClientDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setUserType(userType).setSocialType(SocialTypeEnum.WECHAT_MINI_PROGRAM.getType()));
        socialClientMapper.insert(client);
        WxMaProperties.ConfigStorage configStorage = mock(WxMaProperties.ConfigStorage.class);
        when(wxMaProperties.getConfigStorage()).thenReturn(configStorage);

        WxMaService result = socialClientService.getWxMaService(userType);
        assertNotSame(wxMaService, result);
        assertEquals(client.getClientId(), result.getWxMaConfig().getAppid());
        assertEquals(client.getClientSecret(), result.getWxMaConfig().getSecret());
    }

    // =================== 客户端管理 ===================

    /**
     * 验证 createSocialClient 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateSocialClient_success() {
        SocialClientSaveReqVO reqVO = randomPojo(SocialClientSaveReqVO.class,
                o -> o.setSocialType(randomEle(SocialTypeEnum.values()).getType())
                        .setUserType(UserTypeEnum.ADMIN.getValue())
                        .setStatus(randomCommonStatus()))
                .setId(null); // 防止 id 被赋值

        Long socialClientId = socialClientService.createSocialClient(reqVO);
        assertNotNull(socialClientId);
        SocialClientDO socialClient = socialClientMapper.selectById(socialClientId);
        assertPojoEquals(reqVO, socialClient, "id");
    }

    /**
     * 验证 updateSocialClient 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSocialClient_success() {
        SocialClientDO dbSocialClient = randomPojo(SocialClientDO.class);
        socialClientMapper.insert(dbSocialClient);// @Sql: 先插入出一条存在的数据
        SocialClientSaveReqVO reqVO = randomPojo(SocialClientSaveReqVO.class, o -> {
            o.setId(dbSocialClient.getSocialClientId()); // 设置更新的 ID
            o.setSocialType(randomEle(SocialTypeEnum.values()).getType())
                    .setUserType(UserTypeEnum.ADMIN.getValue())
                    .setStatus(randomCommonStatus());
        });

        socialClientService.updateSocialClient(reqVO);
        SocialClientDO socialClient = socialClientMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, socialClient);
    }

    /**
     * 验证 updateSocialClient 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSocialClient_notExists() {
        SocialClientSaveReqVO reqVO = randomPojo(SocialClientSaveReqVO.class);

        assertServiceException(() -> socialClientService.updateSocialClient(reqVO), SOCIAL_CLIENT_NOT_EXISTS);
    }

    /**
     * 验证 deleteSocialClient 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSocialClient_success() {
        SocialClientDO dbSocialClient = randomPojo(SocialClientDO.class);
        socialClientMapper.insert(dbSocialClient);// @Sql: 先插入出一条存在的数据
        Long id = dbSocialClient.getSocialClientId();

        socialClientService.deleteSocialClient(id);
        assertNull(socialClientMapper.selectById(id));
    }

    /**
     * 验证 deleteSocialClient 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSocialClient_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> socialClientService.deleteSocialClient(id), SOCIAL_CLIENT_NOT_EXISTS);
    }

    /**
     * 逐项核对 getSocialClient 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialClient() {
        SocialClientDO dbSocialClient = randomPojo(SocialClientDO.class);
        socialClientMapper.insert(dbSocialClient);// @Sql: 先插入出一条存在的数据
        Long id = dbSocialClient.getSocialClientId();

        SocialClientDO socialClient = socialClientService.getSocialClient(id);
        // 校验数据正确
        assertPojoEquals(dbSocialClient, socialClient);
    }

    /**
     * 逐项核对 getSocialClientPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialClientPage() {
        SocialClientDO dbSocialClient = randomPojo(SocialClientDO.class, o -> { // 等会查询到
            o.setName("芋头");
            o.setSocialType(SocialTypeEnum.GITEE.getType());
            o.setUserType(UserTypeEnum.ADMIN.getValue());
            o.setClientId("ruoyi");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        socialClientMapper.insert(dbSocialClient);
        // 测试 name 不匹配
        socialClientMapper.insert(cloneIgnoreId(dbSocialClient, o -> o.setName(randomString())));
        // 测试 socialType 不匹配
        socialClientMapper.insert(cloneIgnoreId(dbSocialClient, o -> o.setSocialType(SocialTypeEnum.DINGTALK.getType())));
        // 测试 userType 不匹配
        socialClientMapper.insert(cloneIgnoreId(dbSocialClient, o -> o.setUserType(UserTypeEnum.MEMBER.getValue())));
        // 测试 clientId 不匹配
        socialClientMapper.insert(cloneIgnoreId(dbSocialClient, o -> o.setClientId("dao")));
        // 测试 status 不匹配
        socialClientMapper.insert(cloneIgnoreId(dbSocialClient, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        SocialClientPageReqVO reqVO = new SocialClientPageReqVO();
        reqVO.setName("芋");
        reqVO.setSocialType(SocialTypeEnum.GITEE.getType());
        reqVO.setUserType(UserTypeEnum.ADMIN.getValue());
        reqVO.setClientId("ru");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        PageResult<SocialClientDO> pageResult = socialClientService.getSocialClientPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbSocialClient, pageResult.getList().get(0));
    }


    /**
     * 验证 unconfiguredWechatClientsFailExplicitly 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUnconfiguredWechatClientsFailExplicitly() {
        SocialClientServiceImpl unconfigured = new SocialClientServiceImpl();
        ReflectUtil.setFieldValue(unconfigured, "socialClientMapper", socialClientMapper);
        assertServiceException(() -> unconfigured.getWxMpService(UserTypeEnum.ADMIN.getValue()),
                SOCIAL_CLIENT_NOT_EXISTS);
        assertServiceException(() -> unconfigured.getWxMaService(UserTypeEnum.ADMIN.getValue()),
                SOCIAL_CLIENT_NOT_EXISTS);
    }

    /**
     * 供 SocialClientServiceImplTest 验证Just认证配置行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    public static class JustAuthTestConfiguration {

        /**
         * 注册第三方登录配置属性。
         *
         * @return 交由 Spring 管理的 JustAuthProperties 实例
         * @since 1.0.0
         */
        @Bean
        public JustAuthProperties justAuthProperties() {
            JustAuthProperties properties = new JustAuthProperties();
            properties.setType(new HashMap<>());
            return properties;
        }

        /**
         * 暂存第三方授权请求的状态值。
         *
         * @return 交由 Spring 管理的 AuthStateCache 实例
         * @since 1.0.0
         */
        @Bean
        public AuthStateCache authStateCache() {
            return AuthDefaultStateCache.INSTANCE;
        }

    }

    /** 会员类型只供旧客户端保留，不能创建或切换到停用类型。 */
    @Test
    void validateOnlyChangedClientType() {
        Integer member = UserTypeEnum.MEMBER.getValue();
        SocialClientSaveReqVO row = randomPojo(SocialClientSaveReqVO.class).setId(null)
                .setUserType(member).setSocialType(SocialTypeEnum.GITEE.getType()).setStatus(0);
        assertServiceException(() -> socialClientService.createSocialClient(row), DICT_DATA_NOT_ENABLE, "会员");
        Long id = socialClientService.createSocialClient(row.setUserType(UserTypeEnum.ADMIN.getValue()));
        row.setId(id).setUserType(member);
        assertServiceException(() -> socialClientService.updateSocialClient(row), DICT_DATA_NOT_ENABLE, "会员");
        SocialClientDO old = socialClientMapper.selectById(id);
        assertEquals(UserTypeEnum.ADMIN.getValue(), old.getUserType());
        socialClientMapper.updateById(old.setUserType(member));
        socialClientService.updateSocialClient(row.setName("历史配置"));
        assertEquals("历史配置", socialClientMapper.selectById(id).getName());
    }
}
