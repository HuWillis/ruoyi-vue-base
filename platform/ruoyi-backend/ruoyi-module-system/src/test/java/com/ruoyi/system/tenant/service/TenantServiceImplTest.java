package com.ruoyi.system.tenant.service;

import cn.hutool.core.util.ReflectUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.permission.model.enums.RoleTypeEnum;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.tenant.mapper.TenantMapper;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.model.vo.TenantPageReqVO;
import com.ruoyi.system.tenant.model.vo.TenantSaveReqVO;
import com.ruoyi.system.tenant.service.handler.TenantInfoHandler;
import com.ruoyi.system.user.service.AdminUserService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static com.ruoyi.system.tenant.model.entity.TenantDO.PACKAGE_ID_SYSTEM;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link TenantServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({TenantServiceImpl.class, TenantDefaultsInitializer.class, DictCatalog.class})
public class TenantServiceImplTest extends BaseDbUnitTest {

    /**
     * 租户服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantServiceImpl tenantService;

    /**
     * 租户数据访问接口。
     *
     * @since 1.0.0
     */
    @MockitoSpyBean
    private TenantMapper tenantMapper;

    /**
     * 租户隔离和忽略路径配置。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantProperties tenantProperties;
    /**
     * 模拟租户套餐服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantPackageService tenantPackageService;
    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminUserService userService;
    /**
     * 模拟角色服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private RoleService roleService;
    /**
     * 模拟权限服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PermissionService permissionService;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        // 清理租户上下文
        TenantContextHolder.clear();
    }

    /**
     * 核对 getTenantIdList 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantIdList() {
        tenantMapper.insert(randomPojo(TenantDO.class, o -> o.setTenantId(1L)
                .setStatus(CommonStatusEnum.ENABLE.getStatus()).setExpireTime(LocalDateTime.now().plusDays(1))));
        tenantMapper.insert(randomPojo(TenantDO.class, o -> o.setTenantId(2L)
                .setStatus(CommonStatusEnum.DISABLE.getStatus()).setExpireTime(LocalDateTime.now().plusDays(1))));
        tenantMapper.insert(randomPojo(TenantDO.class, o -> o.setTenantId(3L)
                .setStatus(CommonStatusEnum.ENABLE.getStatus()).setExpireTime(LocalDateTime.now().minusDays(1))));

        List<Long> result = tenantService.getTenantIdList();
        assertEquals(Collections.singletonList(1L), result);
    }

    /**
     * 验证 validTenant 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenant_notExists() {
        assertServiceException(() -> tenantService.validTenant(randomLongId()), TENANT_NOT_EXISTS);
    }

    /**
     * 验证 validTenant 在 disable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenant_disable() {
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setTenantId(1L).setStatus(CommonStatusEnum.DISABLE.getStatus()));
        tenantMapper.insert(tenant);

        // 调用，并断言业务异常
        assertServiceException(() -> tenantService.validTenant(1L), TENANT_DISABLE, tenant.getName());
    }

    /**
     * 验证 validTenant 在 expired 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenant_expired() {
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setTenantId(1L).setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setExpireTime(buildTime(2020, 2, 2)));
        tenantMapper.insert(tenant);

        // 调用，并断言业务异常
        assertServiceException(() -> tenantService.validTenant(1L), TENANT_EXPIRE, tenant.getName());
    }

    /**
     * 验证 validTenant 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenant_success() {
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setTenantId(1L).setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setExpireTime(LocalDateTime.now().plusDays(1)));
        tenantMapper.insert(tenant);

        // 调用，并断言业务异常
        tenantService.validTenant(1L);
    }

    /**
     * 逐项核对 createTenant 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateTenant() {
        // mock 套餐 100L
        TenantPackageDO tenantPackage = randomPojo(TenantPackageDO.class, o -> o.setTenantPackageId(100L));
        when(tenantPackageService.validTenantPackage(eq(100L))).thenReturn(tenantPackage);
        // mock 角色 200L
        when(roleService.createRole(argThat(role -> {
            assertEquals(RoleCodeEnum.TENANT_ADMIN.getName(), role.getName());
            assertEquals(RoleCodeEnum.TENANT_ADMIN.getCode(), role.getCode());
            assertEquals(0, role.getSort());
            assertEquals("系统自动生成", role.getRemark());
            return true;
        }), eq(RoleTypeEnum.SYSTEM.getType()))).thenReturn(200L);
        // mock 用户 300L
        when(userService.createUser(argThat(user -> {
            assertEquals("yunai", user.getUsername());
            assertEquals("yuanma", user.getPassword());
            assertEquals("芋道", user.getNickname());
            assertEquals("15601691300", user.getMobile());
            return true;
        }))).thenReturn(300L);

        TenantSaveReqVO reqVO = randomPojo(TenantSaveReqVO.class, o -> {
            o.setContactName("芋道");
            o.setContactMobile("15601691300");
            o.setPackageId(100L);
            o.setStatus(randomCommonStatus());
            o.setWebsites(singletonList("https://www.iocoder.cn"));
            o.setUsername("yunai");
            o.setPassword("yuanma");
        }).setId(null); // 设置为 null，方便后面校验

        Long tenantId = tenantService.createTenant(reqVO);
        assertNotNull(tenantId);
        TenantDO tenant = tenantMapper.selectById(tenantId);
        assertPojoEquals(reqVO, tenant, "id");
        assertEquals(300L, tenant.getContactUserId());
        // verify 分配权限
        verify(permissionService).assignRoleMenu(eq(200L), same(tenantPackage.getMenuIds()));
        // verify 分配角色
        verify(permissionService).assignUserRole(eq(300L), eq(singleton(200L)));
    }

    /**
     * 验证 updateTenant 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testUpdateTenant_success() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> o.setStatus(randomCommonStatus()));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        TenantSaveReqVO reqVO = randomPojo(TenantSaveReqVO.class, o -> {
            o.setId(dbTenant.getTenantId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
            o.setWebsites(singletonList(randomString()));
        });

        // mock 套餐
        TenantPackageDO tenantPackage = randomPojo(TenantPackageDO.class,
                o -> o.setMenuIds(asSet(200L, 201L)));
        when(tenantPackageService.validTenantPackage(eq(reqVO.getPackageId()))).thenReturn(tenantPackage);
        tenantService.updateTenant(reqVO);
        TenantDO tenant = tenantMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, tenant);
        verify(permissionService).syncTenantRoleMenus(tenantPackage.getMenuIds());
    }

    /**
     * 验证 updateTenant 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testUpdateTenant_notExists() {
        TenantSaveReqVO reqVO = randomPojo(TenantSaveReqVO.class);

        assertServiceException(() -> tenantService.updateTenant(reqVO), TENANT_NOT_EXISTS);
    }

    /**
     * 验证 updateTenant 在 system 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testUpdateTenant_system() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> o.setPackageId(PACKAGE_ID_SYSTEM));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        TenantSaveReqVO reqVO = randomPojo(TenantSaveReqVO.class, o -> {
            o.setId(dbTenant.getTenantId()); // 设置更新的 ID
        });

        // 调用，校验业务异常
        assertServiceException(() -> tenantService.updateTenant(reqVO), TENANT_CAN_NOT_UPDATE_SYSTEM);
    }

    /**
     * 验证 deleteTenant 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenant_success() {
        TenantDO dbTenant = randomPojo(TenantDO.class,
                o -> o.setStatus(randomCommonStatus()));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        Long id = dbTenant.getTenantId();

        tenantService.deleteTenant(id);
        assertNull(tenantMapper.selectById(id));
    }

    /**
     * 验证 deleteTenant 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenant_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> tenantService.deleteTenant(id), TENANT_NOT_EXISTS);
    }

    /**
     * 验证 deleteTenant 在 system 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenant_system() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> o.setPackageId(PACKAGE_ID_SYSTEM));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        Long id = dbTenant.getTenantId();

        assertServiceException(() -> tenantService.deleteTenant(id), TENANT_CAN_NOT_UPDATE_SYSTEM);
    }

    /** 重复编号只删除一次，批量校验不应退化成逐个查询。 */
    @Test
    void deleteTenantListChecksTheWholeBatch() {
        TenantDO first = randomPojo(TenantDO.class, tenant -> tenant.setPackageId(10L));
        TenantDO second = randomPojo(TenantDO.class, tenant -> tenant.setPackageId(10L));
        tenantMapper.insert(first);
        tenantMapper.insert(second);
        List<Long> ids = Arrays.asList(first.getTenantId(), second.getTenantId(), first.getTenantId());

        tenantService.deleteTenantList(ids);

        verify(tenantMapper, never()).selectById(anyLong());
        verify(tenantMapper).selectListForUpdate(any(), anyCollection());
        assertTrue(tenantMapper.selectByIds(ids).isEmpty());
    }

    /** 按请求顺序报告首个错误，包含系统租户或缺失编号时保留所有记录。 */
    @Test
    void rejectInvalidTenantBatchWithoutPartialDeletion() {
        TenantDO ordinary = randomPojo(TenantDO.class, tenant -> tenant.setPackageId(10L));
        TenantDO system = randomPojo(TenantDO.class, tenant -> tenant.setPackageId(PACKAGE_ID_SYSTEM));
        tenantMapper.insert(ordinary);
        tenantMapper.insert(system);
        Long id = ordinary.getTenantId();
        Long systemId = system.getTenantId();

        assertServiceException(() -> tenantService.deleteTenantList(Arrays.asList(id, systemId, -1L)),
                TENANT_CAN_NOT_UPDATE_SYSTEM);
        assertServiceException(() -> tenantService.deleteTenantList(Arrays.asList(id, -1L, systemId)),
                TENANT_NOT_EXISTS);
        assertEquals(2, tenantMapper.selectByIds(Arrays.asList(id, systemId)).size());
    }

    /**
     * 逐项核对 getTenant 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenant() {
        TenantDO dbTenant = randomPojo(TenantDO.class);
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        Long id = dbTenant.getTenantId();

        TenantDO result = tenantService.getTenant(id);
        assertPojoEquals(result, dbTenant);
    }

    /**
     * 逐项核对 getTenantPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantPage() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> { // 等会查询到
            o.setName("芋道源码");
            o.setContactName("芋艿");
            o.setContactMobile("15601691300");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCreateTime(buildTime(2020, 12, 12));
        });
        tenantMapper.insert(dbTenant);
        // 测试 name 不匹配
        tenantMapper.insert(cloneIgnoreId(dbTenant, o -> o.setName(randomString())));
        // 测试 contactName 不匹配
        tenantMapper.insert(cloneIgnoreId(dbTenant, o -> o.setContactName(randomString())));
        // 测试 contactMobile 不匹配
        tenantMapper.insert(cloneIgnoreId(dbTenant, o -> o.setContactMobile(randomString())));
        // 测试 status 不匹配
        tenantMapper.insert(cloneIgnoreId(dbTenant, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 createTime 不匹配
        tenantMapper.insert(cloneIgnoreId(dbTenant, o -> o.setCreateTime(buildTime(2021, 12, 12))));
        TenantPageReqVO reqVO = new TenantPageReqVO();
        reqVO.setName("芋道");
        reqVO.setContactName("艿");
        reqVO.setContactMobile("1560");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCreateTime(buildBetweenTime(2020, 12, 1, 2020, 12, 24));

        PageResult<TenantDO> pageResult = tenantService.getTenantPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbTenant, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getTenantByName 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantByName() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> o.setName("芋道"));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据

        TenantDO result = tenantService.getTenantByName("芋道");
        assertPojoEquals(result, dbTenant);
    }

    /**
     * 逐项核对 getTenantByWebsite 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantByWebsite() {
        TenantDO dbTenant = randomPojo(TenantDO.class, o -> o.setWebsites(singletonList("https://www.iocoder.cn")));
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据

        TenantDO result = tenantService.getTenantByWebsite("https://www.iocoder.cn");
        assertPojoEquals(result, dbTenant);
    }

    /**
     * 逐项核对 getTenantListByPackageId 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testGetTenantListByPackageId() {
        TenantDO dbTenant1 = randomPojo(TenantDO.class, o -> o.setPackageId(1L));
        tenantMapper.insert(dbTenant1);// @Sql: 先插入出一条存在的数据
        TenantDO dbTenant2 = randomPojo(TenantDO.class, o -> o.setPackageId(2L));
        tenantMapper.insert(dbTenant2);// @Sql: 先插入出一条存在的数据

        List<TenantDO> result = tenantService.getTenantListByPackageId(1L);
        assertEquals(1, result.size());
        assertPojoEquals(dbTenant1, result.get(0));
        assertEquals(Collections.singletonList(dbTenant1.getTenantId()), tenantService.lockTenantIdsByPackageId(1L));
        assertTrue(tenantService.lockTenantIdsByPackageId(3L).isEmpty());
    }

    /**
     * 核对 getTenantCountByPackageId 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantCountByPackageId() {
        TenantDO dbTenant1 = randomPojo(TenantDO.class, o -> o.setPackageId(1L));
        tenantMapper.insert(dbTenant1);// @Sql: 先插入出一条存在的数据
        TenantDO dbTenant2 = randomPojo(TenantDO.class, o -> o.setPackageId(2L));
        tenantMapper.insert(dbTenant2);// @Sql: 先插入出一条存在的数据

        Long count = tenantService.getTenantCountByPackageId(1L);
        assertEquals(1, count);
    }

    /**
     * 验证 handleTenant 在 missingProperties_skipsHandlers 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testHandleTenant_missingProperties_skipsHandlers() {
        TenantInfoHandler infoHandler = mock(TenantInfoHandler.class);
        // mock 关闭多租户后，可选的配置属性未注入
        ReflectUtil.setFieldValue(tenantService, "tenantProperties", null);
        try {
            tenantService.handleTenantInfo(infoHandler);
            assertFalse(tenantService.getCurrentPackageMenuIds().isPresent());
            verifyNoInteractions(infoHandler, tenantPackageService);
        } finally {
            ReflectUtil.setFieldValue(tenantService, "tenantProperties", tenantProperties);
        }
    }

    /**
     * 核对 handleTenantInfo 在 disable 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testHandleTenantInfo_disable() {
        TenantInfoHandler handler = mock(TenantInfoHandler.class);
        // mock 禁用
        when(tenantProperties.getEnable()).thenReturn(false);

        tenantService.handleTenantInfo(handler);
        verify(handler, never()).handle(any());
    }

    /**
     * 验证 handleTenantInfo 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHandleTenantInfo_success() {
        TenantInfoHandler handler = mock(TenantInfoHandler.class);
        // mock 未禁用
        when(tenantProperties.getEnable()).thenReturn(true);
        // mock 租户
        TenantDO dbTenant = randomPojo(TenantDO.class);
        tenantMapper.insert(dbTenant);// @Sql: 先插入出一条存在的数据
        TenantContextHolder.setTenantId(dbTenant.getTenantId());

        tenantService.handleTenantInfo(handler);
        verify(handler).handle(argThat(argument -> {
            assertPojoEquals(dbTenant, argument);
            return true;
        }));
    }

    /**
     * 单租户模式不查询套餐。
     *
     * @since 1.0.0
     */
    @Test
    public void testCurrentPackageDisabled() {
        when(tenantProperties.getEnable()).thenReturn(false);
        assertFalse(tenantService.getCurrentPackageMenuIds().isPresent());
        verifyNoInteractions(tenantPackageService);
    }

    /**
     * 系统租户直接使用标准菜单，不需要再次加载全量菜单。
     *
     * @since 1.0.0
     */
    @Test
    public void testSystemTenantHasNoPackageLimit() {
        when(tenantProperties.getEnable()).thenReturn(true);
        TenantDO tenant = randomPojo(TenantDO.class, o -> o.setPackageId(PACKAGE_ID_SYSTEM));
        tenantMapper.insert(tenant);
        TenantContextHolder.setTenantId(tenant.getTenantId());

        assertFalse(tenantService.getCurrentPackageMenuIds().isPresent());
        verifyNoInteractions(tenantPackageService);
    }

    /**
     * 普通租户只返回绑定套餐的菜单，缺失租户或套餐时拒绝访问。
     *
     * @since 1.0.0
     */
    @Test
    public void testCurrentTenantPackageRequired() {
        when(tenantProperties.getEnable()).thenReturn(true);
        TenantContextHolder.setTenantId(71L);
        assertServiceException(tenantService::getCurrentPackageMenuIds, TENANT_NOT_EXISTS);

        tenantMapper.insert(randomPojo(TenantDO.class, o -> o.setTenantId(71L).setPackageId(200L)));
        assertServiceException(tenantService::getCurrentPackageMenuIds, TENANT_PACKAGE_NOT_EXISTS);
        when(tenantPackageService.getTenantPackage(200L))
                .thenReturn(new TenantPackageDO().setMenuIds(asSet(100L, 101L)));
        Optional<Set<Long>> menus = tenantService.getCurrentPackageMenuIds();
        assertEquals(Optional.of(asSet(100L, 101L)), menus);
        assertThrows(UnsupportedOperationException.class, () -> menus.get().clear());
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
     * 停用租户仍有套餐归属，只有逻辑删除后才解除占用。空集合不应匹配全表。
     *
     * @since 1.0.0
     */
    @Test
    void checkPackageReferencesAcrossStatuses() {
        TenantDO disabled = randomPojo(TenantDO.class).setPackageId(51L).setStatus(1);
        tenantMapper.insert(disabled);
        assertFalse(tenantService.hasTenantWithAnyPackage(Collections.emptySet()));
        assertFalse(tenantService.hasTenantWithAnyPackage(singleton(52L)));
        assertTrue(tenantService.hasTenantWithAnyPackage(asSet(51L, 52L)));
        tenantMapper.deleteById(disabled.getTenantId());
        assertFalse(tenantService.hasTenantWithAnyPackage(asSet(51L, 52L)));
    }

}
