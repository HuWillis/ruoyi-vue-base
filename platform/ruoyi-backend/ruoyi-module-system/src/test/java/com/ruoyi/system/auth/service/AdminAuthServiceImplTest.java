package com.ruoyi.system.auth.service;

import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ReflectUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.sms.api.SmsCodeApi;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserRespDTO;
import com.ruoyi.system.auth.model.vo.AuthLoginRespVO;
import com.ruoyi.system.auth.model.vo.AuthSmsLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthSocialLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthRegisterReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollReqVO;
import com.ruoyi.system.auth.model.vo.AuthSmsSendReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollRespVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.auth.model.enums.AuthQrcodeStatusEnum;
import com.ruoyi.system.logger.model.enums.LoginLogTypeEnum;
import com.ruoyi.system.logger.model.enums.LoginResultEnum;
import com.ruoyi.system.oauth2.model.enums.OAuth2ClientConstants;
import com.ruoyi.system.sms.model.enums.SmsSceneEnum;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import com.ruoyi.system.logger.service.LoginLogService;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import com.ruoyi.system.social.service.SocialUserService;
import com.ruoyi.system.user.service.AdminUserService;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.service.CaptchaService;
import jakarta.annotation.Resource;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 AdminAuthServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(AdminAuthServiceImpl.class)
public class AdminAuthServiceImplTest extends BaseDbUnitTest {

    /**
     * 认证服务。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminAuthServiceImpl authService;

    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminUserService userService;
    /**
     * 模拟管理后台扫码登录二维码服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminAuthQrcodeService authQrcodeService;
    /**
     * 模拟验证码服务的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private CaptchaService captchaService;
    /**
     * 模拟登录日志服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private LoginLogService loginLogService;
    /**
     * 模拟第三方用户服务的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SocialUserService socialUserService;
    /**
     * 模拟短信验证码跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SmsCodeApi smsCodeApi;
    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private OAuth2TokenService oauth2TokenService;
    /**
     * 校验器。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private Validator validator;

    private ValidatorFactory validatorFactory;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        authService.setCaptchaEnable(true);
        // 注入一个 Validator 对象
        validatorFactory = Validation.buildDefaultValidatorFactory();
        ReflectUtil.setFieldValue(authService, "validator", validatorFactory.getValidator());
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
        if (validatorFactory != null) {
            ReflectUtil.setFieldValue(authService, "validator", validator);
            validatorFactory.close();
        }
    }

    /**
     * 验证 authenticate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthenticate_success() {
        String username = randomString();
        String password = randomString();
        // mock user 数据
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUsername(username)
                .setPassword(password).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.getUserByUsername(eq(username))).thenReturn(user);
        // mock password 匹配
        when(userService.isPasswordMatch(eq(password), eq(user.getPassword()))).thenReturn(true);

        AdminUserDO loginUser = authService.authenticate(username, password);
        assertPojoEquals(user, loginUser);
    }

    /**
     * 核对 authenticate 在 userNotFound 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthenticate_userNotFound() {
        String username = randomString();
        String password = randomString();

        assertServiceException(() -> authService.authenticate(username, password),
                AUTH_LOGIN_BAD_CREDENTIALS);
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_USERNAME.getType())
                        && o.getResult().equals(LoginResultEnum.BAD_CREDENTIALS.getResult())
                        && o.getUserId() == null)
        );
    }

    /**
     * 核对 authenticate 在 badCredentials 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthenticate_badCredentials() {
        String username = randomString();
        String password = randomString();
        // mock user 数据
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUsername(username)
                .setPassword(password).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.getUserByUsername(eq(username))).thenReturn(user);

        assertServiceException(() -> authService.authenticate(username, password),
                AUTH_LOGIN_BAD_CREDENTIALS);
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_USERNAME.getType())
                        && o.getResult().equals(LoginResultEnum.BAD_CREDENTIALS.getResult())
                        && o.getUserId().equals(user.getUserId()))
        );
    }

    /**
     * 核对 authenticate 在 userDisabled 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthenticate_userDisabled() {
        String username = randomString();
        String password = randomString();
        // mock user 数据
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUsername(username)
                .setPassword(password).setStatus(CommonStatusEnum.DISABLE.getStatus()));
        when(userService.getUserByUsername(eq(username))).thenReturn(user);
        // mock password 匹配
        when(userService.isPasswordMatch(eq(password), eq(user.getPassword()))).thenReturn(true);

        assertServiceException(() -> authService.authenticate(username, password),
                AUTH_LOGIN_USER_DISABLED);
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_USERNAME.getType())
                        && o.getResult().equals(LoginResultEnum.USER_DISABLED.getResult())
                        && o.getUserId().equals(user.getUserId()))
        );
    }

    /**
     * 验证 login 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testLogin_success() {
        AuthLoginReqVO reqVO = randomPojo(AuthLoginReqVO.class, o ->
                o.setUsername("test_username").setPassword("test_password")
                        .setSocialType(randomEle(SocialTypeEnum.values()).getType()));

        // mock 验证码正确
        authService.setCaptchaEnable(false);
        // mock user 数据
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUserId(1L).setUsername("test_username")
                .setPassword("test_password").setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.getUserByUsername(eq("test_username"))).thenReturn(user);
        // mock password 匹配
        when(userService.isPasswordMatch(eq("test_password"), eq(user.getPassword()))).thenReturn(true);
        // mock 缓存登录用户到 Redis
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L)
                .setUserType(UserTypeEnum.ADMIN.getValue()));
        when(oauth2TokenService.createAccessToken(eq(1L), eq(UserTypeEnum.ADMIN.getValue()), eq("default"), isNull()))
                .thenReturn(accessTokenDO);

        AuthLoginRespVO loginRespVO = authService.login(reqVO);
        assertPojoEquals(accessTokenDO, loginRespVO);
        // 校验调用参数
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_USERNAME.getType())
                        && o.getResult().equals(LoginResultEnum.SUCCESS.getResult())
                        && o.getUserId().equals(user.getUserId()))
        );
        verify(socialUserService).bindSocialUser(eq(new SocialUserBindReqDTO(
                user.getUserId(), UserTypeEnum.ADMIN.getValue(),
                reqVO.getSocialType(), reqVO.getSocialCode(), reqVO.getSocialState(), null)));
    }

    /**
     * 核对 sendSmsCode 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSmsCode() {
        String mobile = randomString();
        Integer scene = SmsSceneEnum.ADMIN_MEMBER_LOGIN.getScene();
        AuthSmsSendReqVO reqVO = new AuthSmsSendReqVO(mobile, scene);
        // mock 方法（用户信息）
        AdminUserDO user = randomPojo(AdminUserDO.class);
        when(userService.getUserByMobile(eq(mobile))).thenReturn(user);

        authService.sendSmsCode(reqVO);
        verify(smsCodeApi).sendSmsCode(argThat(sendReqDTO -> {
            assertEquals(mobile, sendReqDTO.getMobile());
            assertEquals(scene, sendReqDTO.getScene());
            return true;
        }));
    }

    /**
     * 验证 smsLogin 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSmsLogin_success() {
        String mobile = randomString();
        String code = randomString();
        AuthSmsLoginReqVO reqVO = new AuthSmsLoginReqVO(mobile, code);
        // mock 方法（验证码）
        doNothing().when(smsCodeApi).useSmsCode((argThat(smsCodeUseReqDTO -> {
            assertEquals(mobile, smsCodeUseReqDTO.getMobile());
            assertEquals(code, smsCodeUseReqDTO.getCode());
            assertEquals(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getScene(), smsCodeUseReqDTO.getScene());
            return true;
        })));
        // mock 方法（用户信息）
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUserId(1L)
                .setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.getUserByMobile(eq(mobile))).thenReturn(user);
        // mock 缓存登录用户到 Redis
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L)
                .setUserType(UserTypeEnum.ADMIN.getValue()));
        when(oauth2TokenService.createAccessToken(eq(1L), eq(UserTypeEnum.ADMIN.getValue()), eq("default"), isNull()))
                .thenReturn(accessTokenDO);

        AuthLoginRespVO loginRespVO = authService.smsLogin(reqVO);
        assertPojoEquals(accessTokenDO, loginRespVO);
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_MOBILE.getType())
                        && o.getResult().equals(LoginResultEnum.SUCCESS.getResult())
                        && o.getUserId().equals(user.getUserId()))
        );
    }

    /**
     * 验证 socialLogin 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSocialLogin_success() {
        AuthSocialLoginReqVO reqVO = randomPojo(AuthSocialLoginReqVO.class);
        // mock 方法（绑定的用户编号）
        Long userId = 1L;
        when(socialUserService.getSocialUserByCode(eq(UserTypeEnum.ADMIN.getValue()), eq(reqVO.getType()),
                eq(reqVO.getCode()), eq(reqVO.getState()), isNull())).thenReturn(new SocialUserRespDTO(randomString(), randomString(), randomString(), userId));
        // mock（用户）
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUserId(userId)
                .setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.getUser(eq(userId))).thenReturn(user);
        // mock 缓存登录用户到 Redis
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L)
                .setUserType(UserTypeEnum.ADMIN.getValue()));
        when(oauth2TokenService.createAccessToken(eq(1L), eq(UserTypeEnum.ADMIN.getValue()), eq("default"), isNull()))
                .thenReturn(accessTokenDO);

        AuthLoginRespVO loginRespVO = authService.socialLogin(reqVO);
        assertPojoEquals(accessTokenDO, loginRespVO);
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_SOCIAL.getType())
                        && o.getResult().equals(LoginResultEnum.SUCCESS.getResult())
                        && o.getUserId().equals(user.getUserId()))
        );
    }

    /**
     * 核对 smsLogin 在 userDisabled 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSmsLogin_userDisabled() {
        AuthSmsLoginReqVO reqVO = new AuthSmsLoginReqVO(randomString(), randomString());
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        when(userService.getUserByMobile(eq(reqVO.getMobile()))).thenReturn(user);

        assertServiceException(() -> authService.smsLogin(reqVO), AUTH_LOGIN_USER_DISABLED);
        verify(loginLogService).createLoginLog(argThat(o ->
                o.getLogType().equals(LoginLogTypeEnum.LOGIN_MOBILE.getType())
                        && o.getResult().equals(LoginResultEnum.USER_DISABLED.getResult())
                        && o.getUserId().equals(user.getUserId())));
        verify(oauth2TokenService, never()).createAccessToken(anyLong(), anyInt(), anyString(), any());
    }

    /**
     * 核对 socialLogin 在 userDisabled 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSocialLogin_userDisabled() {
        AuthSocialLoginReqVO reqVO = randomPojo(AuthSocialLoginReqVO.class);
        Long userId = 1L;
        when(socialUserService.getSocialUserByCode(eq(UserTypeEnum.ADMIN.getValue()), eq(reqVO.getType()),
                eq(reqVO.getCode()), eq(reqVO.getState()), isNull()))
                .thenReturn(new SocialUserRespDTO(randomString(), randomString(), randomString(), userId));
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUserId(userId)
                .setStatus(CommonStatusEnum.DISABLE.getStatus()));
        when(userService.getUser(eq(userId))).thenReturn(user);

        assertServiceException(() -> authService.socialLogin(reqVO), AUTH_LOGIN_USER_DISABLED);
        verify(loginLogService).createLoginLog(argThat(o ->
                o.getLogType().equals(LoginLogTypeEnum.LOGIN_SOCIAL.getType())
                        && o.getResult().equals(LoginResultEnum.USER_DISABLED.getResult())
                        && o.getUserId().equals(user.getUserId())));
        verify(oauth2TokenService, never()).createAccessToken(anyLong(), anyInt(), anyString(), any());
    }

    /**
     * 验证 register 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRegister_success() {
        AuthRegisterReqVO reqVO = randomPojo(AuthRegisterReqVO.class);
        authService.setCaptchaEnable(false);
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setUserId(1L)
                .setUsername(reqVO.getUsername()).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(userService.registerUser(reqVO)).thenReturn(user);
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(user.getUserId())
                .setUserType(UserTypeEnum.ADMIN.getValue()));
        when(oauth2TokenService.createAccessToken(eq(user.getUserId()), eq(UserTypeEnum.ADMIN.getValue()),
                eq("default"), isNull())).thenReturn(accessTokenDO);

        AuthLoginRespVO loginRespVO = authService.register(reqVO);
        assertPojoEquals(accessTokenDO, loginRespVO);
        verify(userService, never()).getUser(anyLong());
    }

    /**
     * 核对 validateCaptcha 在 successWithEnable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateCaptcha_successWithEnable() {
        AuthLoginReqVO reqVO = randomPojo(AuthLoginReqVO.class);

        // mock 验证通过
        when(captchaService.verification(argThat(captchaVO -> {
            assertEquals(reqVO.getCaptchaVerification(), captchaVO.getCaptchaVerification());
            return true;
        }))).thenReturn(ResponseModel.success());

        // 调用，无需断言
        authService.validateCaptcha(reqVO);
    }

    /**
     * 验证 validateCaptcha 在 successWithDisable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateCaptcha_successWithDisable() {
        AuthLoginReqVO reqVO = randomPojo(AuthLoginReqVO.class);

        // mock 验证码关闭
        authService.setCaptchaEnable(false);

        // 调用，无需断言
        authService.validateCaptcha(reqVO);
    }

    /**
     * 验证 captcha 失败时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCaptcha_fail() {
        AuthLoginReqVO reqVO = randomPojo(AuthLoginReqVO.class);

        // mock 验证通过
        when(captchaService.verification(argThat(captchaVO -> {
            assertEquals(reqVO.getCaptchaVerification(), captchaVO.getCaptchaVerification());
            return true;
        }))).thenReturn(ResponseModel.errorMsg("就是不对"));

        assertServiceException(() -> authService.validateCaptcha(reqVO), AUTH_LOGIN_CAPTCHA_CODE_ERROR, "就是不对");
        // 校验调用参数
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGIN_USERNAME.getType())
                        && o.getResult().equals(LoginResultEnum.CAPTCHA_CODE_ERROR.getResult()))
        );
    }

    /**
     * 验证 qrcodeLogin 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_success() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = mockConfirmedQrcode();
        AdminUserDO user = qrcodeUser();
        when(userService.getUser(1L)).thenReturn(user);
        OAuth2AccessTokenDO token = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L));
        when(oauth2TokenService.createAccessToken(1L, UserTypeEnum.ADMIN.getValue(),
                OAuth2ClientConstants.CLIENT_ID_DEFAULT, null)).thenReturn(token);

        AuthQrcodePollRespVO result = authService.qrcodeLogin(reqVO);

        assertEquals(AuthQrcodeStatusEnum.CONFIRMED.getStatus(), result.getStatus());
        assertEquals(token.getAccessToken(), result.getLogin().getAccessToken());
        verify(loginLogService).createLoginLog(argThat(log ->
                log.getLogType().equals(LoginLogTypeEnum.LOGIN_QRCODE.getType())
                        && log.getUserId().equals(1L)
                        && log.getResult().equals(LoginResultEnum.SUCCESS.getResult())));
    }

    /**
     * 核对 qrcodeLogin 在 disabled 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_disabled() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = mockConfirmedQrcode();
        when(userService.getUser(1L)).thenReturn(qrcodeUser().setStatus(CommonStatusEnum.DISABLE.getStatus()));

        // 调用并校验：复用普通登录的禁用校验和失败日志。
        assertServiceException(() -> authService.qrcodeLogin(reqVO), AUTH_LOGIN_USER_DISABLED);
        verifyNoInteractions(oauth2TokenService);
        verify(loginLogService).createLoginLog(argThat(log ->
                log.getLogType().equals(LoginLogTypeEnum.LOGIN_QRCODE.getType())
                        && log.getResult().equals(LoginResultEnum.USER_DISABLED.getResult())));
    }

    /**
     * 验证 qrcodeLogin 在 deleted 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_deleted() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = mockConfirmedQrcode();

        // 调用并校验
        assertServiceException(() -> authService.qrcodeLogin(reqVO), USER_NOT_EXISTS);
        verifyNoInteractions(oauth2TokenService);
    }

    /**
     * 验证 qrcodeLogin 在 waiting 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_waiting() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = qrcodeRequest();
        when(authQrcodeService.pollAuthQrcode(reqVO)).thenReturn(Pair.of(AuthQrcodeStatusEnum.WAITING, null));

        AuthQrcodePollRespVO result = authService.qrcodeLogin(reqVO);

        assertEquals(AuthQrcodeStatusEnum.WAITING.getStatus(), result.getStatus());
        assertNull(result.getLogin());
        verifyNoInteractions(userService, oauth2TokenService, loginLogService);
    }

    /**
     * 验证 qrcodeLogin 在 currentTenant 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_currentTenant() {
        // 准备参数与 mock：扫码登录沿用请求已确定的租户，不切换租户。
        TenantContextHolder.setTenantId(7L);
        AuthQrcodePollReqVO reqVO = mockConfirmedQrcode();
        when(userService.getUser(1L)).thenReturn(qrcodeUser());
        OAuth2AccessTokenDO token = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L));
        when(oauth2TokenService.createAccessToken(1L, UserTypeEnum.ADMIN.getValue(),
                OAuth2ClientConstants.CLIENT_ID_DEFAULT, null)).thenAnswer(invocation -> {
                    assertEquals(7L, TenantContextHolder.getTenantId());
                    assertFalse(TenantContextHolder.isIgnore());
                    return token;
                });

        AuthQrcodePollRespVO result = authService.qrcodeLogin(reqVO);

        assertEquals(token.getAccessToken(), result.getLogin().getAccessToken());
        assertEquals(7L, TenantContextHolder.getTenantId());
        assertFalse(TenantContextHolder.isIgnore());
    }

    /**
     * 验证 qrcodeLogin 在异常分支抛出 IllegalStateException。
     *
     * @since 1.0.0
     */
    @Test
    public void testQrcodeLogin_issueFailure() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = mockConfirmedQrcode();
        when(userService.getUser(1L)).thenReturn(qrcodeUser());
        when(oauth2TokenService.createAccessToken(any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("issue failed"));

        // 调用并校验：失败不重领二维码或重签令牌。
        assertThrows(IllegalStateException.class, () -> authService.qrcodeLogin(reqVO));
        verify(authQrcodeService, times(1)).pollAuthQrcode(reqVO);
        verify(oauth2TokenService, times(1)).createAccessToken(any(), any(), any(), any());
    }

    /**
     * 模拟已确认的登录二维码。
     *
     * @return 电脑轮询领取扫码登录结果 请求参数
     * @since 1.0.0
     */
    private AuthQrcodePollReqVO mockConfirmedQrcode() {
        AuthQrcodePollReqVO reqVO = qrcodeRequest();
        when(authQrcodeService.pollAuthQrcode(reqVO)).thenReturn(Pair.of(AuthQrcodeStatusEnum.CONFIRMED, 1L));
        return reqVO;
    }

    /**
     * 构造二维码登录请求。
     *
     * @return 电脑轮询领取扫码登录结果 请求参数
     * @since 1.0.0
     */
    private static AuthQrcodePollReqVO qrcodeRequest() {
        AuthQrcodePollReqVO reqVO = new AuthQrcodePollReqVO().setSecret(randomString());
        reqVO.setQrcodeId(randomString());
        return reqVO;
    }

    /**
     * 构造扫码登录用户。
     *
     * @return 管理后台的用户持久化对象
     * @since 1.0.0
     */
    private static AdminUserDO qrcodeUser() {
        AdminUserDO user = new AdminUserDO().setUserId(1L).setUsername("qrcode-user")
                .setStatus(CommonStatusEnum.ENABLE.getStatus());
        user.setTenantId(7L);
        return user;
    }

    /**
     * 逐项核对 refreshToken 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testRefreshToken() {
        String refreshToken = randomString();
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.refreshAccessToken(eq(refreshToken), eq("default")))
                .thenReturn(accessTokenDO);

        AuthLoginRespVO loginRespVO = authService.refreshToken(refreshToken);
        assertPojoEquals(accessTokenDO, loginRespVO);
    }

    /**
     * 验证 logout 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testLogout_success() {
        String token = randomString();
        // mock
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class, o -> o.setUserId(1L)
                .setUserType(UserTypeEnum.ADMIN.getValue()));
        when(oauth2TokenService.removeAccessToken(eq(token))).thenReturn(accessTokenDO);

        authService.logout(token, LoginLogTypeEnum.LOGOUT_SELF.getType());
        // 校验调用参数
        verify(loginLogService).createLoginLog(
                argThat(o -> o.getLogType().equals(LoginLogTypeEnum.LOGOUT_SELF.getType())
                        && o.getResult().equals(LoginResultEnum.SUCCESS.getResult()))
        );

    }

    /**
     * 验证 logout 失败时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testLogout_fail() {
        String token = randomString();

        authService.logout(token, LoginLogTypeEnum.LOGOUT_SELF.getType());
        // 校验调用参数
        verify(loginLogService, never()).createLoginLog(any());
    }

}
