package com.ruoyi.system.permission.service;

import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.system.common.constants.RedisKeyConstants;
import com.ruoyi.system.permission.mapper.UserRoleMapper;
import com.ruoyi.system.permission.model.entity.UserRoleDO;
import org.mockito.MockedStatic;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.permission.mapper.RoleMapper;
import com.ruoyi.system.permission.mapper.RoleMenuMapper;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.model.entity.RoleMenuDO;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import com.ruoyi.system.tenant.service.TenantService;
import com.ruoyi.system.user.service.AdminUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * 单租户下编辑角色只改变当前可分配的授权，切回多租户时仍能使用原有授权。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({ConcurrentMapCacheManager.class, PermissionServiceImpl.class, MenuServiceImpl.class})
@TestPropertySource(properties = {"ruoyi.tenant.enable=false", "spring.main.allow-circular-references=true"})
@MockitoBean(types = {RoleService.class, DeptService.class, AdminUserService.class,
        TenantService.class, TenantNavigationService.class})
class SingleTenantRoleMenuTest extends BaseDbUnitTest {

    /**
     * 批量删除只撤销所选菜单的授权和缓存，重复菜单编号不影响其他菜单。
     *
     * @param service 菜单删除入口
     * @param menus 标准菜单
     * @param grants 角色菜单授权
     * @param caches 本地缓存，验证失效范围
     * @since 1.0.0
     */
    @Test
    void batchDeleteOnlySelectedGrants(@Autowired MenuService service, @Autowired MenuMapper menus,
                                        @Autowired RoleMenuMapper grants, @Autowired ConcurrentMapCacheManager caches) {
        Cache cache = Objects.requireNonNull(caches.getCache(RedisKeyConstants.MENU_ROLE_ID_LIST));
        for (long id = 11L; id <= 13L; id++) {
            menus.insert(new MenuDO().setMenuId(id).setName("菜单" + id).setType(MenuTypeEnum.MENU.getType()));
            grants.insert(new RoleMenuDO().setRoleId(7L).setMenuId(id));
            cache.put(id, Collections.singleton(7L));
        }

        service.deleteMenuList(Arrays.asList(11L, 12L, 11L));
        assertEquals(Collections.singleton(13L), convertSet(menus.selectList(), MenuDO::getMenuId));
        assertEquals(Collections.singleton(13L), convertSet(grants.selectListByRoleId(7L), RoleMenuDO::getMenuId));
        assertNull(cache.get(11L));
        assertNull(cache.get(12L));
        assertEquals(Collections.singleton(7L), cache.get(13L, Object.class));
        cache.evict(13L);
    }

    /**
     * 角色已有代访和查询权限，清空可见菜单只撤销查询权限，也不能额外授予隐藏权限。
     *
     * @param permissionService 角色授权服务
     * @param roles 角色存在性检查
     * @param menus 标准菜单
     * @param grants 角色原始授权
     * @since 1.0.0
     */
    @Test
    @Transactional // H2 测试上下文不装配动态数据源事务拦截器，行锁由测试事务承载。
    void preserveHiddenGrants(@Autowired PermissionService permissionService, @Autowired RoleMapper roles,
                              @Autowired MenuMapper menus, @Autowired RoleMenuMapper grants) {
        roles.insert(new RoleDO().setRoleId(7L).setName("角色").setCode("operator").setSort(1)
                .setStatus(0).setType(2).setDataScope(1));
        MenuDO visit = new MenuDO().setName("代访").setType(MenuTypeEnum.BUTTON.getType()).setPermission("system:tenant:visit");
        MenuDO query = new MenuDO().setName("查询").setType(MenuTypeEnum.BUTTON.getType()).setPermission("system:user:query");
        MenuDO create = new MenuDO().setName("新增租户").setType(MenuTypeEnum.BUTTON.getType()).setPermission("system:tenant:create");
        menus.insert(visit);
        menus.insert(query);
        menus.insert(create);
        grants.insert(new RoleMenuDO().setRoleId(7L).setMenuId(visit.getMenuId()));
        grants.insert(new RoleMenuDO().setRoleId(7L).setMenuId(query.getMenuId()));

        permissionService.assignRoleMenu(7L, Collections.emptySet());
        assertEquals(ImmutableSet.of(visit.getMenuId()), convertSet(grants.selectListByRoleId(7L), RoleMenuDO::getMenuId));
        assertServiceException(() -> permissionService.assignRoleMenu(7L, ImmutableSet.of(create.getMenuId())), MENU_NOT_EXISTS);
        permissionService.assignRoleMenu(7L, ImmutableSet.of(query.getMenuId()));
        assertNotEquals(visit.getMenuId(), query.getMenuId());
        assertEquals(ImmutableSet.of(visit.getMenuId(), query.getMenuId()), convertSet(grants.selectListByRoleId(7L), RoleMenuDO::getMenuId));
    }

    /**
     * 单租户没有套餐限制，但上级菜单停用后，保留的角色授权不能继续放行。
     *
     * @param permissions 权限判断入口
     * @param roles 用户的启用角色
     * @param users 用户角色关系
     * @param menus 平台菜单
     * @param grants 角色菜单关系
     * @since 1.0.0
     */
    @Test
    void checkParentStatusOnEveryRequest(@Autowired PermissionServiceImpl permissions, @Autowired RoleService roles,
                                         @Autowired UserRoleMapper users, @Autowired MenuMapper menus,
                                         @Autowired RoleMenuMapper grants) {
        RoleDO role = new RoleDO().setRoleId(7L).setCode("operator").setStatus(0);
        users.insert(new UserRoleDO().setUserId(9L).setRoleId(7L));
        when(roles.getRoleListFromCache(Collections.singleton(7L))).thenReturn(Collections.singletonList(role));
        MenuDO parent = new MenuDO().setName("用户").setType(MenuTypeEnum.MENU.getType())
                .setParentId(MenuDO.ID_ROOT).setStatus(0);
        menus.insert(parent);
        String permission = "system:user:query";
        MenuDO query = new MenuDO().setName("查询").setType(MenuTypeEnum.BUTTON.getType())
                .setParentId(parent.getMenuId()).setPermission(permission).setStatus(0);
        menus.insert(query);
        grants.insert(new RoleMenuDO().setRoleId(7L).setMenuId(query.getMenuId()));

        try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
            spring.when(() -> SpringUtil.getBean(PermissionServiceImpl.class)).thenReturn(permissions);
            assertTrue(permissions.hasAnyPermissions(9L, permission));
            menus.updateById(parent.setStatus(1));
            assertFalse(permissions.hasAnyPermissions(9L, permission));
        }
    }

}
