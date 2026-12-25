package com.ruoyi.system.permission.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.vo.menu.MenuSaveVO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.service.TenantService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.permission.model.entity.MenuDO.ID_ROOT;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 MenuServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({MenuServiceImpl.class, TenantNavigationService.class})
public class MenuServiceImplTest extends BaseDbUnitTest {

    /**
     * 菜单服务。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuServiceImpl menuService;

    /**
     * 模拟菜单数据访问接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoSpyBean
    private MenuMapper menuMapper;

    /**
     * 模拟权限服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PermissionService permissionService;
    /**
     * 模拟租户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantService tenantService;

    /**
     * 平台菜单写入由系统租户执行，普通租户的查询范围在各用例中单独指定。
     *
     * @since 1.0.0
     */
    @BeforeEach
    void useSystemTenantForWrites() {
        when(tenantService.lockCurrentTenant()).thenReturn(new TenantDO().setPackageId(TenantDO.PACKAGE_ID_SYSTEM));
    }

    /**
     * 清理安全上下文。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 验证 createMenu 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateMenu_success() {
        // mock 数据（构造父菜单）
        MenuDO menuDO = buildMenuDO(MenuTypeEnum.MENU,
                "parent", 0L);
        menuMapper.insert(menuDO);
        Long parentId = menuDO.getMenuId();
        MenuSaveVO reqVO = randomPojo(MenuSaveVO.class, o -> {
            o.setParentId(parentId);
            o.setName("testSonName");
            o.setType(MenuTypeEnum.MENU.getType());
        }).setId(null); // 防止 id 被赋值
        Long menuId = menuService.createMenu(reqVO);

        MenuDO dbMenu = menuMapper.selectById(menuId);
        assertPojoEquals(reqVO, dbMenu, "id");
    }

    /**
     * 验证 updateMenu 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMenu_success() {
        // mock 数据（构造父子菜单）
        MenuDO sonMenuDO = createParentAndSonMenu();
        Long sonId = sonMenuDO.getMenuId();
        MenuSaveVO reqVO = randomPojo(MenuSaveVO.class, o -> {
            o.setId(sonId);
            o.setName("testSonName"); // 修改名字
            o.setParentId(sonMenuDO.getParentId());
            o.setType(MenuTypeEnum.MENU.getType());
        });

        menuService.updateMenu(reqVO);
        MenuDO dbMenu = menuMapper.selectById(sonId);
        assertPojoEquals(reqVO, dbMenu);
    }

    /**
     * 父菜单变为按钮会使下级从导航消失。保留原层级，仍允许把叶子改为按钮。
     *
     * @since 1.0.0
     */
    @Test
    void onlyLeafCanBecomeButton() {
        MenuDO child = createParentAndSonMenu();
        Long parentId = child.getParentId();
        MenuSaveVO change = new MenuSaveVO().setId(parentId).setParentId(ID_ROOT)
                .setName("操作").setType(MenuTypeEnum.BUTTON.getType()).setSort(1)
                .setStatus(CommonStatusEnum.ENABLE.getStatus());

        assertServiceException(() -> menuService.updateMenu(change), MENU_PARENT_NOT_DIR_OR_MENU);
        assertEquals(MenuTypeEnum.MENU.getType(), menuMapper.selectById(parentId).getType());
        assertEquals(parentId, menuMapper.selectById(child.getMenuId()).getParentId());

        menuService.updateMenu(change.setId(child.getMenuId()).setParentId(parentId));
        assertEquals(MenuTypeEnum.BUTTON.getType(), menuMapper.selectById(child.getMenuId()).getType());
    }

    /**
     * 验证 updateMenu 在 sonIdNotExist 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMenu_sonIdNotExist() {
        MenuSaveVO reqVO = randomPojo(MenuSaveVO.class);
        assertServiceException(() -> menuService.updateMenu(reqVO), MENU_NOT_EXISTS);
    }

    /**
     * 验证 deleteMenu 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteMenu_success() {
        MenuDO menuDO = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menuDO);
        Long id = menuDO.getMenuId();

        menuService.deleteMenu(id);
        MenuDO dbMenuDO = menuMapper.selectById(id);
        assertNull(dbMenuDO);
        verify(permissionService).processMenuDeleted(id);
    }

    /**
     * 验证 deleteMenu 在 menuNotExist 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteMenu_menuNotExist() {
        assertServiceException(() -> menuService.deleteMenu(randomLongId()),
                MENU_NOT_EXISTS);
    }

    /**
     * 验证 deleteMenu 在 existChildren 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteMenu_existChildren() {
        // mock 数据（构造父子菜单）
        MenuDO sonMenu = createParentAndSonMenu();
        Long parentId = sonMenu.getParentId();

        // 调用并断言异常
        assertServiceException(() -> menuService.deleteMenu(parentId), MENU_EXISTS_CHILDREN);
    }

    /**
     * 逐项核对 getMenuList 在 all 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList_all() {
        MenuDO menu100 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu101);

        List<MenuDO> list = menuService.getMenuList();
        assertEquals(2, list.size());
        assertPojoEquals(menu100, list.get(0));
        assertPojoEquals(menu101, list.get(1));
    }

    /**
     * 逐项核对 getMenuList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList() {
        MenuDO menuDO = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setName("芋艿").setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menuDO);
        // 测试 status 不匹配
        menuMapper.insert(cloneIgnoreId(menuDO, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 name 不匹配
        menuMapper.insert(cloneIgnoreId(menuDO, o -> o.setName("艿")));
        MenuListReqVO reqVO = new MenuListReqVO().setName("芋").setStatus(CommonStatusEnum.ENABLE.getStatus());

        List<MenuDO> result = menuService.getMenuList(reqVO);
        assertEquals(1, result.size());
        assertPojoEquals(menuDO, result.get(0));
    }

    /**
     * 逐项核对 getMenuListByTenant 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuListByTenant() {
        MenuDO menu100 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(100L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(101L).setStatus(CommonStatusEnum.DISABLE.getStatus()));
        menuMapper.insert(menu101);
        MenuDO menu102 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(102L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu102);
        when(tenantService.getCurrentPackageMenuIds()).thenReturn(Optional.of(asSet(100L, 101L)));
        MenuListReqVO reqVO = new MenuListReqVO().setStatus(CommonStatusEnum.ENABLE.getStatus());

        List<MenuDO> result = menuService.getMenuListByTenant(reqVO);
        assertEquals(1, result.size());
        assertPojoEquals(menu100, result.get(0));
    }

    /**
     * 核对 getMenuListByTenant 在 tenantDisable 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuListByTenant_tenantDisable() {
        MenuDO menu100 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(100L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(101L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu101);
        when(tenantService.getCurrentPackageMenuIds()).thenReturn(Optional.empty());
        MenuListReqVO reqVO = new MenuListReqVO().setStatus(CommonStatusEnum.ENABLE.getStatus());

        List<MenuDO> result = menuService.getMenuListByTenant(reqVO);
        // 断言：返回全部菜单
        assertEquals(asSet(100L, 101L), convertSet(result, MenuDO::getMenuId));
    }

    /**
     * 核对 getMenuListByTenant 在 systemTenant 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuListByTenant_systemTenant() {
        MenuDO menu100 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(100L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(101L).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        menuMapper.insert(menu101);
        when(tenantService.getCurrentPackageMenuIds()).thenReturn(Optional.empty());
        MenuListReqVO reqVO = new MenuListReqVO();

        List<MenuDO> result = menuService.getMenuListByTenant(reqVO);
        // 断言：返回全部菜单
        assertEquals(asSet(100L, 101L), convertSet(result, MenuDO::getMenuId));
    }

    /**
     * 核对 getMenuListByTenant 在 visitTenant 场景下的调用参数与执行次数。
     *
     * @param superAdmin 是否为超级管理员
     * @since 1.0.0
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void testGetMenuListByTenant_visitTenant(boolean superAdmin) {
        // mock 数据：访问租户的套餐只开通菜单 100
        int status = CommonStatusEnum.ENABLE.getStatus();
        menuMapper.insert(randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(100L).setStatus(status)));
        menuMapper.insert(randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(101L).setStatus(status)));
        menuMapper.insert(randomPojo(MenuDO.class,
                o -> o.setMenuId(102L).setStatus(CommonStatusEnum.DISABLE.getStatus())));
        when(tenantService.getCurrentPackageMenuIds()).thenAnswer(invocation -> {
            assertEquals(121L, TenantContextHolder.getTenantId());
            return Optional.of(asSet(100L));
        });
        // mock 方法：在登录租户查询用户角色
        SecurityFrameworkUtils.setLoginUser(new LoginUser().setId(10L).setTenantId(1L).setVisitTenantId(121L),
                new MockHttpServletRequest());
        when(permissionService.hasAnyRoles(10L, RoleCodeEnum.SUPER_ADMIN.getCode())).thenAnswer(invocation -> {
            assertEquals(1L, TenantContextHolder.getTenantId());
            return superAdmin;
        });
        MenuListReqVO reqVO = new MenuListReqVO().setStatus(status);

        TenantUtils.execute(121L, () -> {
            List<MenuDO> result = menuService.getMenuListByTenant(reqVO);
            // 平台访问普通租户时也遵守目标套餐，不展示平台专属菜单。
            assertEquals(asSet(100L), convertSet(result, MenuDO::getMenuId));
            assertEquals(121L, TenantContextHolder.getTenantId());
        });
        verify(tenantService).getCurrentPackageMenuIds();
        verify(tenantService, never()).getTenant(any());
        verify(permissionService, never()).hasAnyRoles(10L, RoleCodeEnum.SUPER_ADMIN.getCode());
    }

    /**
     * 核对 getMenuIdListByPermissionFromCache 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuIdListByPermissionFromCache() {
        MenuDO menu100 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu101);
        String permission = menu100.getPermission();

        List<Long> ids = menuService.getMenuIdListByPermissionFromCache(permission);
        assertEquals(1, ids.size());
        assertEquals(menu100.getMenuId(), ids.get(0));
    }

    /**
     * 逐项核对 getMenuList 在 ids 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList_ids() {
        MenuDO menu100 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu100);
        MenuDO menu101 = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu101);
        Collection<Long> ids = Collections.singleton(menu100.getMenuId());

        List<MenuDO> list = menuService.getMenuList(ids);
        assertEquals(1, list.size());
        assertPojoEquals(menu100, list.get(0));
    }

    /**
     * 验证 getMenuList 在 idsEmpty 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList_idsEmpty() {
        assertTrue(menuService.getMenuList((Collection<Long>) null).isEmpty());
        assertTrue(menuService.getMenuList(Collections.emptyList()).isEmpty());
        // 断言：不查询数据库
        verify(menuMapper, never()).selectByIds(anyCollection());
    }

    /**
     * 验证 getMenuList 在 idsMoreThanBatchSize 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList_idsMoreThanBatchSize() {
        // mock 数据（1001 个菜单，超过 Oracle IN 的 1000 个限制）
        Set<Long> menuIds = new HashSet<>();
        for (int i = 0; i < 1001; i++) {
            MenuDO menu = buildMenuDO(MenuTypeEnum.MENU, "menu" + i, ID_ROOT);
            menuMapper.insert(menu);
            menuIds.add(menu.getMenuId());
        }
        // mock 数据（已删除的菜单）
        MenuDO deletedMenu = buildMenuDO(MenuTypeEnum.MENU, "deleted", ID_ROOT);
        menuMapper.insert(deletedMenu);
        menuMapper.deleteById(deletedMenu.getMenuId());
        // 准备参数（包含重复、不存在、已删除的编号）
        List<Long> ids = new ArrayList<>(menuIds);
        ids.add(ids.get(0));
        ids.add(Long.MAX_VALUE);
        ids.add(deletedMenu.getMenuId());

        List<MenuDO> list = menuService.getMenuList(ids);
        // 断言：结果完整，且不重复
        assertEquals(1001, list.size());
        assertEquals(menuIds, convertSet(list, MenuDO::getMenuId));
        // 断言：每批 IN 不超过 1000 个（Oracle 限制）
        ArgumentCaptor<Collection<Long>> batchIdsCaptor = ArgumentCaptor.captor();
        verify(menuMapper, atLeastOnce()).selectByIds(batchIdsCaptor.capture());
        for (Collection<Long> batchIds : batchIdsCaptor.getAllValues()) {
            assertTrue(batchIds.size() <= 1000);
        }
    }

    /**
     * 逐项核对 getMenu 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenu() {
        MenuDO menu = randomPojo(MenuDO.class).setTenantNavigation(false);
        menuMapper.insert(menu);
        Long id = menu.getMenuId();

        MenuDO dbMenu = menuService.getMenu(id);
        assertPojoEquals(menu, dbMenu);
    }

    /**
     * 验证 validateParentMenu 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentMenu_success() {
        MenuDO menuDO = buildMenuDO(MenuTypeEnum.MENU, "parent", 0L);
        menuMapper.insert(menuDO);
        Long parentId = menuDO.getMenuId();

        // 调用，无需断言
        menuService.validateParentMenu(parentId, null);
    }

    /**
     * 验证 validateParentMenu 在 canNotSetSelfToBeParent 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentMenu_canNotSetSelfToBeParent() {
        assertServiceException(() -> menuService.validateParentMenu(1L, 1L),
                MENU_PARENT_ERROR);
    }

    /**
     * 验证 validateParentMenu 在 parentNotExist 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentMenu_parentNotExist() {
        assertServiceException(() -> menuService.validateParentMenu(randomLongId(), null),
                MENU_PARENT_NOT_EXISTS);
    }

    /**
     * 验证 validateParentMenu 在 parentTypeError 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentMenu_parentTypeError() {
        MenuDO menuDO = buildMenuDO(MenuTypeEnum.BUTTON, "parent", 0L);
        menuMapper.insert(menuDO);
        Long parentId = menuDO.getMenuId();

        assertServiceException(() -> menuService.validateParentMenu(parentId, null),
                MENU_PARENT_NOT_DIR_OR_MENU);
    }

    /**
     * 验证 validateMenu 在 Name_success 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateMenu_Name_success() {
        // mock 父子菜单
        MenuDO sonMenu = createParentAndSonMenu();
        Long parentId = sonMenu.getParentId();
        Long otherSonMenuId = randomLongId();
        String otherSonMenuName = randomString();

        // 调用，无需断言
        menuService.validateMenuName(parentId, otherSonMenuName, otherSonMenuId);
    }

    /**
     * 验证 validateMenu 在 sonMenuNameNameDuplicate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateMenu_sonMenuNameNameDuplicate() {
        // mock 父子菜单
        MenuDO sonMenu = createParentAndSonMenu();
        Long parentId = sonMenu.getParentId();
        Long otherSonMenuId = randomLongId();
        String otherSonMenuName = sonMenu.getName(); //相同名称

        assertServiceException(() -> menuService.validateMenuName(parentId, otherSonMenuName, otherSonMenuId),
                MENU_NAME_DUPLICATE);
    }

    // ====================== 初始化方法 ======================

    /**
     * 插入父子菜单，返回子菜单。
     *
     * @return 子菜单
     * @since 1.0.0
     */
    private MenuDO createParentAndSonMenu() {
        // 构造父子菜单
        MenuDO parentMenuDO = buildMenuDO(MenuTypeEnum.MENU, "parent", ID_ROOT);
        menuMapper.insert(parentMenuDO);
        // 构建子菜单
        MenuDO sonMenuDO = buildMenuDO(MenuTypeEnum.MENU, "testSonName",
                parentMenuDO.getMenuId());
        menuMapper.insert(sonMenuDO);
        return sonMenuDO;
    }

    /**
     * 构建菜单数据对象。
     *
     * @param type 类型
     * @param name 名称
     * @param parentId 上级编号
     * @return 菜单数据对象
     * @since 1.0.0
     */
    private MenuDO buildMenuDO(MenuTypeEnum type, String name, Long parentId) {
        return buildMenuDO(type, name, parentId, randomCommonStatus());
    }

    /**
     * 构建菜单数据对象。
     *
     * @param type 类型
     * @param name 名称
     * @param parentId 上级编号
     * @param status 状态
     * @return 菜单数据对象
     * @since 1.0.0
     */
    private MenuDO buildMenuDO(MenuTypeEnum type, String name, Long parentId, Integer status) {
        return randomPojo(MenuDO.class, o -> o.setTenantNavigation(false).setMenuId(null).setName(name).setParentId(parentId)
                .setType(type.getType()).setStatus(status));
    }

    /**
     * 平台菜单不能挂到自身后代下，避免破坏所有租户共用的导航。
     *
     * @since 1.0.0
     */
    @Test
    public void testCannotMoveMenuUnderDescendant() {
        MenuDO root = randomPojo(MenuDO.class, row -> row.setParentId(ID_ROOT).setType(MenuTypeEnum.DIR.getType()));
        menuMapper.insert(root);
        MenuDO child = randomPojo(MenuDO.class, row -> row.setParentId(root.getMenuId()).setType(MenuTypeEnum.DIR.getType()));
        menuMapper.insert(child);
        assertServiceException(() -> menuService.validateParentMenu(child.getMenuId(), root.getMenuId()), MENU_PARENT_ERROR);
    }

    /**
     * 不可达的历史菜单不得阻断正常分支，结果仍按传入顺序排列。
     *
     * @since 1.0.0
     */
    @Test
    public void testEnabledMenuOrderWithCycleAndMissingParent() {
        MenuDO parent = new MenuDO().setMenuId(1L).setParentId(ID_ROOT).setStatus(0);
        MenuDO child = new MenuDO().setMenuId(2L).setParentId(1L).setStatus(0);
        MenuDO orphan = new MenuDO().setMenuId(3L).setParentId(99L).setStatus(0);
        MenuDO cycle = new MenuDO().setMenuId(4L).setParentId(5L).setStatus(0);
        MenuDO reverse = new MenuDO().setMenuId(5L).setParentId(4L).setStatus(0);
        MenuDO disabled = new MenuDO().setMenuId(6L).setParentId(ID_ROOT).setStatus(1);
        MenuDO hidden = new MenuDO().setMenuId(7L).setParentId(6L).setStatus(0);
        assertEquals(Arrays.asList(child, parent), menuService.filterDisableMenus(
                Arrays.asList(child, orphan, cycle, reverse, hidden, parent, disabled)));
    }

    /**
     * 普通租户的空套餐不能退化为平台全量菜单。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testEmptyPackageHidesStandardMenus() {
        menuMapper.insert(randomPojo(MenuDO.class, menu -> menu.setMenuId(100L).setTenantNavigation(false)));
        when(tenantService.getCurrentPackageMenuIds()).thenReturn(Optional.of(Collections.emptySet()));

        assertTrue(menuService.getMenuListByTenant(new MenuListReqVO()).isEmpty());
        assertEquals(asSet(100L), convertSet(menuService.getMenuList(), MenuDO::getMenuId));
    }

}
