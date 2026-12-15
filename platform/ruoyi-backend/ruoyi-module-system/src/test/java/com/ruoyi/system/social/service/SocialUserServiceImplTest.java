package com.ruoyi.system.social.service;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserRespDTO;
import com.ruoyi.system.social.model.vo.user.SocialUserPageReqVO;
import com.ruoyi.system.social.model.entity.SocialUserBindDO;
import com.ruoyi.system.social.model.entity.SocialUserDO;
import com.ruoyi.system.social.mapper.SocialUserBindMapper;
import com.ruoyi.system.social.mapper.SocialUserMapper;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import jakarta.annotation.Resource;
import me.zhyd.oauth.model.AuthUser;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static cn.hutool.core.util.RandomUtil.randomLong;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.json.JsonUtils.toJsonString;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.SOCIAL_USER_NOT_FOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link SocialUserServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(SocialUserServiceImpl.class)
public class SocialUserServiceImplTest extends BaseDbUnitTest {

    /**
     * 第三方用户服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialUserServiceImpl socialUserService;

    /**
     * 第三方用户数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialUserMapper socialUserMapper;
    /**
     * 第三方用户绑定数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialUserBindMapper socialUserBindMapper;

    /**
     * 模拟社交应用服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SocialClientService socialClientService;

    /**
     * 逐项核对 getSocialUserList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialUserList() {
        Long userId = 1L;
        Integer userType = UserTypeEnum.ADMIN.getValue();
        // mock 获得社交用户
        SocialUserDO socialUser = randomPojo(SocialUserDO.class).setType(SocialTypeEnum.GITEE.getType());
        socialUserMapper.insert(socialUser); // 可被查到
        socialUserMapper.insert(randomPojo(SocialUserDO.class)); // 不可被查到
        // mock 获得绑定
        socialUserBindMapper.insert(randomPojo(SocialUserBindDO.class) // 可被查询到
                .setUserId(userId).setUserType(userType).setSocialType(SocialTypeEnum.GITEE.getType())
                .setSocialUserId(socialUser.getSocialUserId()));
        socialUserBindMapper.insert(randomPojo(SocialUserBindDO.class) // 不可被查询到
                .setUserId(2L).setUserType(userType).setSocialType(SocialTypeEnum.DINGTALK.getType()));

        List<SocialUserDO> result = socialUserService.getSocialUserList(userId, userType);
        assertEquals(1, result.size());
        assertPojoEquals(socialUser, result.get(0));
    }

    /**
     * 核对 bindSocialUser 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBindSocialUser() {
        SocialUserBindReqDTO reqDTO = new SocialUserBindReqDTO()
                .setUserId(1L).setUserType(UserTypeEnum.ADMIN.getValue())
                .setSocialType(SocialTypeEnum.GITEE.getType()).setCode("test_code").setState("test_state");
        // mock 数据：获得社交用户
        SocialUserDO socialUser = randomPojo(SocialUserDO.class).setType(reqDTO.getSocialType())
                .setCode(reqDTO.getCode()).setState(reqDTO.getState());
        socialUserMapper.insert(socialUser);
        // mock 数据：用户可能之前已经绑定过该社交类型
        socialUserBindMapper.insert(randomPojo(SocialUserBindDO.class).setUserId(1L).setUserType(UserTypeEnum.ADMIN.getValue())
                .setSocialType(SocialTypeEnum.GITEE.getType()).setSocialUserId(-1L));
        // mock 数据：社交用户可能之前绑定过别的用户
        socialUserBindMapper.insert(randomPojo(SocialUserBindDO.class).setUserType(UserTypeEnum.ADMIN.getValue())
                .setSocialType(SocialTypeEnum.GITEE.getType()).setSocialUserId(socialUser.getSocialUserId()));

        String openid = socialUserService.bindSocialUser(reqDTO);
        List<SocialUserBindDO> socialUserBinds = socialUserBindMapper.selectList();
        assertEquals(1, socialUserBinds.size());
        assertEquals(socialUser.getOpenid(), openid);
    }

    /**
     * 验证 unbindSocialUser 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUnbindSocialUser_success() {
        Long userId = 1L;
        Integer userType = UserTypeEnum.ADMIN.getValue();
        Integer type = SocialTypeEnum.GITEE.getType();
        String openid = "test_openid";
        // mock 数据：社交用户
        SocialUserDO socialUser = randomPojo(SocialUserDO.class).setType(type).setOpenid(openid);
        socialUserMapper.insert(socialUser);
        // mock 数据：社交绑定关系
        SocialUserBindDO socialUserBind = randomPojo(SocialUserBindDO.class).setUserType(userType)
                .setUserId(userId).setSocialType(type);
        socialUserBindMapper.insert(socialUserBind);

        socialUserService.unbindSocialUser(userId, userType, type, openid);
        assertEquals(0, socialUserBindMapper.selectCount(null).intValue());
    }

    /**
     * 验证 unbindSocialUser 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUnbindSocialUser_notFound() {
        assertServiceException(
                () -> socialUserService.unbindSocialUser(randomLong(), UserTypeEnum.ADMIN.getValue(),
                        SocialTypeEnum.GITEE.getType(), "test_openid"),
                SOCIAL_USER_NOT_FOUND);
    }

    /**
     * 核对 getSocialUser 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialUser() {
        Integer userType = UserTypeEnum.ADMIN.getValue();
        Integer type = SocialTypeEnum.GITEE.getType();
        String code = "tudou";
        String state = "yuanma";
        // mock 社交用户
        SocialUserDO socialUserDO = randomPojo(SocialUserDO.class).setType(type).setCode(code).setState(state);
        socialUserMapper.insert(socialUserDO);
        // mock 社交用户的绑定
        Long userId = randomLong();
        SocialUserBindDO socialUserBind = randomPojo(SocialUserBindDO.class).setUserType(userType).setUserId(userId)
                .setSocialType(type).setSocialUserId(socialUserDO.getSocialUserId());
        socialUserBindMapper.insert(socialUserBind);

        SocialUserRespDTO socialUser = socialUserService.getSocialUserByCode(userType, type, code, state, null);
        assertEquals(userId, socialUser.getUserId());
        assertEquals(socialUserDO.getOpenid(), socialUser.getOpenid());
    }

    /**
     * 验证 authSocialUser 目标已存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_exists() {
        Integer socialType = SocialTypeEnum.GITEE.getType();
        Integer userType = randomEle(SocialTypeEnum.values()).getType();
        String code = "tudou";
        String state = "yuanma";
        SocialUserDO socialUser = randomPojo(SocialUserDO.class).setType(socialType).setCode(code).setState(state);
        socialUserMapper.insert(socialUser);

        SocialUserDO result = socialUserService.authSocialUser(socialType, userType, code, state, null);
        assertPojoEquals(socialUser, result);
    }

    /**
     * 逐项核对 authSocialUser 在 notNull 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_notNull() {
        SocialUserDO socialUser = randomPojo(SocialUserDO.class,
                o -> o.setType(SocialTypeEnum.GITEE.getType()).setCode("tudou").setState("yuanma"));
        socialUserMapper.insert(socialUser);
        Integer socialType = SocialTypeEnum.GITEE.getType();
        Integer userType = randomEle(SocialTypeEnum.values()).getType();
        String code = "tudou";
        String state = "yuanma";

        SocialUserDO result = socialUserService.authSocialUser(socialType, userType, code, state, null);
        assertPojoEquals(socialUser, result);
    }

    /**
     * 核对 authSocialUser 在 insert 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_insert() {
        Integer socialType = SocialTypeEnum.GITEE.getType();
        Integer userType = randomEle(SocialTypeEnum.values()).getType();
        String code = "tudou";
        String state = "yuanma";
        AuthUser authUser = randomPojo(AuthUser.class);
        when(socialClientService.getAuthUser(eq(socialType), eq(userType), eq(code), eq(state), isNull())).thenReturn(authUser);

        SocialUserDO result = socialUserService.authSocialUser(socialType, userType, code, state, null);
        assertBindSocialUser(socialType, result, authUser);
        assertEquals(code, result.getCode());
        assertEquals(state, result.getState());
    }

    /**
     * 核对 authSocialUser 在 update 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testAuthSocialUser_update() {
        Integer socialType = SocialTypeEnum.GITEE.getType();
        Integer userType = randomEle(SocialTypeEnum.values()).getType();
        String code = "tudou";
        String state = "yuanma";
        socialUserMapper.insert(randomPojo(SocialUserDO.class).setType(socialType).setOpenid("test_openid"));
        AuthUser authUser = randomPojo(AuthUser.class);
        when(socialClientService.getAuthUser(eq(socialType), eq(userType), eq(code), eq(state), isNull())).thenReturn(authUser);

        SocialUserDO result = socialUserService.authSocialUser(socialType, userType, code, state, null);
        assertBindSocialUser(socialType, result, authUser);
        assertEquals(code, result.getCode());
        assertEquals(state, result.getState());
    }

    /**
     * 验证 getAuthUser 在 redirectUriAndAutoBind 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSocialLogin_redirectUriAndAutoBind() {
        // 准备参数：会员 QQ 登录，回调地址由登录请求带回
        Integer socialType = SocialTypeEnum.QQ.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        String code = "tudou";
        String state = "yuanma";
        String redirectUri = "https://cms.test/portal/social-login";
        // mock 方法：换取令牌时传入同一个回调地址
        AuthUser authUser = randomPojo(AuthUser.class);
        when(socialClientService.getAuthUser(eq(socialType), eq(userType), eq(code), eq(state), eq(redirectUri)))
                .thenReturn(authUser);

        // 调用：未绑定时，先按授权码获取社交用户，再用同一授权码自动绑定新会员
        SocialUserRespDTO socialUser = socialUserService.getSocialUserByCode(userType, socialType, code, state, redirectUri);
        assertNull(socialUser.getUserId());
        String openid = socialUserService.bindSocialUser(
                new SocialUserBindReqDTO(100L, userType, socialType, code, state, redirectUri));

        // 断言：绑定命中 DB 中保存的 code + state，只换取一次令牌
        assertEquals(authUser.getUuid(), openid);
        verify(socialClientService, times(1)).getAuthUser(any(), any(), any(), any(), any());
        SocialUserDO dbSocialUser = socialUserMapper.selectByTypeAndOpenid(socialType, authUser.getUuid());
        assertEquals(100L, socialUserBindMapper.selectByUserTypeAndSocialUserId(userType, dbSocialUser.getSocialUserId()).getUserId());
    }

    /**
     * 核对 bindSocialUser 在 redirectUri 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBindSocialUser_redirectUri() {
        // 准备参数：已登录会员直接绑定微博，回调地址由绑定请求带回
        Integer socialType = SocialTypeEnum.WEIBO.getType();
        Integer userType = UserTypeEnum.MEMBER.getValue();
        String redirectUri = "https://cms.test/portal/social-login";
        AuthUser authUser = randomPojo(AuthUser.class);
        when(socialClientService.getAuthUser(eq(socialType), eq(userType), eq("C1"), eq("S1"), eq(redirectUri)))
                .thenReturn(authUser);

        String openid = socialUserService.bindSocialUser(
                new SocialUserBindReqDTO(100L, userType, socialType, "C1", "S1", redirectUri));
        // 断言：换取令牌使用绑定请求的回调地址
        assertEquals(authUser.getUuid(), openid);
    }

    /**
     * 核对绑定第三方用户。
     *
     * @param type 类型
     * @param socialUser 社交（三方）用户
     * @param authUser 认证用户
     * @since 1.0.0
     */
    private void assertBindSocialUser(Integer type, SocialUserDO socialUser, AuthUser authUser) {
        assertEquals(authUser.getToken().getAccessToken(), socialUser.getToken());
        assertEquals(toJsonString(authUser.getToken()), socialUser.getRawTokenInfo());
        assertEquals(authUser.getNickname(), socialUser.getNickname());
        assertEquals(authUser.getAvatar(), socialUser.getAvatar());
        assertEquals(toJsonString(authUser.getRawUserInfo()), socialUser.getRawUserInfo());
        assertEquals(type, socialUser.getType());
        assertEquals(authUser.getUuid(), socialUser.getOpenid());
    }

    /**
     * 逐项核对 getSocialUser 在 id 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialUser_id() {
        SocialUserDO socialUserDO = randomPojo(SocialUserDO.class);
        socialUserMapper.insert(socialUserDO);
        // 参数准备
        Long id = socialUserDO.getSocialUserId();

        SocialUserDO dbSocialUserDO = socialUserService.getSocialUser(id);
        assertPojoEquals(socialUserDO, dbSocialUserDO);
    }

    /**
     * 逐项核对 getSocialUserPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSocialUserPage() {
        SocialUserDO dbSocialUser = randomPojo(SocialUserDO.class, o -> { // 等会查询到
            o.setType(SocialTypeEnum.GITEE.getType());
            o.setNickname("芋艿");
            o.setOpenid("ruoyiyuanma");
            o.setCreateTime(buildTime(2020, 1, 15));
        });
        socialUserMapper.insert(dbSocialUser);
        // 测试 type 不匹配
        socialUserMapper.insert(cloneIgnoreId(dbSocialUser, o -> o.setType(SocialTypeEnum.DINGTALK.getType())));
        // 测试 nickname 不匹配
        socialUserMapper.insert(cloneIgnoreId(dbSocialUser, o -> o.setNickname(randomString())));
        // 测试 openid 不匹配
        socialUserMapper.insert(cloneIgnoreId(dbSocialUser, o -> o.setOpenid("java")));
        // 测试 createTime 不匹配
        socialUserMapper.insert(cloneIgnoreId(dbSocialUser, o -> o.setCreateTime(buildTime(2020, 1, 21))));
        SocialUserPageReqVO reqVO = new SocialUserPageReqVO();
        reqVO.setType(SocialTypeEnum.GITEE.getType());
        reqVO.setNickname("芋");
        reqVO.setOpenid("ruoyi");
        reqVO.setCreateTime(buildBetweenTime(2020, 1, 10, 2020, 1, 20));

        PageResult<SocialUserDO> pageResult = socialUserService.getSocialUserPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbSocialUser, pageResult.getList().get(0));
    }

}
