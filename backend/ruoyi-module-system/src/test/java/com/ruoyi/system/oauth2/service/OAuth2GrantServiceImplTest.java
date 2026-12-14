package com.ruoyi.system.oauth2.service;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.auth.service.AdminAuthService;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * {@link OAuth2GrantServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class OAuth2GrantServiceImplTest extends BaseMockitoUnitTest {

    /**
     * OAuth2授权服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private OAuth2GrantServiceImpl oauth2GrantService;

    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2TokenService oauth2TokenService;
    /**
     * OAuth2 编码服务。
     *
     * @since 1.0.0
     */
    @Mock
    private OAuth2CodeService oauth2CodeService;
    /**
     * 模拟管理后台的认证服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminAuthService adminAuthService;

    /**
     * 逐项核对 grantImplicit 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGrantImplicit() {
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String clientId = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.createAccessToken(eq(userId), eq(userType),
                eq(clientId), eq(scopes))).thenReturn(accessTokenDO);

        assertPojoEquals(accessTokenDO, oauth2GrantService.grantImplicit(
                userId, userType, clientId, scopes));
    }

    /**
     * 核对 grantAuthorizationCodeForCode 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGrantAuthorizationCodeForCode() {
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String clientId = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        String redirectUri = randomString();
        String state = randomString();
        OAuth2CodeDO codeDO = randomPojo(OAuth2CodeDO.class);
        when(oauth2CodeService.createAuthorizationCode(eq(userId), eq(userType),
                eq(clientId), eq(scopes), eq(redirectUri), eq(state))).thenReturn(codeDO);

        assertEquals(codeDO.getCode(), oauth2GrantService.grantAuthorizationCodeForCode(userId, userType,
                clientId, scopes, redirectUri, state));
    }

    /**
     * 逐项核对 grantAuthorizationCodeForAccessToken 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGrantAuthorizationCodeForAccessToken() {
        String clientId = randomString();
        String code = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        String redirectUri = randomString();
        String state = randomString();
        // mock 方法（code）
        OAuth2CodeDO codeDO = randomPojo(OAuth2CodeDO.class, o -> {
            o.setClientId(clientId);
            o.setRedirectUri(redirectUri);
            o.setState(state);
            o.setScopes(scopes);
        });
        when(oauth2CodeService.consumeAuthorizationCode(eq(code))).thenReturn(codeDO);
        // mock 方法（创建令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.createAccessToken(eq(codeDO.getUserId()), eq(codeDO.getUserType()),
                eq(codeDO.getClientId()), eq(codeDO.getScopes()))).thenReturn(accessTokenDO);

        assertPojoEquals(accessTokenDO, oauth2GrantService.grantAuthorizationCodeForAccessToken(
                clientId, code, redirectUri, state));
    }

    /**
     * 逐项核对 grantPassword 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGrantPassword() {
        String username = randomString();
        String password = randomString();
        String clientId = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        // mock 方法(认证)
        AdminUserDO user = randomPojo(AdminUserDO.class);
        when(adminAuthService.authenticate(eq(username), eq(password))).thenReturn(user);
        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.createAccessToken(eq(user.getUserId()), eq(UserTypeEnum.ADMIN.getValue()),
                eq(clientId), eq(scopes))).thenReturn(accessTokenDO);

        assertPojoEquals(accessTokenDO, oauth2GrantService.grantPassword(
                username, password, clientId, scopes));
    }

    /**
     * 逐项核对 grantRefreshToken 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGrantRefreshToken() {
        String refreshToken = randomString();
        String clientId = randomString();
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.refreshAccessToken(eq(refreshToken), eq(clientId)))
                .thenReturn(accessTokenDO);

        assertPojoEquals(accessTokenDO, oauth2GrantService.grantRefreshToken(
                refreshToken, clientId));
    }

    /**
     * 验证 revokeToken 在 clientIdError 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testRevokeToken_clientIdError() {
        String clientId = randomString();
        String accessToken = randomString();
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class);
        when(oauth2TokenService.getAccessToken(eq(accessToken))).thenReturn(accessTokenDO);

        assertFalse(oauth2GrantService.revokeToken(clientId, accessToken));
    }

    /**
     * 验证 revokeToken 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRevokeToken_success() {
        String clientId = randomString();
        String accessToken = randomString();
        // mock 方法（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class).setClientId(clientId);
        when(oauth2TokenService.getAccessToken(eq(accessToken))).thenReturn(accessTokenDO);
        // mock 方法（移除）
        when(oauth2TokenService.removeAccessToken(eq(accessToken))).thenReturn(accessTokenDO);

        assertTrue(oauth2GrantService.revokeToken(clientId, accessToken));
    }

}
