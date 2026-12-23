package com.ruoyi.system.user.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.config.api.ConfigApi;
import com.ruoyi.infra.file.api.FileApi;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdatePasswordReqVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdateReqVO;
import com.ruoyi.system.user.model.vo.UserImportExcelVO;
import com.ruoyi.system.user.model.vo.UserImportRespVO;
import com.ruoyi.system.user.model.vo.UserPageReqVO;
import com.ruoyi.system.user.model.vo.UserSaveReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.dept.model.entity.UserPostDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.dept.mapper.UserPostMapper;
import com.ruoyi.system.user.mapper.AdminUserMapper;
import com.ruoyi.system.common.model.SexEnum;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataApiImpl;
import com.ruoyi.system.dict.service.DictDataServiceImpl;
import com.ruoyi.system.dict.service.DictTypeServiceImpl;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.user.messaging.producer.AdminUserProducer;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.dept.service.PostService;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.tenant.service.TenantService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static com.ruoyi.system.user.service.AdminUserServiceImpl.USER_INIT_PASSWORD_KEY;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.assertj.core.util.Lists.newArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 AdminUserServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({AdminUserServiceImpl.class, DictDataApiImpl.class, DictDataServiceImpl.class,
        DictTypeServiceImpl.class, DictCatalog.class})
public class AdminUserServiceImplTest extends BaseDbUnitTest {

    /**
     * 用户服务。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserServiceImpl userService;

    /**
     * 后台用户数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserMapper userMapper;
    /**
     * 用户岗位数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private UserPostMapper userPostMapper;

    /**
     * 模拟部门服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DeptService deptService;
    /**
     * 模拟岗位服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PostService postService;
    /**
     * 模拟权限服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PermissionService permissionService;
    /**
     * 模拟角色服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private RoleService roleService;
    /**
     * 密码编码器。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PasswordEncoder passwordEncoder;
    /**
     * 模拟租户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantService tenantService;
    /**
     * 模拟文件跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private FileApi fileApi;
    /**
     * 模拟参数配置跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private ConfigApi configApi;
    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private OAuth2TokenService oauth2TokenService;
    /**
     * 后台用户生产者。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminUserProducer adminUserProducer;

    /**
     * 在用例运行前准备测试环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void before() {
        // mock 初始化密码
        when(configApi.getConfigValueByKey(USER_INIT_PASSWORD_KEY)).thenReturn("ruoyiyuanma");
    }

    /**
     * 验证 handle 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreatUser_success() {
        UserSaveReqVO reqVO = randomPojo(UserSaveReqVO.class, o -> {
            o.setSex(SexEnum.FEMALE.getSex());
            o.setMobile(randomString());
            o.setPostIds(asSet(1L, 2L));
        }).setId(123L); // 客户端的编号不能覆盖服务端的雪花主键
        // mock 账户额度充足
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setAccountCount(1));
        doNothing().when(tenantService).handleTenantInfo(argThat(handler -> {
            handler.handle(tenant);
            return true;
        }));
        // mock deptService 的方法
        DeptDO dept = randomPojo(DeptDO.class, o -> {
            o.setDeptId(reqVO.getDeptId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        when(deptService.getDept(eq(dept.getDeptId()))).thenReturn(dept);
        // mock postService 的方法
        List<PostDO> posts = CollectionUtils.convertList(reqVO.getPostIds(), postId ->
                randomPojo(PostDO.class, o -> {
                    o.setPostId(postId);
                    o.setStatus(CommonStatusEnum.ENABLE.getStatus());
                }));
        when(postService.getPostList(eq(reqVO.getPostIds()), isNull())).thenReturn(posts);
        // mock passwordEncoder 的方法
        when(passwordEncoder.encode(eq(reqVO.getPassword()))).thenReturn("ruoyiyuanma");

        Long userId = userService.createUser(reqVO);
        assertTrue(userId > 9_007_199_254_740_991L);
        AdminUserDO user = userMapper.selectById(userId);
        assertPojoEquals(reqVO, user, "password", "id");
        assertEquals("ruoyiyuanma", user.getPassword());
        assertEquals(CommonStatusEnum.ENABLE.getStatus(), user.getStatus());
        // 断言关联岗位
        List<UserPostDO> userPosts = userPostMapper.selectListByUserId(user.getUserId());
        assertEquals(1L, userPosts.get(0).getPostId());
        assertEquals(2L, userPosts.get(1).getPostId());
    }

    /**
     * 验证 handle 在 max 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreatUser_max() {
        UserSaveReqVO reqVO = randomPojo(UserSaveReqVO.class);
        // mock 账户额度不足
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setAccountCount(-1));
        doNothing().when(tenantService).handleTenantInfo(argThat(handler -> {
            handler.handle(tenant);
            return true;
        }));

        assertServiceException(() -> userService.createUser(reqVO), USER_COUNT_MAX, -1);
    }

    /**
     * 验证 updateUser 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUser_success() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setPostIds(asSet(1L, 2L)));
        userMapper.insert(dbUser);
        userPostMapper.insert(new UserPostDO().setUserId(dbUser.getUserId()).setPostId(1L));
        userPostMapper.insert(new UserPostDO().setUserId(dbUser.getUserId()).setPostId(2L));
        UserSaveReqVO reqVO = randomPojo(UserSaveReqVO.class, o -> {
            o.setId(dbUser.getUserId());
            o.setSex(SexEnum.FEMALE.getSex());
            o.setMobile(randomString());
            o.setPostIds(asSet(2L, 3L));
        });
        // mock deptService 的方法
        DeptDO dept = randomPojo(DeptDO.class, o -> {
            o.setDeptId(reqVO.getDeptId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        when(deptService.getDept(eq(dept.getDeptId()))).thenReturn(dept);
        // mock postService 的方法
        List<PostDO> posts = CollectionUtils.convertList(reqVO.getPostIds(), postId ->
                randomPojo(PostDO.class, o -> {
                    o.setPostId(postId);
                    o.setStatus(CommonStatusEnum.ENABLE.getStatus());
                }));
        when(postService.getPostList(eq(reqVO.getPostIds()), isNull())).thenReturn(posts);

        userService.updateUser(reqVO);
        AdminUserDO user = userMapper.selectById(reqVO.getId());
        assertPojoEquals(reqVO, user, "password");
        // 断言关联岗位
        List<UserPostDO> userPosts = userPostMapper.selectListByUserId(user.getUserId());
        assertEquals(2L, userPosts.get(0).getPostId());
        assertEquals(3L, userPosts.get(1).getPostId());

        // 只改资料时，详情的岗位快照与按岗位查人必须一致。
        userService.updateUser(reqVO.setPostIds(null));
        assertEquals(asSet(2L, 3L), userMapper.selectById(reqVO.getId()).getPostIds());
        assertEquals(2, userPostMapper.selectListByUserId(reqVO.getId()).size());
        userService.updateUser(reqVO.setPostIds(Collections.emptySet()));
        assertTrue(userMapper.selectById(reqVO.getId()).getPostIds().isEmpty());
        assertTrue(userPostMapper.selectListByUserId(reqVO.getId()).isEmpty());
    }

    /**
     * 核对 updateUserLogin 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserLogin() {
        AdminUserDO user = randomAdminUserDO(o -> o.setLoginDate(null));
        userMapper.insert(user);
        Long id = user.getUserId();
        String loginIp = randomString();

        userService.updateUserLogin(id, loginIp);
        AdminUserDO dbUser = userMapper.selectById(id);
        assertEquals(loginIp, dbUser.getLoginIp());
        assertNotNull(dbUser.getLoginDate());
    }

    /**
     * 验证 updateUserProfile 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserProfile_success() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();
        UserProfileUpdateReqVO reqVO = randomPojo(UserProfileUpdateReqVO.class, o -> {
            o.setMobile(randomString());
            o.setSex(SexEnum.FEMALE.getSex());
            o.setAvatar(randomURL());
        });

        userService.updateUserProfile(userId, reqVO);
        AdminUserDO user = userMapper.selectById(userId);
        assertPojoEquals(reqVO, user);
    }

    /**
     * 验证 updateUserPassword 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserPassword_success() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setPassword("encode:tudou"));
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();
        UserProfileUpdatePasswordReqVO reqVO = randomPojo(UserProfileUpdatePasswordReqVO.class, o -> {
            o.setOldPassword("tudou");
            o.setNewPassword("yuanma");
        });
        when(passwordEncoder.encode(anyString())).then(
                (Answer<String>) invocationOnMock -> "encode:" + invocationOnMock.getArgument(0));
        when(passwordEncoder.matches(eq(reqVO.getOldPassword()), eq(dbUser.getPassword()))).thenReturn(true);

        userService.updateUserPassword(userId, reqVO);
        AdminUserDO user = userMapper.selectById(userId);
        assertEquals("encode:yuanma", user.getPassword());
    }

    /**
     * 验证 insert 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserPassword02_success() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();
        String password = "ruoyi";
        when(passwordEncoder.encode(anyString())).then(
                (Answer<String>) invocationOnMock -> "encode:" + invocationOnMock.getArgument(0));

        userService.updateUserPassword(userId, password);
        AdminUserDO user = userMapper.selectById(userId);
        assertEquals("encode:" + password, user.getPassword());
    }

    /**
     * 核对 updateUserStatus 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserStatus() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();
        Integer status = CommonStatusEnum.DISABLE.getStatus();

        userService.updateUserStatus(userId, status);
        AdminUserDO user = userMapper.selectById(userId);
        assertEquals(status, user.getStatus());
        verify(oauth2TokenService).removeAdminUserTokens(Collections.singletonList(userId));
    }

    /**
     * 验证 updateUserStatus 在异常分支抛出 IllegalStateException。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserStatus_tokenRemovalFails() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        userMapper.insert(dbUser);
        doThrow(new IllegalStateException()).when(oauth2TokenService).removeAdminUserTokens(ImmutableList.of(dbUser.getUserId()));

        // 调用，并断言账号状态回滚
        assertThrows(IllegalStateException.class,
                () -> userService.updateUserStatus(dbUser.getUserId(), CommonStatusEnum.DISABLE.getStatus()));
        assertEquals(CommonStatusEnum.ENABLE.getStatus(), userMapper.selectById(dbUser.getUserId()).getStatus());
    }

    /**
     * 核对 updateUserStatus 在 adminCannotDisable 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserStatus_adminCannotDisable() {
        for (RoleCodeEnum roleCode : new RoleCodeEnum[]{RoleCodeEnum.SUPER_ADMIN, RoleCodeEnum.TENANT_ADMIN}) {
            AdminUserDO dbUser = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
            userMapper.insert(dbUser);
            mockUserRole(dbUser.getUserId(), roleCode);

            assertServiceException(() -> userService.updateUserStatus(dbUser.getUserId(), CommonStatusEnum.DISABLE.getStatus()),
                    USER_ADMIN_NOT_ALLOW_DISABLE);
            assertEquals(CommonStatusEnum.ENABLE.getStatus(), userMapper.selectById(dbUser.getUserId()).getStatus());
        }
        verify(oauth2TokenService, never()).removeAdminUserTokens(anyCollection());
    }

    /**
     * 核对 updateUserStatus 在 adminCanEnable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserStatus_adminCanEnable() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        userMapper.insert(dbUser);
        mockUserRole(dbUser.getUserId(), RoleCodeEnum.TENANT_ADMIN);

        userService.updateUserStatus(dbUser.getUserId(), CommonStatusEnum.ENABLE.getStatus());
        assertEquals(CommonStatusEnum.ENABLE.getStatus(), userMapper.selectById(dbUser.getUserId()).getStatus());
    }

    /**
     * 验证 deleteUser 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUser_success(){
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();

        // 调用数据
        userService.deleteUser(userId);
        // 校验结果
        assertNull(userMapper.selectById(userId));
        // 校验调用次数
        verify(permissionService, times(1)).processUserDeleted(eq(userId));
        verify(oauth2TokenService).removeAdminUserTokens(Collections.singletonList(userId));
    }

    /**
     * 验证 deleteUser 在 adminCannotDelete 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUser_adminCannotDelete() {
        for (RoleCodeEnum roleCode : new RoleCodeEnum[]{RoleCodeEnum.SUPER_ADMIN, RoleCodeEnum.TENANT_ADMIN}) {
            AdminUserDO dbUser = randomAdminUserDO();
            userMapper.insert(dbUser);
            mockUserRole(dbUser.getUserId(), roleCode);

            assertServiceException(() -> userService.deleteUser(dbUser.getUserId()), USER_ADMIN_NOT_ALLOW_DELETE);
            assertNotNull(userMapper.selectById(dbUser.getUserId()));
        }
    }

    /**
     * 核对 deleteUserList 在 adminCannotDelete 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUserList_adminCannotDelete() {
        AdminUserDO ordinaryUser = randomAdminUserDO();
        userMapper.insert(ordinaryUser);
        AdminUserDO adminUser = randomAdminUserDO();
        userMapper.insert(adminUser);
        mockUserRole(adminUser.getUserId(), RoleCodeEnum.TENANT_ADMIN);

        // 调用，并断言整批未删除
        assertServiceException(() -> userService.deleteUserList(ImmutableList.of(ordinaryUser.getUserId(), adminUser.getUserId())),
                USER_ADMIN_NOT_ALLOW_DELETE);
        assertNotNull(userMapper.selectById(ordinaryUser.getUserId()));
        assertNotNull(userMapper.selectById(adminUser.getUserId()));
        verify(oauth2TokenService, never()).removeAdminUserTokens(anyCollection());
    }

    /**
     * 验证 deleteUserList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUserList_success() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long missingUserId = randomLongId();
        userPostMapper.insert(new UserPostDO().setUserId(missingUserId).setPostId(7L));

        userService.deleteUserList(ImmutableList.of(dbUser.getUserId(), missingUserId, dbUser.getUserId()));
        verify(permissionService, never()).processUserDeleted(missingUserId);
        verify(permissionService).processUserDeleted(dbUser.getUserId());
        assertEquals(1, userPostMapper.selectListByUserId(missingUserId).size());
        assertNull(userMapper.selectById(dbUser.getUserId()));
        verify(oauth2TokenService).removeAdminUserTokens(ImmutableList.of(dbUser.getUserId()));
    }

    /**
     * 模拟用户角色。
     *
     * @param userId 用户编号
     * @param roleCode 角色标识枚举
     * @since 1.0.0
     */
    private void mockUserRole(Long userId, RoleCodeEnum roleCode) {
        Long roleId = 100L;
        when(permissionService.getUserRoleIdListByUserId(userId)).thenReturn(asSet(roleId));
        when(roleService.getRoleList(asSet(roleId))).thenReturn(singletonList(
                randomPojo(RoleDO.class, role -> role.setCode(roleCode.getCode()))));
    }

    /**
     * 逐项核对 getUserByUsername 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserByUsername() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        String username = dbUser.getUsername();

        AdminUserDO user = userService.getUserByUsername(username);
        assertPojoEquals(dbUser, user);
    }

    /**
     * 逐项核对 getUserByMobile 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserByMobile() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        String mobile = dbUser.getMobile();

        AdminUserDO user = userService.getUserByMobile(mobile);
        assertPojoEquals(dbUser, user);
    }

    /**
     * 逐项核对 getUserPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserPage() {
        AdminUserDO dbUser = initGetUserPageData();
        UserPageReqVO reqVO = new UserPageReqVO();
        reqVO.setUsername("tu");
        reqVO.setMobile("1560");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCreateTime(buildBetweenTime(2020, 12, 1, 2020, 12, 24));
        reqVO.setDeptId(1L); // 其中，1L 是 2L 的父部门
        List<DeptDO> deptList = newArrayList(randomPojo(DeptDO.class, o -> o.setDeptId(2L)));
        when(deptService.getChildDeptList(eq(reqVO.getDeptId()))).thenReturn(deptList);

        PageResult<AdminUserDO> pageResult = userService.getUserPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbUser, pageResult.getList().get(0));
    }

    /**
     * 初始化 getUserPage 方法的测试数据。
     *
     * @return 管理后台的用户持久化对象
     * @since 1.0.0
     */
    private AdminUserDO initGetUserPageData() {
        AdminUserDO dbUser = randomAdminUserDO(o -> { // 等会查询到
            o.setUsername("tudou");
            o.setMobile("15601691300");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCreateTime(buildTime(2020, 12, 12));
            o.setDeptId(2L);
        });
        userMapper.insert(dbUser);
        // 测试 username 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setUsername("dou")));
        // 测试 mobile 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setMobile("18818260888")));
        // 测试 status 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 createTime 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setCreateTime(buildTime(2020, 11, 11))));
        // 测试 dept 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setDeptId(0L)));
        return dbUser;
    }

    /**
     * 逐项核对 getUser 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUser() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        Long userId = dbUser.getUserId();

        AdminUserDO user = userService.getUser(userId);
        assertPojoEquals(dbUser, user);
    }

    /**
     * 核对 getUserListByDeptIds 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserListByDeptIds() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setDeptId(1L));
        userMapper.insert(dbUser);
        // 测试 deptId 不匹配
        userMapper.insert(cloneIgnoreId(dbUser, o -> o.setDeptId(2L)));
        Collection<Long> deptIds = singleton(1L);

        List<AdminUserDO> list = userService.getUserListByDeptIds(deptIds);
        assertEquals(1, list.size());
        assertEquals(dbUser, list.get(0));
    }

    /**
     * 情况一，校验不通过，导致插入失败。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_01() {
        UserImportExcelVO importUser = randomPojo(UserImportExcelVO.class, o -> {
            o.setEmail(randomEmail());
            o.setMobile(randomMobile());
        });
        // mock 方法，模拟失败
        doThrow(new ServiceException(DEPT_NOT_FOUND)).when(deptService).validateDeptList(any());

        UserImportRespVO respVO = userService.importUserList(newArrayList(importUser), true);
        assertEquals(0, respVO.getCreateUsernames().size());
        assertEquals(0, respVO.getUpdateUsernames().size());
        assertEquals(1, respVO.getFailureUsernames().size());
        assertEquals(DEPT_NOT_FOUND.getMsg(), respVO.getFailureUsernames().get(importUser.getUsername()));
    }

    /**
     * 情况二，不存在，进行插入。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_02() {
        UserImportExcelVO importUser = randomPojo(UserImportExcelVO.class, o -> {
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setSex(SexEnum.FEMALE.getSex());
            o.setEmail(randomEmail());
            o.setMobile(randomMobile());
        });
        // mock deptService 的方法
        DeptDO dept = randomPojo(DeptDO.class, o -> {
            o.setDeptId(importUser.getDeptId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        when(deptService.getDept(eq(dept.getDeptId()))).thenReturn(dept);
        // mock passwordEncoder 的方法
        when(passwordEncoder.encode(eq("ruoyiyuanma"))).thenReturn("java");

        UserImportRespVO respVO = userService.importUserList(newArrayList(importUser), true);
        assertEquals(1, respVO.getCreateUsernames().size());
        AdminUserDO user = userMapper.selectByUsername(respVO.getCreateUsernames().get(0));
        assertPojoEquals(importUser, user);
        assertEquals("java", user.getPassword());
        assertEquals(0, respVO.getUpdateUsernames().size());
        assertEquals(0, respVO.getFailureUsernames().size());
    }

    /** 本批只剩一个名额，超额行失败，更新已有账号不消耗名额。 */
    @Test
    void importRespectsTenantLimit() {
        TenantDO tenant = new TenantDO().setAccountCount(1);
        doAnswer(call -> {
            com.ruoyi.system.tenant.service.handler.TenantInfoHandler handler = call.getArgument(0);
            handler.handle(tenant);
            return null;
        }).when(tenantService).handleTenantInfo(any());
        UserImportExcelVO first = new UserImportExcelVO().setUsername("first").setNickname("甲")
                .setStatus(CommonStatusEnum.ENABLE.getStatus()).setSex(SexEnum.FEMALE.getSex());
        UserImportExcelVO second = new UserImportExcelVO().setUsername("second").setNickname("乙")
                .setStatus(CommonStatusEnum.ENABLE.getStatus()).setSex(SexEnum.FEMALE.getSex());
        UserImportRespVO result = userService.importUserList(newArrayList(first, second, first), true);
        assertEquals(singletonList("first"), result.getCreateUsernames());
        assertEquals(singletonList("first"), result.getUpdateUsernames());
        assertEquals(singleton("second"), result.getFailureUsernames().keySet());
        assertNull(userMapper.selectByUsername("second"));
    }

    /**
     * 情况三，存在，但是不强制更新。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_03() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        UserImportExcelVO importUser = randomPojo(UserImportExcelVO.class, o -> {
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setSex(SexEnum.FEMALE.getSex());
            o.setUsername(dbUser.getUsername());
            o.setEmail(randomEmail());
            o.setMobile(randomMobile());
        });
        // mock deptService 的方法
        DeptDO dept = randomPojo(DeptDO.class, o -> {
            o.setDeptId(importUser.getDeptId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        when(deptService.getDept(eq(dept.getDeptId()))).thenReturn(dept);

        UserImportRespVO respVO = userService.importUserList(newArrayList(importUser), false);
        assertEquals(0, respVO.getCreateUsernames().size());
        assertEquals(0, respVO.getUpdateUsernames().size());
        assertEquals(1, respVO.getFailureUsernames().size());
        assertEquals(USER_USERNAME_EXISTS.getMsg(), respVO.getFailureUsernames().get(importUser.getUsername()));
    }

    /**
     * 情况四，存在，强制更新。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_04() {
        AdminUserDO dbUser = randomAdminUserDO();
        userMapper.insert(dbUser);
        UserImportExcelVO importUser = randomPojo(UserImportExcelVO.class, o -> {
            o.setStatus(CommonStatusEnum.DISABLE.getStatus());
            o.setSex(SexEnum.FEMALE.getSex());
            o.setUsername(dbUser.getUsername());
            o.setEmail(randomEmail());
            o.setMobile(randomMobile());
        });
        // mock deptService 的方法
        DeptDO dept = randomPojo(DeptDO.class, o -> {
            o.setDeptId(importUser.getDeptId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        when(deptService.getDept(eq(dept.getDeptId()))).thenReturn(dept);

        UserImportRespVO respVO = userService.importUserList(newArrayList(importUser), true);
        assertEquals(0, respVO.getCreateUsernames().size());
        assertEquals(1, respVO.getUpdateUsernames().size());
        AdminUserDO user = userMapper.selectByUsername(respVO.getUpdateUsernames().get(0));
        assertPojoEquals(importUser, user);
        assertEquals(0, respVO.getFailureUsernames().size());
        verify(oauth2TokenService).removeAdminUserTokens(ImmutableSet.of(dbUser.getUserId()));
    }

    /**
     * 验证重复导入时允许保留本人联系方式，但不能使用他人邮箱或手机号。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_keepOwnContact() {
        AdminUserDO user = randomAdminUserDO(o -> {
            o.setMobile(randomMobile());
            o.setEmail(randomEmail());
        });
        AdminUserDO other = randomAdminUserDO(o -> {
            o.setMobile(randomMobile());
            o.setEmail(randomEmail());
        });
        userMapper.insert(user);
        userMapper.insert(other);
        UserImportExcelVO row = randomPojo(UserImportExcelVO.class, o -> {
            o.setUsername(user.getUsername());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setSex(user.getSex());
            o.setMobile(user.getMobile());
            o.setEmail(user.getEmail());
        });

        assertEquals(singletonList(user.getUsername()),
                userService.importUserList(singletonList(row), true).getUpdateUsernames());
        row.setEmail(other.getEmail());
        assertEquals(USER_EMAIL_EXISTS.getMsg(),
                userService.importUserList(singletonList(row), true).getFailureUsernames().get(user.getUsername()));
        row.setEmail(user.getEmail());
        row.setMobile(other.getMobile());
        assertEquals(USER_MOBILE_EXISTS.getMsg(),
                userService.importUserList(singletonList(row), true).getFailureUsernames().get(user.getUsername()));
        assertEquals(user.getMobile(), userMapper.selectById(user.getUserId()).getMobile());
    }

    /**
     * 验证 importUserList 在 adminCannotDisable 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUserList_adminCannotDisable() {
        AdminUserDO dbUser = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        userMapper.insert(dbUser);
        mockUserRole(dbUser.getUserId(), RoleCodeEnum.TENANT_ADMIN);
        UserImportExcelVO importUser = randomPojo(UserImportExcelVO.class, o -> {
            o.setUsername(dbUser.getUsername());
            o.setStatus(CommonStatusEnum.DISABLE.getStatus());
            o.setSex(SexEnum.FEMALE.getSex());
            o.setEmail(randomEmail());
            o.setMobile(randomMobile());
        });

        UserImportRespVO respVO = userService.importUserList(singletonList(importUser), true);
        assertEquals(USER_ADMIN_NOT_ALLOW_DISABLE.getMsg(), respVO.getFailureUsernames().get(importUser.getUsername()));
        assertTrue(respVO.getUpdateUsernames().isEmpty());
        assertEquals(CommonStatusEnum.ENABLE.getStatus(), userMapper.selectById(dbUser.getUserId()).getStatus());
    }

    /**
     * 验证 validateUserExists 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUserExists_notExists() {
        assertServiceException(() -> userService.validateUserExists(randomLongId()), USER_NOT_EXISTS);
    }

    /**
     * 验证 validateUsernameUnique 在 usernameExistsForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUsernameUnique_usernameExistsForCreate() {
        String username = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setUsername(username)));

        assertServiceException(() -> userService.validateUsernameUnique(null, username),
                USER_USERNAME_EXISTS);
    }

    /**
     * 验证 validateUsernameUnique 在 usernameExistsForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUsernameUnique_usernameExistsForUpdate() {
        Long id = randomLongId();
        String username = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setUsername(username)));

        assertServiceException(() -> userService.validateUsernameUnique(id, username),
                USER_USERNAME_EXISTS);
    }

    /**
     * 验证 validateEmailUnique 在 emailExistsForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateEmailUnique_emailExistsForCreate() {
        String email = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setEmail(email)));

        assertServiceException(() -> userService.validateEmailUnique(null, email),
                USER_EMAIL_EXISTS);
    }

    /**
     * 验证 validateEmailUnique 在 emailExistsForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateEmailUnique_emailExistsForUpdate() {
        Long id = randomLongId();
        String email = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setEmail(email)));

        assertServiceException(() -> userService.validateEmailUnique(id, email),
                USER_EMAIL_EXISTS);
    }

    /**
     * 验证 validateMobileUnique 在 mobileExistsForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateMobileUnique_mobileExistsForCreate() {
        String mobile = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setMobile(mobile)));

        assertServiceException(() -> userService.validateMobileUnique(null, mobile),
                USER_MOBILE_EXISTS);
    }

    /**
     * 验证 validateMobileUnique 在 mobileExistsForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateMobileUnique_mobileExistsForUpdate() {
        Long id = randomLongId();
        String mobile = randomString();
        userMapper.insert(randomAdminUserDO(o -> o.setMobile(mobile)));

        assertServiceException(() -> userService.validateMobileUnique(id, mobile),
                USER_MOBILE_EXISTS);
    }

    /**
     * 验证 validateOldPassword 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateOldPassword_notExists() {
        assertServiceException(() -> userService.validateOldPassword(randomLongId(), randomString()),
                USER_NOT_EXISTS);
    }

    /**
     * 核对 validateOldPassword 在 passwordFailed 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateOldPassword_passwordFailed() {
        AdminUserDO user = randomAdminUserDO();
        userMapper.insert(user);
        Long id = user.getUserId();
        String oldPassword = user.getPassword();

        assertServiceException(() -> userService.validateOldPassword(id, oldPassword),
                USER_PASSWORD_FAILED);
        verify(passwordEncoder, times(1)).matches(eq(oldPassword), eq(user.getPassword()));
    }

    /**
     * 核对 insert 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUserListByPostIds() {
        Collection<Long> postIds = asSet(10L, 20L);
        // mock user1 数据
        AdminUserDO user1 = randomAdminUserDO(o -> o.setPostIds(asSet(10L, 30L)));
        userMapper.insert(user1);
        userPostMapper.insert(new UserPostDO().setUserId(user1.getUserId()).setPostId(10L));
        userPostMapper.insert(new UserPostDO().setUserId(user1.getUserId()).setPostId(30L));
        // mock user2 数据
        AdminUserDO user2 = randomAdminUserDO(o -> o.setPostIds(singleton(100L)));
        userMapper.insert(user2);
        userPostMapper.insert(new UserPostDO().setUserId(user2.getUserId()).setPostId(100L));

        List<AdminUserDO> result = userService.getUserListByPostIds(postIds);
        assertEquals(1, result.size());
        assertEquals(user1, result.get(0));
    }

    /**
     * 核对 getUserList 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserList() {
        AdminUserDO user = randomAdminUserDO();
        userMapper.insert(user);
        // 测试 id 不匹配
        userMapper.insert(randomAdminUserDO());
        Collection<Long> ids = singleton(user.getUserId());

        List<AdminUserDO> result = userService.getUserList(ids);
        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    /**
     * 核对 getUserMap 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserMap() {
        AdminUserDO user = randomAdminUserDO();
        userMapper.insert(user);
        // 测试 id 不匹配
        userMapper.insert(randomAdminUserDO());
        Collection<Long> ids = singleton(user.getUserId());

        Map<Long, AdminUserDO> result = userService.getUserMap(ids);
        assertEquals(1, result.size());
        assertEquals(user, result.get(user.getUserId()));
    }

    /**
     * 核对 getUserListByNickname 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserListByNickname() {
        AdminUserDO user = randomAdminUserDO(o -> o.setNickname("芋头"));
        userMapper.insert(user);
        // 测试 nickname 不匹配
        userMapper.insert(randomAdminUserDO(o -> o.setNickname("源码")));
        String nickname = "芋";

        List<AdminUserDO> result = userService.getUserListByNickname(nickname);
        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    /**
     * 核对 getUserListByStatus 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserListByStatus() {
        AdminUserDO user = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        userMapper.insert(user);
        // 测试 status 不匹配
        userMapper.insert(randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus())));
        Integer status = CommonStatusEnum.DISABLE.getStatus();

        List<AdminUserDO> result = userService.getUserListByStatus(status);
        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    /**
     * 核对 insert 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserListByStatusAndDeptId() {
        AdminUserDO user = randomAdminUserDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()).setDeptId(1L));
        userMapper.insert(user);
        // 测试 status 不匹配
        userMapper.insert(cloneIgnoreId(user, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 deptId 不匹配
        userMapper.insert(cloneIgnoreId(user, o -> o.setDeptId(2L)));

        List<AdminUserDO> result = userService.getUserListByStatus(CommonStatusEnum.ENABLE.getStatus(), 1L);
        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    /**
     * 验证 validateUser 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUser_success() {
        AdminUserDO user = randomAdminUserDO().setStatus(CommonStatusEnum.ENABLE.getStatus());
        userMapper.insert(user);

        AdminUserDO result = userService.validateUser(user.getUserId());

        assertEquals(user, result);
    }

    /**
     * 验证 validateUser 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUser_notFound() {
        assertServiceException(() -> userService.validateUser(randomLongId()), USER_NOT_EXISTS);
    }

    /**
     * 验证 validateUser 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUser_notEnable() {
        AdminUserDO user = randomAdminUserDO().setStatus(CommonStatusEnum.DISABLE.getStatus());
        userMapper.insert(user);

        assertServiceException(() -> userService.validateUser(user.getUserId()), USER_IS_DISABLE, user.getNickname());
    }

    /**
     * 验证 validateUserList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUserList_success() {
        AdminUserDO userDO = randomAdminUserDO().setStatus(CommonStatusEnum.ENABLE.getStatus());
        userMapper.insert(userDO);
        List<Long> ids = singletonList(userDO.getUserId());

        // 调用，无需断言
        userService.validateUserList(ids);
    }

    /**
     * 验证 validateUserList 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUserList_notFound() {
        List<Long> ids = singletonList(randomLongId());

        assertServiceException(() -> userService.validateUserList(ids), USER_NOT_EXISTS);
    }

    /**
     * 验证 validateUserList 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUserList_notEnable() {
        AdminUserDO userDO = randomAdminUserDO().setStatus(CommonStatusEnum.DISABLE.getStatus());
        userMapper.insert(userDO);
        List<Long> ids = singletonList(userDO.getUserId());

        assertServiceException(() -> userService.validateUserList(ids), USER_IS_DISABLE,
                userDO.getNickname());
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造后台用户数据对象。
     *
     * @param consumers 消费者集合
     * @return 管理后台的用户持久化对象
     * @since 1.0.0
     */
    @SafeVarargs
    private static AdminUserDO randomAdminUserDO(Consumer<AdminUserDO>... consumers) {
        Consumer<AdminUserDO> consumer = (o) -> {
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setSex(randomEle(SexEnum.values()).getSex()); // 保证 sex 的范围
        };
        return randomPojo(AdminUserDO.class, ArrayUtils.append(consumer, consumers));
    }

    /**
     * 历史性别可原样保留或省略，新增和改值时只能提交当前可选编码。
     *
     * @since 1.0.0
     */
    @Test
    public void testSexWriteBoundary() {
        AdminUserDO user = randomAdminUserDO(o -> o.setSex(0));
        userMapper.insert(user);
        Long id = user.getUserId();
        userService.updateUserProfile(id, new UserProfileUpdateReqVO().setSex(0).setNickname("修改昵称"));
        userService.updateUserProfile(id, new UserProfileUpdateReqVO().setNickname("再次修改"));
        assertEquals(0, userMapper.selectById(id).getSex());
        assertEquals("再次修改", userMapper.selectById(id).getNickname());
        assertServiceException(() -> userService.createUser(new UserSaveReqVO().setUsername("dictuser").setSex(0)),
                DICT_DATA_NOT_ENABLE, "未知");
        assertServiceException(() -> userService.updateUser(new UserSaveReqVO().setId(id).setSex(9)),
                DICT_DATA_NOT_EXISTS);
        userService.updateUserProfile(id, new UserProfileUpdateReqVO().setSex(1));
        assertServiceException(() -> userService.updateUserProfile(id, new UserProfileUpdateReqVO().setSex(0)),
                DICT_DATA_NOT_ENABLE, "未知");
        assertEquals(1, userMapper.selectById(id).getSex());
    }

    /**
     * 批量导入的单行校验失败不能写入用户，也不能让后续相同非法值通过。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportUnknownSex() {
        UserImportExcelVO row = UserImportExcelVO.builder().username("dictuser").nickname("导入测试")
                .sex(9).status(0).build();
        UserImportRespVO result = userService.importUserList(newArrayList(row, row), true);
        assertEquals(DICT_DATA_NOT_EXISTS.getMsg(), result.getFailureUsernames().get("dictuser"));
        assertNull(userMapper.selectByUsername("dictuser"));
    }

}
