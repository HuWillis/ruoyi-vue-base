package com.ruoyi.system.oauth2.service;

import cn.hutool.core.util.RandomUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import com.ruoyi.system.oauth2.mapper.OAuth2CodeMapper;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.OAUTH2_CODE_EXPIRE;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.OAUTH2_CODE_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

/**
 * {@link OAuth2CodeServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(OAuth2CodeServiceImpl.class)
class OAuth2CodeServiceImplTest extends BaseDbUnitTest {

    /**
     * OAuth2编码服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2CodeServiceImpl oauth2CodeService;

    /**
     * OAuth2编码数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2CodeMapper oauth2CodeMapper;

    /**
     * 验证 createAuthorizationCode 的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateAuthorizationCode() {
        Long userId = randomLongId();
        Integer userType = RandomUtil.randomEle(UserTypeEnum.values()).getValue();
        String clientId = randomString();
        List<String> scopes = Lists.newArrayList("read", "write");
        String redirectUri = randomString();
        String state = randomString();
        LocalDateTime now = LocalDateTime.now().withNano(0);

        OAuth2CodeDO codeDO;
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class, CALLS_REAL_METHODS)) {
            mockedTime.when(LocalDateTime::now).thenReturn(now);
            codeDO = oauth2CodeService.createAuthorizationCode(userId, userType, clientId,
                    scopes, redirectUri, state);
        }
        OAuth2CodeDO dbCodeDO = oauth2CodeMapper.selectByCode(codeDO.getCode());
        assertPojoEquals(codeDO, dbCodeDO, "createTime", "updateTime", "deleted", "tenantId");
        assertEquals(0L, dbCodeDO.getTenantId());
        assertEquals(userId, codeDO.getUserId());
        assertEquals(userType, codeDO.getUserType());
        assertEquals(clientId, codeDO.getClientId());
        assertEquals(scopes, codeDO.getScopes());
        assertEquals(redirectUri, codeDO.getRedirectUri());
        assertEquals(state, codeDO.getState());
        assertEquals(now.plusMinutes(5), codeDO.getExpiresTime());
        assertFalse(DateUtils.isExpired(codeDO.getExpiresTime()));
    }

    /**
     * 验证 consumeAuthorizationCode 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testConsumeAuthorizationCode_null() {
        assertServiceException(() -> oauth2CodeService.consumeAuthorizationCode(randomString()),
                OAUTH2_CODE_NOT_EXISTS);
    }

    /**
     * 验证 consumeAuthorizationCode 在 expired 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testConsumeAuthorizationCode_expired() {
        String code = "test_code";
        OAuth2CodeDO codeDO = randomPojo(OAuth2CodeDO.class).setCode(code)
                .setExpiresTime(LocalDateTime.now().minusDays(1));
        oauth2CodeMapper.insert(codeDO);

        assertServiceException(() -> oauth2CodeService.consumeAuthorizationCode(code),
                OAUTH2_CODE_EXPIRE);
    }

    /**
     * 验证 consumeAuthorizationCode 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testConsumeAuthorizationCode_success() {
        String code = "test_code";
        OAuth2CodeDO codeDO = randomPojo(OAuth2CodeDO.class).setCode(code)
                .setExpiresTime(LocalDateTime.now().plusDays(1).withNano(0));
        oauth2CodeMapper.insert(codeDO);

        OAuth2CodeDO result = oauth2CodeService.consumeAuthorizationCode(code);
        assertPojoEquals(codeDO, result);
        assertNull(oauth2CodeMapper.selectByCode(code));
    }

}
