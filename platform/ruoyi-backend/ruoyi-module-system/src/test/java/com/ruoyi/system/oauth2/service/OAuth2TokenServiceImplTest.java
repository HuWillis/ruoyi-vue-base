package com.ruoyi.system.oauth2.service;

import org.junit.jupiter.api.AfterEach;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.google.common.collect.ImmutableList;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.exception.ErrorCode;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.test.core.ut.BaseDbAndRedisUnitTest;
import com.ruoyi.system.oauth2.model.vo.token.OAuth2AccessTokenPageReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2RefreshTokenDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.oauth2.mapper.OAuth2AccessTokenMapper;
import com.ruoyi.system.oauth2.mapper.OAuth2CodeMapper;
import com.ruoyi.system.oauth2.mapper.OAuth2RefreshTokenMapper;
import com.ruoyi.system.oauth2.cache.OAuth2AccessTokenRedisDAO;
import com.ruoyi.system.user.service.AdminUserService;
import jakarta.annotation.Resource;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link OAuth2TokenServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({OAuth2TokenServiceImpl.class, OAuth2AccessTokenRedisDAO.class})
public class OAuth2TokenServiceImplTest extends BaseDbAndRedisUnitTest {

    /**
     * OAuth2令牌服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2TokenServiceImpl oauth2TokenService;

    /**
     * OAuth2访问令牌数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2AccessTokenMapper oauth2AccessTokenMapper;
    /**
     * OAuth2刷新令牌数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2RefreshTokenMapper oauth2RefreshTokenMapper;
    /**
     * OAuth2编码数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2CodeMapper oauth2CodeMapper;

    /**
     * OAuth2访问令牌的Redis读写操作。
     *
     * @since 1.0.0
     */
    @MockitoSpyBean
    private OAuth2AccessTokenRedisDAO oauth2AccessTokenRedisDAO;
    /**
     * 控制数据库事务的事务管理器。
     *
     * @since 1.0.0
     */
    @Resource
    private PlatformTransactionManager transactionManager;

    /**
     * OAuth2 客户端服务。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private OAuth2ClientService oauth2ClientService;
    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminUserService adminUserService;

    /**
     * 验证 createAccessToken 的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateAccessToken() {
        TenantContextHolder.setTenantId(0L);
        Long userId = randomLongId();
        Integer userType = UserTypeEnum.ADMIN.getValue();
        String clientId = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        LocalDateTime now = LocalDateTime.now().withNano(0);
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class).setClientId(clientId)
                .setAccessTokenValiditySeconds(30).setRefreshTokenValiditySeconds(60);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId))).thenReturn(clientDO);
        // mock 数据（用户）
        AdminUserDO user = randomPojo(AdminUserDO.class);
        when(adminUserService.getUser(userId)).thenReturn(user);

        OAuth2AccessTokenDO accessTokenDO;
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class, CALLS_REAL_METHODS)) {
            mockedTime.when(LocalDateTime::now).thenReturn(now);
            accessTokenDO = oauth2TokenService.createAccessToken(userId, userType, clientId, scopes);
        }
        // 断言访问令牌
        OAuth2AccessTokenDO dbAccessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessTokenDO.getAccessToken());
        assertPojoEquals(accessTokenDO, dbAccessTokenDO, "createTime", "updateTime", "deleted");
        assertEquals(userId, accessTokenDO.getUserId());
        assertEquals(userType, accessTokenDO.getUserType());
        assertEquals(2, accessTokenDO.getUserInfo().size());
        assertEquals(user.getNickname(), accessTokenDO.getUserInfo().get("nickname"));
        assertEquals(user.getDeptId().toString(), accessTokenDO.getUserInfo().get("deptId"));
        assertEquals(clientId, accessTokenDO.getClientId());
        assertEquals(scopes, accessTokenDO.getScopes());
        assertEquals(now.plusSeconds(30), accessTokenDO.getExpiresTime());
        assertFalse(DateUtils.isExpired(accessTokenDO.getExpiresTime()));
        // 断言访问令牌的缓存
        OAuth2AccessTokenDO redisAccessTokenDO = oauth2AccessTokenRedisDAO.get(accessTokenDO.getAccessToken());
        assertPojoEquals(accessTokenDO, redisAccessTokenDO, "createTime", "updateTime", "deleted");
        // 断言刷新令牌
        OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectList().get(0);
        assertPojoEquals(accessTokenDO, refreshTokenDO, "id", "expiresTime", "createTime", "updateTime", "deleted");
        assertEquals(now.plusSeconds(60), refreshTokenDO.getExpiresTime());
        assertFalse(DateUtils.isExpired(refreshTokenDO.getExpiresTime()));
    }

    /**
     * 验证 refreshAccessToken 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRefreshAccessToken_null() {
        String refreshToken = randomString();
        String clientId = randomString();

        assertServiceException(() -> oauth2TokenService.refreshAccessToken(refreshToken, clientId),
                new ErrorCode(400, "无效的刷新令牌"));
    }

    /**
     * 验证 refreshAccessToken 在 clientIdError 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testRefreshAccessToken_clientIdError() {
        String refreshToken = randomString();
        String clientId = randomString();
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class).setClientId(clientId);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId))).thenReturn(clientDO);
        // mock 数据（访问令牌）
        OAuth2RefreshTokenDO refreshTokenDO = randomPojo(OAuth2RefreshTokenDO.class)
                .setRefreshToken(refreshToken).setClientId("error");
        oauth2RefreshTokenMapper.insert(refreshTokenDO);

        assertServiceException(() -> oauth2TokenService.refreshAccessToken(refreshToken, clientId),
                new ErrorCode(400, "刷新令牌的客户端编号不正确"));
    }

    /**
     * 验证 refreshAccessToken 在 expired 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRefreshAccessToken_expired() {
        String refreshToken = randomString();
        String clientId = randomString();
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class).setClientId(clientId);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId))).thenReturn(clientDO);
        // mock 数据（访问令牌）
        OAuth2RefreshTokenDO refreshTokenDO = randomPojo(OAuth2RefreshTokenDO.class)
                .setRefreshToken(refreshToken).setClientId(clientId)
                .setExpiresTime(LocalDateTime.now().minusDays(1));
        oauth2RefreshTokenMapper.insert(refreshTokenDO);
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class).setRefreshToken(refreshToken)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        oauth2AccessTokenRedisDAO.set(accessTokenDO);

        assertServiceException(() -> oauth2TokenService.refreshAccessToken(refreshToken, clientId),
                new ErrorCode(401, "刷新令牌已过期"));
        // 断言，刷新令牌及其访问令牌被删除
        assertNull(oauth2RefreshTokenMapper.selectByRefreshToken(refreshToken));
        assertEquals(0, oauth2AccessTokenMapper.selectCount());
        assertNull(oauth2AccessTokenRedisDAO.get(accessTokenDO.getAccessToken()));
    }

    /**
     * 验证 refreshAccessToken 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRefreshAccessToken_success() {
        TenantContextHolder.setTenantId(0L);
        String refreshToken = randomString();
        String clientId = randomString();
        LocalDateTime now = LocalDateTime.now().withNano(0);
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class).setClientId(clientId)
                .setAccessTokenValiditySeconds(30);
        when(oauth2ClientService.validOAuthClientFromCache(eq(clientId))).thenReturn(clientDO);
        // mock 数据（访问令牌）
        OAuth2RefreshTokenDO refreshTokenDO = randomPojo(OAuth2RefreshTokenDO.class, o ->
                o.setRefreshToken(refreshToken).setClientId(clientId)
                        .setExpiresTime(LocalDateTime.now().plusDays(1))
                        .setUserType(UserTypeEnum.ADMIN.getValue())
                        .setTenantId(TenantContextHolder.getTenantId()));
        oauth2RefreshTokenMapper.insert(refreshTokenDO);
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class).setRefreshToken(refreshToken)
                .setUserType(refreshTokenDO.getUserType())
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        oauth2AccessTokenRedisDAO.set(accessTokenDO);
        // mock 数据（用户）
        AdminUserDO user = randomPojo(AdminUserDO.class);
        when(adminUserService.getUser(refreshTokenDO.getUserId())).thenReturn(user);

        OAuth2AccessTokenDO newAccessTokenDO;
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class, CALLS_REAL_METHODS)) {
            mockedTime.when(LocalDateTime::now).thenReturn(now);
            newAccessTokenDO = oauth2TokenService.refreshAccessToken(refreshToken, clientId);
        }
        // 断言，老的访问令牌保留，由其有效期自然结束（多标签页场景：https://github.com/YunaiV/ruoyi-vue-pro/issues/1332）
        assertNotNull(oauth2AccessTokenMapper.selectByAccessToken(accessTokenDO.getAccessToken()));
        assertNotNull(oauth2AccessTokenRedisDAO.get(accessTokenDO.getAccessToken()));
        // 断言，新的访问令牌
        OAuth2AccessTokenDO dbAccessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(newAccessTokenDO.getAccessToken());
        assertPojoEquals(newAccessTokenDO, dbAccessTokenDO, "createTime", "updateTime", "deleted");
        assertPojoEquals(newAccessTokenDO, refreshTokenDO, "id", "expiresTime", "createTime", "updateTime", "deleted",
                "creator", "updater");
        assertEquals(now.plusSeconds(30), newAccessTokenDO.getExpiresTime());
        assertFalse(DateUtils.isExpired(newAccessTokenDO.getExpiresTime()));
        // 断言，新的访问令牌的缓存
        OAuth2AccessTokenDO redisAccessTokenDO = oauth2AccessTokenRedisDAO.get(newAccessTokenDO.getAccessToken());
        assertPojoEquals(newAccessTokenDO, redisAccessTokenDO, "createTime", "updateTime", "deleted");
    }

    /**
     * 逐项核对 getAccessToken 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAccessToken() {
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        String accessToken = accessTokenDO.getAccessToken();

        OAuth2AccessTokenDO result = oauth2TokenService.getAccessToken(accessToken);
        assertPojoEquals(accessTokenDO, result, "createTime", "updateTime", "deleted",
                "creator", "updater");
        assertPojoEquals(accessTokenDO, oauth2AccessTokenRedisDAO.get(accessToken), "createTime", "updateTime", "deleted",
                "creator", "updater");
    }

    /**
     * 验证 checkAccessToken 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckAccessToken_null() {
        // 调研，并断言
        assertServiceException(() -> oauth2TokenService.checkAccessToken(randomString()),
                new ErrorCode(401, "访问令牌不存在"));
    }

    /**
     * 验证 checkAccessToken 在 expired 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckAccessToken_expired() {
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTime.now().minusDays(1));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        String accessToken = accessTokenDO.getAccessToken();

        // 调研，并断言
        assertServiceException(() -> oauth2TokenService.checkAccessToken(accessToken),
                new ErrorCode(401, "访问令牌已过期"));
    }

    /**
     * 逐项核对 insert 在 refreshToken 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckAccessToken_refreshToken() {
        // mock 数据（访问令牌）
        OAuth2RefreshTokenDO refreshTokenDO = randomPojo(OAuth2RefreshTokenDO.class)
                .setUserId(0L)
                .setExpiresTime(LocalDateTime.now().plusDays(1));
        oauth2RefreshTokenMapper.insert(refreshTokenDO);
        String accessToken = refreshTokenDO.getRefreshToken();

        // 调研，并断言
        OAuth2AccessTokenDO result = oauth2TokenService.getAccessToken(accessToken);
        assertPojoEquals(refreshTokenDO, result, "expiresTime", "createTime", "updateTime", "deleted",
                "creator", "updater");
    }

    /**
     * 验证 insert 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckAccessToken_success() {
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        String accessToken = accessTokenDO.getAccessToken();

        // 调研，并断言
        OAuth2AccessTokenDO result = oauth2TokenService.getAccessToken(accessToken);
        assertPojoEquals(accessTokenDO, result, "createTime", "updateTime", "deleted",
                "creator", "updater");
    }

    /**
     * 验证 removeAccessToken 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAccessToken_null() {
        assertNull(oauth2TokenService.removeAccessToken(randomString()));
    }

    /**
     * 验证 removeAccessToken 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAccessToken_success() {
        // mock 数据（访问令牌）
        OAuth2AccessTokenDO accessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(accessTokenDO);
        // mock 数据（同一刷新令牌下的其它访问令牌，例如说其它标签页刷新所得）
        OAuth2AccessTokenDO sameRefreshAccessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setRefreshToken(accessTokenDO.getRefreshToken())
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(sameRefreshAccessTokenDO);
        oauth2AccessTokenRedisDAO.set(sameRefreshAccessTokenDO);
        // mock 数据（其它刷新令牌下的访问令牌）
        OAuth2AccessTokenDO otherAccessTokenDO = randomPojo(OAuth2AccessTokenDO.class)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2AccessTokenMapper.insert(otherAccessTokenDO);
        oauth2AccessTokenRedisDAO.set(otherAccessTokenDO);
        // mock 数据（刷新令牌）
        OAuth2RefreshTokenDO refreshTokenDO = randomPojo(OAuth2RefreshTokenDO.class)
                .setRefreshToken(accessTokenDO.getRefreshToken());
        oauth2RefreshTokenMapper.insert(refreshTokenDO);
        OAuth2AccessTokenDO result = oauth2TokenService.removeAccessToken(sameRefreshAccessTokenDO.getAccessToken());
        assertPojoEquals(sameRefreshAccessTokenDO, result, "createTime", "updateTime", "deleted",
                "creator", "updater");
        // 断言数据
        assertNull(oauth2AccessTokenMapper.selectByAccessToken(accessTokenDO.getAccessToken()));
        assertNull(oauth2RefreshTokenMapper.selectByRefreshToken(accessTokenDO.getRefreshToken()));
        assertNull(oauth2AccessTokenRedisDAO.get(accessTokenDO.getAccessToken()));
        // 断言，同一刷新令牌下的其它访问令牌被删除
        assertNull(oauth2AccessTokenMapper.selectByAccessToken(sameRefreshAccessTokenDO.getAccessToken()));
        assertNull(oauth2AccessTokenRedisDAO.get(sameRefreshAccessTokenDO.getAccessToken()));
        // 断言，其它刷新令牌下的访问令牌保留
        assertNotNull(oauth2AccessTokenMapper.selectByAccessToken(otherAccessTokenDO.getAccessToken()));
        assertNotNull(oauth2AccessTokenRedisDAO.get(otherAccessTokenDO.getAccessToken()));
    }


    /**
     * 验证 removeAdminUserTokens 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAdminUserTokens_success() {
        // mock 数据（后台用户的访问令牌、独立刷新令牌和授权码）
        Long userId = randomLongId();
        Integer userType = UserTypeEnum.ADMIN.getValue();
        LocalDateTime expiresTime = LocalDateTime.now().plusMinutes(5).withNano(0);
        OAuth2AccessTokenDO accessToken = randomPojo(OAuth2AccessTokenDO.class)
                .setUserId(userId).setUserType(userType).setExpiresTime(expiresTime);
        oauth2AccessTokenMapper.insert(accessToken);
        oauth2AccessTokenRedisDAO.set(accessToken);
        OAuth2RefreshTokenDO refreshToken = randomPojo(OAuth2RefreshTokenDO.class)
                .setUserId(userId).setUserType(userType).setExpiresTime(expiresTime);
        oauth2RefreshTokenMapper.insert(refreshToken);
        oauth2AccessTokenRedisDAO.set(cloneIgnoreId(accessToken,
                o -> o.setAccessToken(refreshToken.getRefreshToken())));
        OAuth2CodeDO code = randomPojo(OAuth2CodeDO.class).setUserId(userId).setUserType(userType);
        oauth2CodeMapper.insert(code);
        // mock 数据（编号相同的会员令牌）
        OAuth2AccessTokenDO memberToken = cloneIgnoreId(accessToken, o -> o.setAccessToken(randomString())
                .setUserType(UserTypeEnum.MEMBER.getValue()));
        oauth2AccessTokenMapper.insert(memberToken);
        oauth2AccessTokenRedisDAO.set(memberToken);
        doThrow(new IllegalStateException()).doCallRealMethod().when(oauth2AccessTokenRedisDAO).deleteList(anyCollection());

        // 调用，并断言事务提交前仅删除数据库记录
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            oauth2TokenService.removeAdminUserTokens(Collections.singletonList(userId));
            assertNull(oauth2AccessTokenMapper.selectById(accessToken.getOauth2AccessTokenId()));
            assertNull(oauth2RefreshTokenMapper.selectById(refreshToken.getOauth2RefreshTokenId()));
            assertNull(oauth2CodeMapper.selectById(code.getOauth2CodeId()));
            assertNotNull(oauth2AccessTokenRedisDAO.get(accessToken.getAccessToken()));
            assertNotNull(oauth2AccessTokenRedisDAO.get(refreshToken.getRefreshToken()));
        });
        // 断言提交后重试清理 Redis，并保留会员令牌
        verify(oauth2AccessTokenRedisDAO, times(2)).deleteList(anyCollection());
        assertNull(oauth2AccessTokenRedisDAO.get(accessToken.getAccessToken()));
        assertNull(oauth2AccessTokenRedisDAO.get(refreshToken.getRefreshToken()));
        assertNotNull(oauth2AccessTokenMapper.selectById(memberToken.getOauth2AccessTokenId()));
        assertNotNull(oauth2AccessTokenRedisDAO.get(memberToken.getAccessToken()));
        oauth2AccessTokenRedisDAO.delete(memberToken.getAccessToken());
    }

    /**
     * 验证 removeAdminUserTokens 在 rollback 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAdminUserTokens_rollback() {
        // mock 数据（没有关联访问令牌的刷新令牌）
        OAuth2RefreshTokenDO refreshToken = randomPojo(OAuth2RefreshTokenDO.class)
                .setUserType(UserTypeEnum.ADMIN.getValue()).setExpiresTime(LocalDateTime.now().plusMinutes(5));
        oauth2RefreshTokenMapper.insert(refreshToken);
        oauth2AccessTokenRedisDAO.set(randomPojo(OAuth2AccessTokenDO.class)
                .setAccessToken(refreshToken.getRefreshToken()).setExpiresTime(refreshToken.getExpiresTime()));

        // 调用，并回滚
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            oauth2TokenService.removeAdminUserTokens(ImmutableList.of(refreshToken.getUserId()));
            assertNull(oauth2RefreshTokenMapper.selectById(refreshToken.getOauth2RefreshTokenId()));
            status.setRollbackOnly();
        });
        // 断言数据库和缓存都保留原令牌
        assertNotNull(oauth2RefreshTokenMapper.selectById(refreshToken.getOauth2RefreshTokenId()));
        assertNotNull(oauth2AccessTokenRedisDAO.get(refreshToken.getRefreshToken()));
        oauth2AccessTokenRedisDAO.delete(refreshToken.getRefreshToken());
    }

    /**
     * 验证 removeAdminUserTokens 在 cacheCleanupFails 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAdminUserTokens_cacheCleanupFails() {
        // mock 数据（没有关联访问令牌的刷新令牌）
        OAuth2RefreshTokenDO refreshToken = randomPojo(OAuth2RefreshTokenDO.class)
                .setUserType(UserTypeEnum.ADMIN.getValue());
        oauth2RefreshTokenMapper.insert(refreshToken);
        doThrow(new IllegalStateException()).when(oauth2AccessTokenRedisDAO).deleteList(anyCollection());

        AtomicBoolean otherCallbackCalled = new AtomicBoolean();

        // 调用，并断言数据库提交后，缓存异常不影响其他提交回调
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            oauth2TokenService.removeAdminUserTokens(ImmutableList.of(refreshToken.getUserId()));
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public void afterCommit() {
                    otherCallbackCalled.set(true);
                }
            });
        });
        assertTrue(otherCallbackCalled.get());
        assertNull(oauth2RefreshTokenMapper.selectById(refreshToken.getOauth2RefreshTokenId()));
        verify(oauth2AccessTokenRedisDAO, times(2)).deleteList(anyCollection());
    }

    /**
     * 验证 removeAdminUserTokens 在异常分支抛出 IllegalStateException。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveAdminUserTokens_otherCommitCallbackFails() {
        // mock 数据（缓存中的刷新令牌）
        OAuth2RefreshTokenDO refreshToken = randomPojo(OAuth2RefreshTokenDO.class)
                .setUserType(UserTypeEnum.ADMIN.getValue()).setExpiresTime(LocalDateTime.now().plusMinutes(5));
        oauth2RefreshTokenMapper.insert(refreshToken);
        oauth2AccessTokenRedisDAO.set(randomPojo(OAuth2AccessTokenDO.class)
                .setAccessToken(refreshToken.getRefreshToken()).setExpiresTime(refreshToken.getExpiresTime()));

        // 调用，并断言其他提交回调抛错时，令牌缓存仍能清理
        assertThrows(IllegalStateException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                        /**
                         * {@inheritDoc}
                         *
                         * @since 1.0.0
                         */
                        @Override
                        public void afterCommit() {
                            throw new IllegalStateException();
                        }
                    });
                    oauth2TokenService.removeAdminUserTokens(ImmutableList.of(refreshToken.getUserId()));
                }));
        assertNull(oauth2RefreshTokenMapper.selectById(refreshToken.getOauth2RefreshTokenId()));
        assertNull(oauth2AccessTokenRedisDAO.get(refreshToken.getRefreshToken()));
    }

    /**
     * 逐项核对 getAccessTokenPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetAccessTokenPage() {
        OAuth2AccessTokenDO dbAccessToken = randomPojo(OAuth2AccessTokenDO.class, o -> { // 等会查询到
            o.setUserId(10L);
            o.setUserType(1);
            o.setClientId("test_client");
            o.setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        });
        oauth2AccessTokenMapper.insert(dbAccessToken);
        // 测试 userId 不匹配
        oauth2AccessTokenMapper.insert(cloneIgnoreId(dbAccessToken, o -> o.setUserId(20L)));
        // 测试 userType 不匹配
        oauth2AccessTokenMapper.insert(cloneIgnoreId(dbAccessToken, o -> o.setUserType(2)));
        // 测试 userType 不匹配
        oauth2AccessTokenMapper.insert(cloneIgnoreId(dbAccessToken, o -> o.setClientId("it_client")));
        // 测试 expireTime 不匹配
        oauth2AccessTokenMapper.insert(cloneIgnoreId(dbAccessToken, o -> o.setExpiresTime(LocalDateTimeUtil.now().minusDays(1))));
        OAuth2AccessTokenPageReqVO reqVO = new OAuth2AccessTokenPageReqVO();
        reqVO.setUserId(10L);
        reqVO.setUserType(1);
        reqVO.setClientId("test");

        PageResult<OAuth2AccessTokenDO> pageResult = oauth2TokenService.getAccessTokenPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbAccessToken, pageResult.getList().get(0));
    }


    /**
     * 防止复用测试线程时沿用上一个用例的租户身份。
     *
     * @since 1.0.0
     */
    @AfterEach
    void clearTenant() {
        TenantContextHolder.clear();
    }

    /**
     * 跨租户使用刷新令牌应在签发或撤销任何令牌之前失败。
     *
     * @since 1.0.0
     */
    @Test
    void rejectAnotherTenantsRefreshToken() {
        OAuth2RefreshTokenDO saved = randomPojo(OAuth2RefreshTokenDO.class);
        saved.setTenantId(21L);
        oauth2RefreshTokenMapper.insert(saved);
        TenantContextHolder.setTenantId(22L);
        assertServiceException(() -> oauth2TokenService.refreshAccessToken(saved.getRefreshToken(), saved.getClientId()),
                new ErrorCode(400, "无效的刷新令牌"));
        assertNotNull(oauth2RefreshTokenMapper.selectById(saved.getOauth2RefreshTokenId()));
    }
}
