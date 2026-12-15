package com.ruoyi.system.oauth2.service;

import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.oauth2.model.vo.client.OAuth2ClientPageReqVO;
import com.ruoyi.system.oauth2.model.vo.client.OAuth2ClientSaveReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import com.ruoyi.system.oauth2.mapper.OAuth2ClientMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

/**
 * {@link OAuth2ClientServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(OAuth2ClientServiceImpl.class)
public class OAuth2ClientServiceImplTest extends BaseDbUnitTest {

    /**
     * OAuth2客户端服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2ClientServiceImpl oauth2ClientService;

    /**
     * OAuth2 客户端数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2ClientMapper oauth2ClientMapper;

    /**
     * 验证 createOAuth2Client 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateOAuth2Client_success() {
        OAuth2ClientSaveReqVO reqVO = randomPojo(OAuth2ClientSaveReqVO.class,
                o -> o.setLogo(randomString()))
                .setId(null); // 防止 id 被赋值

        Long oauth2ClientId = oauth2ClientService.createOAuth2Client(reqVO);
        assertNotNull(oauth2ClientId);
        OAuth2ClientDO oAuth2Client = oauth2ClientMapper.selectById(oauth2ClientId);
        assertPojoEquals(reqVO, oAuth2Client, "id");
    }

    /**
     * 验证 updateOAuth2Client 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateOAuth2Client_success() {
        OAuth2ClientDO dbOAuth2Client = randomPojo(OAuth2ClientDO.class);
        oauth2ClientMapper.insert(dbOAuth2Client);// @Sql: 先插入出一条存在的数据
        OAuth2ClientSaveReqVO reqVO = randomPojo(OAuth2ClientSaveReqVO.class, o -> {
            o.setId(dbOAuth2Client.getOauth2ClientId()); // 设置更新的 ID
            o.setLogo(randomString());
        });

        oauth2ClientService.updateOAuth2Client(reqVO);
        OAuth2ClientDO oAuth2Client = oauth2ClientMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, oAuth2Client);
    }

    /**
     * 验证 updateOAuth2Client 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateOAuth2Client_notExists() {
        OAuth2ClientSaveReqVO reqVO = randomPojo(OAuth2ClientSaveReqVO.class);

        assertServiceException(() -> oauth2ClientService.updateOAuth2Client(reqVO), OAUTH2_CLIENT_NOT_EXISTS);
    }

    /**
     * 验证 deleteOAuth2Client 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteOAuth2Client_success() {
        OAuth2ClientDO dbOAuth2Client = randomPojo(OAuth2ClientDO.class);
        oauth2ClientMapper.insert(dbOAuth2Client);// @Sql: 先插入出一条存在的数据
        Long id = dbOAuth2Client.getOauth2ClientId();

        oauth2ClientService.deleteOAuth2Client(id);
        assertNull(oauth2ClientMapper.selectById(id));
    }

    /**
     * 验证 deleteOAuth2Client 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteOAuth2Client_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> oauth2ClientService.deleteOAuth2Client(id), OAUTH2_CLIENT_NOT_EXISTS);
    }

    /**
     * 验证 validateClientIdExists 在 withId 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateClientIdExists_withId() {
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("tudou");
        oauth2ClientMapper.insert(client);
        Long id = randomLongId();
        String clientId = "tudou";

        // 调用，不会报错
        assertServiceException(() -> oauth2ClientService.validateClientIdExists(id, clientId), OAUTH2_CLIENT_EXISTS);
    }

    /**
     * 验证 validateClientIdExists 在 noId 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateClientIdExists_noId() {
        OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("tudou");
        oauth2ClientMapper.insert(client);
        String clientId = "tudou";

        // 调用，不会报错
        assertServiceException(() -> oauth2ClientService.validateClientIdExists(null, clientId), OAUTH2_CLIENT_EXISTS);
    }

    /**
     * 逐项核对 getOAuth2Client 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetOAuth2Client() {
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class);
        oauth2ClientMapper.insert(clientDO);
        Long id = clientDO.getOauth2ClientId();

        OAuth2ClientDO dbClientDO = oauth2ClientService.getOAuth2Client(id);
        assertPojoEquals(clientDO, dbClientDO);
    }

    /**
     * 逐项核对 getOAuth2ClientFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetOAuth2ClientFromCache() {
        OAuth2ClientDO clientDO = randomPojo(OAuth2ClientDO.class);
        oauth2ClientMapper.insert(clientDO);
        String clientId = clientDO.getClientId();

        OAuth2ClientDO dbClientDO = oauth2ClientService.getOAuth2ClientFromCache(clientId);
        assertPojoEquals(clientDO, dbClientDO);
    }

    /**
     * 逐项核对 getOAuth2ClientPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetOAuth2ClientPage() {
        OAuth2ClientDO dbOAuth2Client = randomPojo(OAuth2ClientDO.class, o -> { // 等会查询到
            o.setName("潜龙");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        oauth2ClientMapper.insert(dbOAuth2Client);
        // 测试 name 不匹配
        oauth2ClientMapper.insert(cloneIgnoreId(dbOAuth2Client, o -> o.setName("凤凰")));
        // 测试 status 不匹配
        oauth2ClientMapper.insert(cloneIgnoreId(dbOAuth2Client, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        OAuth2ClientPageReqVO reqVO = new OAuth2ClientPageReqVO();
        reqVO.setName("龙");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        PageResult<OAuth2ClientDO> pageResult = oauth2ClientService.getOAuth2ClientPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbOAuth2Client, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 validOAuthClientFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidOAuthClientFromCache() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(OAuth2ClientServiceImpl.class)))
                    .thenReturn(oauth2ClientService);

            OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("default")
                    .setStatus(CommonStatusEnum.ENABLE.getStatus());
            oauth2ClientMapper.insert(client);
            OAuth2ClientDO client02 = randomPojo(OAuth2ClientDO.class).setClientId("disable")
                    .setStatus(CommonStatusEnum.DISABLE.getStatus());
            oauth2ClientMapper.insert(client02);

            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache(randomString(),
                    null, null, null, null), OAUTH2_CLIENT_NOT_EXISTS);
            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("disable",
                    null, null, null, null), OAUTH2_CLIENT_DISABLE);
            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("default",
                    randomString(), null, null, null), OAUTH2_CLIENT_CLIENT_SECRET_ERROR);
            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("default",
                    null, randomString(), null, null), OAUTH2_CLIENT_AUTHORIZED_GRANT_TYPE_NOT_EXISTS);
            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("default",
                    null, null, Collections.singleton(randomString()), null), OAUTH2_CLIENT_SCOPE_OVER);
            assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("default",
                    null, null, null, "test"), OAUTH2_CLIENT_REDIRECT_URI_NOT_MATCH, "test");
            // 成功调用（1：参数完整）
            OAuth2ClientDO result = oauth2ClientService.validOAuthClientFromCache(client.getClientId(), client.getSecret(),
                    client.getAuthorizedGrantTypes().get(0), client.getScopes(), client.getRedirectUris().get(0));
            assertPojoEquals(client, result);
            // 成功调用（2：只有 clientId 参数）
            result = oauth2ClientService.validOAuthClientFromCache(client.getClientId());
            assertPojoEquals(client, result);
        }
    }

    /**
     * 逐项核对 validOAuthClientFromCache 在 redirectUriExactMatch 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidOAuthClientFromCache_redirectUriExactMatch() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(OAuth2ClientServiceImpl.class)))
                    .thenReturn(oauth2ClientService);

            OAuth2ClientDO client = randomPojo(OAuth2ClientDO.class).setClientId("default")
                    .setStatus(CommonStatusEnum.ENABLE.getStatus())
                    .setRedirectUris(Arrays.asList("https://sso.iocoder.cn", "https://www.iocoder.cn/callback"));
            oauth2ClientMapper.insert(client);

            // 成功调用：与注册的回调地址完全一致
            assertPojoEquals(client, oauth2ClientService.validOAuthClientFromCache("default",
                    null, null, null, "https://sso.iocoder.cn"));
            assertPojoEquals(client, oauth2ClientService.validOAuthClientFromCache("default",
                    null, null, null, "https://www.iocoder.cn/callback"));
            // 失败调用：host 前缀、userinfo、端口、路径、query、fragment 等混淆
            for (String redirectUri : Arrays.asList(
                    "https://sso.iocoder.cn.evil.com",
                    "https://sso.iocoder.cn@evil.com",
                    "https://sso.iocoder.cn:8443",
                    "https://sso.iocoder.cn/",
                    "https://sso.iocoder.cn/evil",
                    "https://www.iocoder.cn/callback/../evil",
                    "https://www.iocoder.cn/callbackx",
                    "https://www.iocoder.cn/callback?next=https://evil.com",
                    "https://www.iocoder.cn/callback#evil",
                    "HTTPS://WWW.IOCODER.CN/callback")) {
                assertServiceException(() -> oauth2ClientService.validOAuthClientFromCache("default",
                        null, null, null, redirectUri), OAUTH2_CLIENT_REDIRECT_URI_NOT_MATCH, redirectUri);
            }
        }
    }

}
