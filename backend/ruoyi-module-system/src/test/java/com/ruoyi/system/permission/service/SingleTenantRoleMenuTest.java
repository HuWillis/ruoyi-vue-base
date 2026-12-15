package com.ruoyi.system.permission.service;

import com.google.common.collect.ImmutableSet;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.permission.mapper.RoleMenuMapper;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.model.entity.RoleMenuDO;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import com.ruoyi.system.tenant.service.TenantService;
import com.ruoyi.system.user.service.AdminUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collections;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.when;

/**
 * 单租户下编辑角色只改变当前可分配的授权，切回多租户时仍能使用原有授权。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({PermissionServiceImpl.class, MenuServiceImpl.class})
@TestPropertySource(properties = {"ruoyi.tenant.enable=false", "spring.main.allow-circular-references=true"})
@MockitoBean(types = {RoleService.class, DeptService.class, AdminUserService.class,
        TenantService.class, TenantNavigationService.class})
class SingleTenantRoleMenuTest extends BaseDbUnitTest {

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
    void preserveHiddenGrants(@Autowired PermissionService permissionService, @Autowired RoleService roles,
                              @Autowired MenuMapper menus, @Autowired RoleMenuMapper grants) {
        when(roles.getRole(7L)).thenReturn(new RoleDO().setRoleId(7L));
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
}
