package com.ruoyi.system.permission.service;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.ROLE_NOT_EXISTS;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.model.entity.RoleMenuDO;
import com.ruoyi.system.permission.model.entity.UserRoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.permission.mapper.RoleMapper;
import com.ruoyi.system.permission.mapper.RoleMenuMapper;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.permission.mapper.UserRoleMapper;
import com.ruoyi.system.permission.model.enums.DataScopeEnum;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.user.service.AdminUserService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static cn.hutool.core.collection.ListUtil.toList;
import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 PermissionService 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({ConcurrentMapCacheManager.class, PermissionServiceImpl.class})
public class PermissionServiceTest extends BaseDbUnitTest {

    /**
     * 权限服务。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionServiceImpl permissionService;

    /**
     * 角色菜单数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleMenuMapper roleMenuMapper;

    /** 与实际授权共用角色行，覆盖尚无授权记录的场景。 */
    @Resource
    private RoleMapper roleMapper;
    /**
     * 用户角色数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 模拟角色服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private RoleService roleService;
    /**
     * 模拟菜单服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private MenuService menuService;
    /**
     * 模拟部门服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DeptService deptService;
    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminUserService userService;

    /**
     * 已加载的启用角色足以识别超级管理员，无需再查角色和菜单。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasAnyPermissions_superAdmin() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(100L));
            RoleDO admin = new RoleDO().setRoleId(100L).setCode(RoleCodeEnum.SUPER_ADMIN.getCode())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus());
            when(roleService.getRoleListFromCache(singleton(100L))).thenReturn(toList(admin));

            TenantUtils.execute(71L, () -> {
                assertTrue(permissionService.hasAnyPermissions(userId, "system:user:query", "system:user:create"));
            });
            assertFalse(permissionService.hasAnyPermissions(userId, "system:user:query"));
            verifyNoInteractions(menuService);
            verify(roleService, never()).hasAnySuperAdmin(any());
        }
    }

    /**
     * 角色授权与当前租户的有效菜单一致时允许访问，离开租户后拒绝复用授权。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasAnyPermissions_normal() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            String[] roles = new String[]{"system:user:query", "system:user:create"};
            // mock 用户登录的角色
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(100L));
            RoleDO role = randomPojo(RoleDO.class, o -> o.setRoleId(100L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(100L)))).thenReturn(toList(role));
            // mock 菜单
            Long menuId = 1000L;
            when(menuService.getMenuIdListByPermissionFromCache(
                    eq("system:user:create"))).thenReturn(singletonList(menuId));
            roleMenuMapper.insert(randomPojo(RoleMenuDO.class).setRoleId(100L).setMenuId(1000L));

            List<MenuDO> enabled = singletonList(new MenuDO().setMenuId(menuId).setPermission("system:user:create"));
            when(menuService.getMenuListByTenant(any())).thenReturn(enabled);
            when(menuService.filterDisableMenus(enabled)).thenReturn(enabled);

            TenantUtils.execute(71L, () -> {
                assertTrue(permissionService.hasAnyPermissions(userId, roles));
            });
            // 多租户请求丢失上下文时，同一份授权记录不能单独作为放行依据。
            assertFalse(permissionService.hasAnyPermissions(userId, roles));
        }
    }

    /**
     * 验证 hasAnyRoles 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasAnyRoles() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            String[] roles = new String[]{"yunai", "tudou"};
            // mock 用户与角色的缓存
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(100L));
            RoleDO role = randomPojo(RoleDO.class, o -> o.setRoleId(100L).setCode("tudou")
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(100L)))).thenReturn(toList(role));

            TenantUtils.execute(71L, () -> {
                assertTrue(permissionService.hasAnyRoles(userId, roles));
            });
            assertFalse(permissionService.hasAnyRoles(userId, roles));
        }
    }

    // ========== 角色-菜单的相关方法  ==========

    /**
     * 核对 assignRoleMenu 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testAssignRoleMenu() {
        Long roleId = 1L;
        Set<Long> menuIds = asSet(200L, 300L);
        RoleMenuDO roleMenu01 = randomPojo(RoleMenuDO.class).setRoleId(1L).setMenuId(100L);
        roleMenuMapper.insert(roleMenu01);
        RoleMenuDO roleMenu02 = randomPojo(RoleMenuDO.class).setRoleId(1L).setMenuId(200L);
        roleMenuMapper.insert(roleMenu02);

        roleMapper.insert(createRole(roleId, "operator", 1L));
        when(menuService.getMenuListByTenant(any())).thenReturn(ImmutableList.of(
                new MenuDO().setMenuId(200L), new MenuDO().setMenuId(300L)));
        assertServiceException(() -> permissionService.assignRoleMenu(2L, menuIds), ROLE_NOT_EXISTS);
        assertServiceException(() -> permissionService.assignRoleMenu(roleId, asSet(200L, 400L)), MENU_NOT_EXISTS);
        assertEquals(asSet(100L, 200L), convertSet(roleMenuMapper.selectList(), RoleMenuDO::getMenuId));
        permissionService.assignRoleMenu(roleId, menuIds);
        List<RoleMenuDO> roleMenuList = roleMenuMapper.selectList();
        assertEquals(2, roleMenuList.size());
        assertEquals(1L, roleMenuList.get(0).getRoleId());
        assertEquals(200L, roleMenuList.get(0).getMenuId());
        assertEquals(1L, roleMenuList.get(1).getRoleId());
        assertEquals(300L, roleMenuList.get(1).getMenuId());
    }

    /**
     * 逐项核对 processRoleDeleted 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessRoleDeleted() {
        Long roleId = randomLongId();
        // mock 数据 UserRole
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setRoleId(roleId)); // 被删除
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO userRoleDO02 = randomPojo(UserRoleDO.class); // 不被删除
        userRoleMapper.insert(userRoleDO02);
        // mock 数据 RoleMenu
        RoleMenuDO roleMenuDO01 = randomPojo(RoleMenuDO.class, o -> o.setRoleId(roleId)); // 被删除
        roleMenuMapper.insert(roleMenuDO01);
        RoleMenuDO roleMenuDO02 = randomPojo(RoleMenuDO.class); // 不被删除
        roleMenuMapper.insert(roleMenuDO02);

        permissionService.processRoleDeleted(roleId);
        // 断言数据 RoleMenuDO
        List<RoleMenuDO> dbRoleMenus = roleMenuMapper.selectList();
        assertEquals(1, dbRoleMenus.size());
        assertPojoEquals(dbRoleMenus.get(0), roleMenuDO02);
        // 断言数据 UserRoleDO
        List<UserRoleDO> dbUserRoles = userRoleMapper.selectList();
        assertEquals(1, dbUserRoles.size());
        assertPojoEquals(dbUserRoles.get(0), userRoleDO02);
    }

    /**
     * 逐项核对 processMenuDeleted 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessMenuDeleted() {
        Long menuId = randomLongId();
        RoleMenuDO roleMenuDO01 = randomPojo(RoleMenuDO.class, o -> o.setMenuId(menuId)); // 被删除
        roleMenuMapper.insert(roleMenuDO01);
        RoleMenuDO roleMenuDO02 = randomPojo(RoleMenuDO.class); // 不被删除
        roleMenuMapper.insert(roleMenuDO02);

        permissionService.processMenuDeleted(menuId);
        // 断言数据
        List<RoleMenuDO> dbRoleMenus = roleMenuMapper.selectList();
        assertEquals(1, dbRoleMenus.size());
        assertPojoEquals(dbRoleMenus.get(0), roleMenuDO02);
    }

    /**
     * 核对 hasAnySuperAdmin 在 superAdmin 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleMenuIds_superAdmin() {
        Long roleId = 100L;
        when(roleService.hasAnySuperAdmin(eq(singleton(100L)))).thenReturn(true);
        List<MenuDO> menuList = singletonList(randomPojo(MenuDO.class).setMenuId(1L));
        when(menuService.getMenuList()).thenReturn(menuList);

        Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(roleId);
        assertEquals(singleton(1L), menuIds);
    }

    /**
     * 核对 insert 在 normal 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleMenuIds_normal() {
        Long roleId = 100L;
        RoleMenuDO roleMenu01 = randomPojo(RoleMenuDO.class).setRoleId(100L).setMenuId(1L);
        roleMenuMapper.insert(roleMenu01);
        RoleMenuDO roleMenu02 = randomPojo(RoleMenuDO.class).setRoleId(100L).setMenuId(2L);
        roleMenuMapper.insert(roleMenu02);

        Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(roleId);
        assertEquals(asSet(1L, 2L), menuIds);
    }

    /**
     * 核对 getMenuRoleIdListByMenuIdFromCache 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuRoleIdListByMenuIdFromCache() {
        Long menuId = 1L;
        RoleMenuDO roleMenu01 = randomPojo(RoleMenuDO.class).setRoleId(100L).setMenuId(1L);
        roleMenuMapper.insert(roleMenu01);
        RoleMenuDO roleMenu02 = randomPojo(RoleMenuDO.class).setRoleId(200L).setMenuId(1L);
        roleMenuMapper.insert(roleMenu02);

        Set<Long> roleIds = permissionService.getMenuRoleIdListByMenuIdFromCache(menuId);
        assertEquals(asSet(100L, 200L), roleIds);
    }

    // ========== 用户-角色的相关方法  ==========

    /**
     * 核对 assignUserRole 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testAssignUserRole() {
        Long userId = 1L;
        Set<Long> roleIds = asSet(200L, 300L);
        UserRoleDO userRole01 = randomPojo(UserRoleDO.class).setUserId(1L).setRoleId(100L);
        userRoleMapper.insert(userRole01);
        UserRoleDO userRole02 = randomPojo(UserRoleDO.class).setUserId(1L).setRoleId(200L);
        userRoleMapper.insert(userRole02);

        permissionService.assignUserRole(userId, roleIds);
        List<UserRoleDO> userRoleDOList = userRoleMapper.selectList();
        assertEquals(2, userRoleDOList.size());
        assertEquals(1L, userRoleDOList.get(0).getUserId());
        assertEquals(200L, userRoleDOList.get(0).getRoleId());
        assertEquals(1L, userRoleDOList.get(1).getUserId());
        assertEquals(300L, userRoleDOList.get(1).getRoleId());
    }

    /**
     * 逐项核对 processUserDeleted 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testProcessUserDeleted() {
        Long userId = randomLongId();
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setUserId(userId)); // 被删除
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO userRoleDO02 = randomPojo(UserRoleDO.class); // 不被删除
        userRoleMapper.insert(userRoleDO02);

        permissionService.processUserDeleted(userId);
        // 断言数据
        List<UserRoleDO> dbUserRoles = userRoleMapper.selectList();
        assertEquals(1, dbUserRoles.size());
        assertPojoEquals(dbUserRoles.get(0), userRoleDO02);
    }

    /**
     * 核对 getUserRoleIdListByUserId 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserRoleIdListByUserId() {
        Long userId = 1L;
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(10L));
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO roleMenuDO02 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(20L));
        userRoleMapper.insert(roleMenuDO02);

        Set<Long> result = permissionService.getUserRoleIdListByUserId(userId);
        assertEquals(asSet(10L, 20L), result);
    }

    /**
     * 核对 getUserRoleIdListByUserIdFromCache 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserRoleIdListByUserIdFromCache() {
        Long userId = 1L;
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(10L));
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO roleMenuDO02 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(20L));
        userRoleMapper.insert(roleMenuDO02);

        Set<Long> result = permissionService.getUserRoleIdListByUserIdFromCache(userId);
        assertEquals(asSet(10L, 20L), result);
    }

    /**
     * 核对 insert 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserRoleIdsFromCache() {
        Long userId = 1L;
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(10L));
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO roleMenuDO02 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(20L));
        userRoleMapper.insert(roleMenuDO02);

        Set<Long> result = permissionService.getUserRoleIdListByUserIdFromCache(userId);
        assertEquals(asSet(10L, 20L), result);
    }

    /**
     * 核对 getUserRoleIdListByRoleId 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserRoleIdListByRoleId() {
        Collection<Long> roleIds = asSet(10L, 20L);
        UserRoleDO userRoleDO01 = randomPojo(UserRoleDO.class, o -> o.setUserId(1L).setRoleId(10L));
        userRoleMapper.insert(userRoleDO01);
        UserRoleDO roleMenuDO02 = randomPojo(UserRoleDO.class, o -> o.setUserId(2L).setRoleId(20L));
        userRoleMapper.insert(roleMenuDO02);

        Set<Long> result = permissionService.getUserRoleIdListByRoleId(roleIds);
        assertEquals(asSet(1L, 2L), result);
    }

    /**
     * 逐项核对 getEnableUserRoleListByUserIdFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetEnableUserRoleListByUserIdFromCache() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户登录的角色
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(100L));
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(200L));
            RoleDO role01 = randomPojo(RoleDO.class, o -> o.setRoleId(100L)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            RoleDO role02 = randomPojo(RoleDO.class, o -> o.setRoleId(200L)
                    .setStatus(CommonStatusEnum.DISABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(asSet(100L, 200L))))
                    .thenReturn(toList(role01, role02));

            List<RoleDO> result = permissionService.getEnableUserRoleListByUserIdFromCache(userId);
            assertEquals(1, result.size());
            assertPojoEquals(role01, result.get(0));
        }
    }

    // ========== 用户-部门的相关方法  ==========

    /**
     * 核对 assignRoleDataScope 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testAssignRoleDataScope() {
        Long roleId = 1L;
        Integer dataScope = 2;
        Set<Long> dataScopeDeptIds = asSet(10L, 20L);

        when(roleService.getRole(roleId)).thenReturn(new RoleDO().setRoleId(roleId));
        permissionService.assignRoleDataScope(roleId, dataScope, dataScopeDeptIds);
        verify(deptService).validateDeptList(dataScopeDeptIds);
        verify(roleService).updateRoleDataScope(eq(roleId), eq(dataScope), eq(dataScopeDeptIds));
    }

    /**
     * 验证 getDeptDataPermission 在 All 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_All() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.ALL.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            assertTrue(result.getAll());
            assertFalse(result.getSelf());
            assertTrue(CollUtil.isEmpty(result.getDeptIds()));
        }
    }

    /**
     * 核对 getDeptDataPermission 在 DeptCustom 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_DeptCustom() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.DEPT_CUSTOM.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));
            // mock 部门的返回
            when(userService.getUser(eq(1L))).thenReturn(new AdminUserDO().setDeptId(3L),
                    null, null); // 最后返回 null 的目的，看看会不会重复调用

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            assertFalse(result.getAll());
            assertFalse(result.getSelf());
            assertEquals(roleDO.getDataScopeDeptIds().size() + 1, result.getDeptIds().size());
            assertTrue(CollUtil.containsAll(result.getDeptIds(), roleDO.getDataScopeDeptIds()));
            assertTrue(CollUtil.contains(result.getDeptIds(), 3L));
        }
    }

    /**
     * 核对 getDeptDataPermission 在 DeptCustom_userDeptIdNull 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_DeptCustom_userDeptIdNull() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.DEPT_CUSTOM.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));
            // mock 部门的返回：用户未设置部门
            when(userService.getUser(eq(1L))).thenReturn(new AdminUserDO()); // deptId 为 null

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            // 断言：角色配置的可见部门仍正常加入，但 null 不进集合
            assertFalse(result.getAll());
            assertFalse(result.getSelf());
            assertEquals(roleDO.getDataScopeDeptIds().size(), result.getDeptIds().size());
            assertTrue(CollUtil.containsAll(result.getDeptIds(), roleDO.getDataScopeDeptIds()));
            assertFalse(result.getDeptIds().contains(null));
        }
    }

    /**
     * 核对 getDeptDataPermission 在 DeptOnly 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_DeptOnly() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.DEPT_ONLY.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));
            // mock 部门的返回
            when(userService.getUser(eq(1L))).thenReturn(new AdminUserDO().setDeptId(3L),
                    null, null); // 最后返回 null 的目的，看看会不会重复调用

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            assertFalse(result.getAll());
            assertFalse(result.getSelf());
            assertEquals(1, result.getDeptIds().size());
            assertTrue(CollUtil.contains(result.getDeptIds(), 3L));
        }
    }

    /**
     * 核对 getDeptDataPermission 在 DeptAndChild 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_DeptAndChild() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.DEPT_AND_CHILD.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));
            // mock 部门的返回
            when(userService.getUser(eq(1L))).thenReturn(new AdminUserDO().setDeptId(3L),
                    null, null); // 最后返回 null 的目的，看看会不会重复调用
            // mock 方法（部门)
            DeptDO deptDO = randomPojo(DeptDO.class);
            when(deptService.getChildDeptIdListFromCache(eq(3L))).thenReturn(singleton(deptDO.getDeptId()));

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            assertFalse(result.getAll());
            assertFalse(result.getSelf());
            assertEquals(2, result.getDeptIds().size());
            assertTrue(CollUtil.contains(result.getDeptIds(), deptDO.getDeptId()));
            assertTrue(CollUtil.contains(result.getDeptIds(), 3L));
        }
    }

    /**
     * 核对 getDeptDataPermission 在 DeptAndChild_userDeptIdNull 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_DeptAndChild_userDeptIdNull() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.DEPT_AND_CHILD.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));
            // mock 部门的返回：用户未设置部门
            when(userService.getUser(eq(1L))).thenReturn(new AdminUserDO()); // deptId 为 null

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            // 断言：deptId 为 null，整段跳过；deptIds 为空，子部门查询不被触发
            assertFalse(result.getAll());
            assertFalse(result.getSelf());
            assertTrue(CollUtil.isEmpty(result.getDeptIds()));
            verify(deptService, never()).getChildDeptIdListFromCache(any());
        }
    }

    /**
     * 验证 getDeptDataPermission 在 Self 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptDataPermission_Self() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(PermissionServiceImpl.class)))
                    .thenReturn(permissionService);

            Long userId = 1L;
            // mock 用户的角色编号
            userRoleMapper.insert(randomPojo(UserRoleDO.class).setUserId(userId).setRoleId(2L));
            // mock 获得用户的角色
            RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setDataScope(DataScopeEnum.SELF.getScope())
                    .setStatus(CommonStatusEnum.ENABLE.getStatus()));
            when(roleService.getRoleListFromCache(eq(singleton(2L)))).thenReturn(toList(roleDO));

            DeptDataPermissionRespDTO result = permissionService.getDeptDataPermission(userId);
            assertFalse(result.getAll());
            assertTrue(result.getSelf());
            assertTrue(CollUtil.isEmpty(result.getDeptIds()));
        }
    }

    /**
     * 套餐变更对管理员补齐标准菜单，对普通角色只收缩权限。两个角色不能互获自建导航。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testSyncTenantRoleMenus() {
        TenantUtils.execute(71L, () -> {
            roleMapper.insert(createRole(100L, RoleCodeEnum.TENANT_ADMIN.getCode(), 71L));
            roleMapper.insert(createRole(101L, "operator", 71L));
            roleMapper.insert(createRole(102L, "other", 72L));
            long first = 1_000_000_000_001L;
            long second = 1_000_000_000_002L;
            when(menuService.getMenuListByTenant(any())).thenReturn(ImmutableList.of(
                    new MenuDO().setMenuId(200L), new MenuDO().setMenuId(201L),
                    new MenuDO().setMenuId(first).setTenantNavigation(true),
                    new MenuDO().setMenuId(second).setTenantNavigation(true)));
            for (Long menu : asSet(202L, first, 9_007_199_254_740_993L)) {
                roleMenuMapper.insert(new RoleMenuDO().setRoleId(100L).setMenuId(menu));
            }
            for (Long menu : asSet(201L, 202L, second)) {
                roleMenuMapper.insert(new RoleMenuDO().setRoleId(101L).setMenuId(menu));
            }
            roleMenuMapper.insert(new RoleMenuDO().setRoleId(102L).setMenuId(202L));

            permissionService.syncTenantRoleMenus(asSet(200L, 201L));
            verify(menuService).getMenuListByTenant(any());
            assertEquals(asSet(200L, 201L, first), convertSet(roleMenuMapper.selectListByRoleId(100L), RoleMenuDO::getMenuId));
            assertEquals(asSet(201L, second), convertSet(roleMenuMapper.selectListByRoleId(101L), RoleMenuDO::getMenuId));
            assertEquals(singleton(202L), convertSet(roleMenuMapper.selectListByRoleId(102L), RoleMenuDO::getMenuId));
            Set<Long> original = convertSet(roleMenuMapper.selectList(), RoleMenuDO::getRoleMenuId);
            permissionService.syncTenantRoleMenus(asSet(200L, 201L));
            assertEquals(original, convertSet(roleMenuMapper.selectList(), RoleMenuDO::getRoleMenuId));
        });
    }

    /**
     * 创建可写入测试库的角色，明确租户和授权编码。
     *
     * @param id 角色编号
     * @param code 角色编码
     * @param tenantId 租户编号
     * @return 未保存的角色
     * @since 1.0.0
     */
    private RoleDO createRole(Long id, String code, Long tenantId) {
        RoleDO role = new RoleDO().setRoleId(id).setName(code).setCode(code).setSort(1)
                .setStatus(0).setType(2).setDataScope(1);
        role.setTenantId(tenantId);
        return role;
    }

    /**
     * 在同一事务反复查询和批量保存，授权计算必须立即读到刚写入的数据。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testBatchRoleChangesVisibleInSameTransaction() {
        RoleDO role = createRole(100L, "operator", 71L);
        assertNull(roleMapper.selectById(100L));
        roleMapper.insertBatch(singletonList(role));
        RoleDO saved = roleMapper.selectById(100L);
        assertNotNull(saved);
        assertEquals("operator", saved.getCode());

        roleMapper.updateBatch(singletonList(createRole(100L, "reviewer", 71L)), 10);
        assertEquals("reviewer", roleMapper.selectById(100L).getCode());
    }

    /**
     * 同一次鉴权复用租户菜单。缓存里仍匹配旧标识的菜单不能保留已经撤销的权限。
     *
     * @since 1.0.0
     */
    @Test
    public void testPermissionChecksUseOneCurrentMenuList() {
        try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
            spring.when(() -> SpringUtil.getBean(PermissionServiceImpl.class)).thenReturn(permissionService);
            TenantUtils.execute(71L, () -> {
                userRoleMapper.insert(new UserRoleDO().setUserId(8L).setRoleId(100L));
                when(roleService.getRoleListFromCache(singleton(100L)))
                        .thenReturn(toList(createRole(100L, "operator", 71L)));
                roleMenuMapper.insert(new RoleMenuDO().setRoleId(100L).setMenuId(201L));
                roleMenuMapper.insert(new RoleMenuDO().setRoleId(100L).setMenuId(202L));
                when(menuService.getMenuIdListByPermissionFromCache("system:user:create")).thenReturn(singletonList(201L));
                when(menuService.getMenuIdListByPermissionFromCache("system:user:update")).thenReturn(singletonList(202L));

                List<MenuDO> current = singletonList(new MenuDO().setMenuId(201L).setPermission("system:user:query"));
                when(menuService.getMenuListByTenant(any())).thenReturn(current);
                when(menuService.filterDisableMenus(current)).thenReturn(current);

                assertFalse(permissionService.hasAnyPermissions(8L, "system:user:create", "system:user:update"));
                verify(menuService).getMenuListByTenant(any());
                verify(menuService).filterDisableMenus(current);
            });
        }
    }

    /**
     * 两个角色都允许查阅本部门及下级时，部门树只需读取一次。
     *
     * @since 1.0.0
     */
    @Test
    void resolveSameDepartmentScopeOnce() {
        try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
            spring.when(() -> SpringUtil.getBean(PermissionServiceImpl.class)).thenReturn(permissionService);
            userRoleMapper.insert(new UserRoleDO().setUserId(8L).setRoleId(1L));
            userRoleMapper.insert(new UserRoleDO().setUserId(8L).setRoleId(2L));
            when(roleService.getRoleListFromCache(asSet(1L, 2L))).thenReturn(toList(
                    new RoleDO().setRoleId(1L).setDataScope(DataScopeEnum.DEPT_AND_CHILD.getScope()).setStatus(0),
                    new RoleDO().setRoleId(2L).setDataScope(DataScopeEnum.DEPT_AND_CHILD.getScope()).setStatus(0)));
            when(userService.getUser(8L)).thenReturn(new AdminUserDO().setDeptId(3L));
            when(deptService.getChildDeptIdListFromCache(3L)).thenReturn(singleton(4L));

            assertEquals(asSet(3L, 4L), permissionService.getDeptDataPermission(8L).getDeptIds());
            verify(userService).getUser(8L);
            verify(deptService).getChildDeptIdListFromCache(3L);
        }
    }

}
