package com.ruoyi.system.oauth2.controller.admin;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.framework.apilog.core.filter.ApiAccessLogFilter;
import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.exception.ErrorCode;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.collection.SetUtils;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenAccessTokenRespVO;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenAuthorizeInfoRespVO;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenCheckTokenRespVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ApproveDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import com.ruoyi.system.oauth2.model.enums.OAuth2GrantTypeEnum;
import com.ruoyi.system.oauth2.service.OAuth2ApproveService;
import com.ruoyi.system.oauth2.service.OAuth2ClientService;
import com.ruoyi.system.oauth2.service.OAuth2GrantService;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.web.method.HandlerMethod;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link AdminOAuth2OpenController} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class OAuth2OpenControllerTest extends BaseMockitoUnitTest {

    /**
     * OAuth2打开控制器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private AdminOAuth2OpenController oauth2OpenController;

    /**
     * OAuth2 授权服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2GrantService oauth2GrantService;
    /**
     * OAuth2 客户端服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2ClientService oauth2ClientService;
    /**
     * OAuth2 审批服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2ApproveService oauth2ApproveService;
    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2TokenService oauth2TokenService;

    /**
     * 验证 postAccessToken 在 authorizationCode 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostAccessToken_authorizationCode() {
        String granType = OAuth2GrantTypeEnum.AUTHORIZATION_CODE.getGrantType();
        String code = randomString();
        String redirectUri = randomString();
        String state = randomString();
        HttpServletRequest request = mockRequest("test_client_id", "test_client_secret");
        // mock 方法（client）
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("test_client_id");
        when(oauth2ClientService.validOAuthClientFromCache(eq("test_client_id"), eq("test_client_secret"), eq(granType), eq(new ArrayList<>()), eq(redirectUri))).thenReturn(client);

        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTimeUtil.offset(LocalDateTime.now(), 30000L, ChronoUnit.MILLIS));
        when(oauth2GrantService.grantAuthorizationCodeForAccessToken(eq("test_client_id"),
                eq(code), eq(redirectUri), eq(state))).thenReturn(accessTokenDO);

        CommonResult<OAuth2OpenAccessTokenRespVO> result = oauth2OpenController.postAccessToken(request, granType,
                code, redirectUri, state, null, null, null, null);
        assertEquals(0, result.getCode());
        assertPojoEquals(accessTokenDO, result.getData());
        assertTrue(ObjectUtils.equalsAny(result.getData().getExpiresIn(), 29L, 30L));  // 执行过程会过去几毫秒
    }

    /**
     * 验证 postAccessToken 在 password 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostAccessToken_password() {
        String granType = OAuth2GrantTypeEnum.PASSWORD.getGrantType();
        String username = randomString();
        String password = randomString();
        String scope = "write read";
        HttpServletRequest request = mockRequest("test_client_id", "test_client_secret");
        // mock 方法（client）
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("test_client_id");
        when(oauth2ClientService.validOAuthClientFromCache(eq("test_client_id"), eq("test_client_secret"),
                eq(granType), eq(Lists.newArrayList("write", "read")), isNull())).thenReturn(client);

        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTimeUtil.offset(LocalDateTime.now(), 30000L, ChronoUnit.MILLIS));
        when(oauth2GrantService.grantPassword(eq(username), eq(password), eq("test_client_id"),
                eq(Lists.newArrayList("write", "read")))).thenReturn(accessTokenDO);

        CommonResult<OAuth2OpenAccessTokenRespVO> result = oauth2OpenController.postAccessToken(request, granType,
                null, null, null, username, password, scope, null);
        assertEquals(0, result.getCode());
        assertPojoEquals(accessTokenDO, result.getData());
        assertTrue(ObjectUtils.equalsAny(result.getData().getExpiresIn(), 29L, 30L));  // 执行过程会过去几毫秒
    }

    /**
     * 验证 postAccessToken 在 refreshToken 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostAccessToken_refreshToken() {
        String granType = OAuth2GrantTypeEnum.REFRESH_TOKEN.getGrantType();
        String refreshToken = randomString();
        String password = randomString();
        HttpServletRequest request = mockRequest("test_client_id", "test_client_secret");
        // mock 方法（client）
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("test_client_id");
        when(oauth2ClientService.validOAuthClientFromCache(eq("test_client_id"), eq("test_client_secret"),
                eq(granType), eq(Lists.newArrayList()), isNull())).thenReturn(client);

        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTimeUtil.offset(LocalDateTime.now(), 30000L, ChronoUnit.MILLIS));
        when(oauth2GrantService.grantRefreshToken(eq(refreshToken), eq("test_client_id"))).thenReturn(accessTokenDO);

        CommonResult<OAuth2OpenAccessTokenRespVO> result = oauth2OpenController.postAccessToken(request, granType,
                null, null, null, null, password, null, refreshToken);
        assertEquals(0, result.getCode());
        assertPojoEquals(accessTokenDO, result.getData());
        assertTrue(ObjectUtils.equalsAny(result.getData().getExpiresIn(), 29L, 30L));  // 执行过程会过去几毫秒
    }

    /**
     * 验证 postAccessToken 在 implicit 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostAccessToken_implicit() {
        assertServiceException(() -> oauth2OpenController.postAccessToken(null,
                        OAuth2GrantTypeEnum.IMPLICIT.getGrantType(), null, null, null,
                        null, null, null, null),
                new ErrorCode(400, "Token 接口不支持 implicit 授权模式"));
    }

    /**
     * 验证 revokeToken 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testRevokeToken() {
        HttpServletRequest request = mockRequest("demo_client_id", "demo_client_secret");
        String token = randomString();
        // mock 方法（client）
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("demo_client_id");
        when(oauth2ClientService.validOAuthClientFromCache(eq("demo_client_id"),
                eq("demo_client_secret"), isNull(), isNull(), isNull())).thenReturn(client);
        // mock 方法（移除）
        when(oauth2GrantService.revokeToken(eq("demo_client_id"), eq(token))).thenReturn(true);

        CommonResult<Boolean> result = oauth2OpenController.revokeToken(request, token);
        assertEquals(0, result.getCode());
        assertTrue(result.getData());
    }

    /**
     * 逐项核对 checkToken 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckToken() {
        HttpServletRequest request = mockRequest("demo_client_id", "demo_client_secret");
        String token = randomString();
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class).setUserType(UserTypeEnum.ADMIN.getValue()).setExpiresTime(LocalDateTimeUtil.of(1653485731195L));
        when(oauth2TokenService.checkAccessToken(eq(token))).thenReturn(accessTokenDO);

        CommonResult<OAuth2OpenCheckTokenRespVO> result = oauth2OpenController.checkToken(request, token);
        assertEquals(0, result.getCode());
        assertPojoEquals(accessTokenDO, result.getData());
        assertEquals(1653485731L, result.getData().getExp()); // 执行过程会过去几毫秒
    }

    /**
     * 逐项核对 authorize 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthorize() {
        String clientId = randomString();
        // mock 方法（client）
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("demo_client_id").setScopes(ListUtil.toList("read", "write", "all"));
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId))).thenReturn(client);
        // mock 方法（approve）
        List<OAuth2ApproveDO> approves = asList(
                randomPojo(OAuth2ApproveDO.class).setScope("read").setApproved(true),
                randomPojo(OAuth2ApproveDO.class).setScope("write").setApproved(false));
        when(oauth2ApproveService.getApproveList(isNull(), eq(UserTypeEnum.ADMIN.getValue()), eq(clientId))).thenReturn(approves);

        CommonResult<OAuth2OpenAuthorizeInfoRespVO> result = oauth2OpenController.authorize(clientId);
        assertEquals(0, result.getCode());
        assertPojoEquals(client, result.getData().getClient());
        assertEquals(new KeyValue<>("read", true), result.getData().getScopes().get(0));
        assertEquals(new KeyValue<>("write", false), result.getData().getScopes().get(1));
        assertEquals(new KeyValue<>("all", false), result.getData().getScopes().get(2));
    }

    /**
     * 验证 approveOrDeny 在 grantTypeError 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testApproveOrDeny_grantTypeError() {
        assertServiceException(() -> oauth2OpenController.approveOrDeny(randomString(), null,
                        null, null, null, null),
                new ErrorCode(400, "response_type 参数值只允许 code 和 token"));
    }

    /**
     * 验证 approveOrDeny 在 autoApproveNo 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test // autoApprove = true，但是不通过
    public void testApproveOrDeny_autoApproveNo() {
        String responseType = "code";
        String clientId = randomString();
        String scope = "{\"read\": true, \"write\": false}";
        String redirectUri = randomString();
        String state = randomString();
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId), isNull(), eq("authorization_code"),
                eq(asSet("read", "write")), eq(redirectUri))).thenReturn(client);

        CommonResult<String> result = oauth2OpenController.approveOrDeny(responseType, clientId,
                scope, redirectUri, true, state);
        assertEquals(0, result.getCode());
        assertNull(result.getData());
    }

    /**
     * 核对 approveOrDeny 在 ApproveNo 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test // autoApprove = false，但是不通过
    public void testApproveOrDeny_ApproveNo() {
        String responseType = "token";
        String clientId = randomString();
        String scope = "{\"read\": true, \"write\": false}";
        String redirectUri = "https://www.iocoder.cn";
        String state = "test";
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId), isNull(), eq("implicit"),
                eq(asSet("read", "write")), eq(redirectUri))).thenReturn(client);

        CommonResult<String> result = oauth2OpenController.approveOrDeny(responseType, clientId,
                scope, redirectUri, false, state);
        assertEquals(0, result.getCode());
        assertEquals("https://www.iocoder.cn#error=access_denied&error_description=User%20denied%20access&state=test", result.getData());
    }

    /**
     * 核对 approveOrDeny 在 autoApproveWithToken 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test // autoApprove = true，通过 + token
    public void testApproveOrDeny_autoApproveWithToken() {
        String responseType = "token";
        String clientId = randomString();
        String scope = "{\"read\": true, \"write\": false}";
        String redirectUri = "https://www.iocoder.cn";
        String state = "test";
        // mock 方法（client)
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId(clientId).setAdditionalInformation(null);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId), isNull(), eq("implicit"),
                eq(asSet("read", "write")), eq(redirectUri))).thenReturn(client);
        // mock 方法（场景一）
        when(oauth2ApproveService.checkForPreApproval(isNull(), eq(UserTypeEnum.ADMIN.getValue()),
                eq(clientId), eq(SetUtils.asSet("read", "write")))).thenReturn(true);
        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setAccessToken("test_access_token").setExpiresTime(LocalDateTimeUtil.offset(LocalDateTime.now(), 30010L, ChronoUnit.MILLIS));
        when(oauth2GrantService.grantImplicit(isNull(), eq(UserTypeEnum.ADMIN.getValue()),
                eq(clientId), eq(ListUtil.toList("read")))).thenReturn(accessTokenDO);

        CommonResult<String> result = oauth2OpenController.approveOrDeny(responseType, clientId,
                scope, redirectUri, true, state);
        assertEquals(0, result.getCode());
        assertThat(result.getData(), anyOf( // 29 和 30 都有一定概率，主要是时间计算
                is("https://www.iocoder.cn#access_token=test_access_token&token_type=bearer&state=test&expires_in=29&scope=read"),
                is("https://www.iocoder.cn#access_token=test_access_token&token_type=bearer&state=test&expires_in=30&scope=read")
        ));
    }

    /**
     * 核对 approveOrDeny 在 approveWithCode 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test // autoApprove = false，通过 + code
    public void testApproveOrDeny_approveWithCode() {
        String responseType = "code";
        String clientId = randomString();
        String scope = "{\"read\": true, \"write\": false}";
        String redirectUri = "https://www.iocoder.cn";
        String state = "test";
        // mock 方法（client)
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId(clientId).setAdditionalInformation(null);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId), isNull(), eq("authorization_code"),
                eq(asSet("read", "write")), eq(redirectUri))).thenReturn(client);
        // mock 方法（场景二）
        when(oauth2ApproveService.updateAfterApproval(isNull(), eq(UserTypeEnum.ADMIN.getValue()), eq(clientId),
                eq(MapUtil.builder(new LinkedHashMap<String, Boolean>()).put("read", true).put("write", false).build())))
                .thenReturn(true);
        // mock 方法（访问令牌）
        String authorizationCode = "test_code";
        when(oauth2GrantService.grantAuthorizationCodeForCode(isNull(), eq(UserTypeEnum.ADMIN.getValue()),
                eq(clientId), eq(ListUtil.toList("read")), eq(redirectUri), eq(state))).thenReturn(authorizationCode);

        CommonResult<String> result = oauth2OpenController.approveOrDeny(responseType, clientId,
                scope, redirectUri, false, state);
        assertEquals(0, result.getCode());
        assertEquals("https://www.iocoder.cn?code=test_code&state=test", result.getData());
    }

    /**
     * 模拟请求对象。
     *
     * @param clientId 客户端标识
     * @param secret 客户端密钥
     * @return 按当前测试场景配置的 HttpServletRequest 模拟对象
     * @since 1.0.0
     */
    private HttpServletRequest mockRequest(String clientId, String secret) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getParameter(eq("client_id"))).thenReturn(clientId);
        when(request.getParameter(eq("client_secret"))).thenReturn(secret);
        return request;
    }

    /**
     * 验证 postAccessToken 在 sanitizeParams 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostAccessToken_sanitizeParams() {
        // 准备参数：/token 接口真实接收的表单参数
        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "authorization_code");
        params.put("code", "FAKE_CODE");
        params.put("redirect_uri", "https://www.iocoder.cn");
        params.put("state", "test");
        params.put("username", "tudou");
        params.put("password", "FAKE_PASSWORD");
        params.put("scope", "user_info");
        params.put("refresh_token", "FAKE_REFRESH_TOKEN");
        params.put("client_id", "test_client_id");
        params.put("client_secret", "FAKE_CLIENT_SECRET");
        // 准备参数：按真实 handler 读取访问日志注解
        HandlerMethod handlerMethod = new HandlerMethod(oauth2OpenController, Arrays.stream(
                AdminOAuth2OpenController.class.getMethods()).filter(method -> method.getName().equals("postAccessToken"))
                .findFirst().orElseThrow(NoSuchElementException::new));
        ApiAccessLog annotation = ApiAccessLogFilter.getApiAccessLogAnnotation(handlerMethod);
        assertNotNull(annotation);

        Map<String, ?> result = ApiAccessLogFilter.sanitizeParamMap(params, annotation.sanitizeKeys());
        // 断言：凭证类参数移除，Map 结构和普通参数保留
        assertSame(params, result);
        assertFalse(result.containsKey("code"));
        assertFalse(result.containsKey("password"));
        assertFalse(result.containsKey("refresh_token"));
        assertFalse(result.containsKey("client_secret"));
        assertEquals("authorization_code", result.get("grant_type"));
        assertEquals("https://www.iocoder.cn", result.get("redirect_uri"));
        assertEquals("tudou", result.get("username"));
        assertEquals("test_client_id", result.get("client_id"));
    }

}
