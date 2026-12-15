package com.ruoyi.system.tenant.service;

import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.permission.model.entity.MenuDO;
import java.util.Collections;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.mapper.TenantPackageMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link TenantPackageServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(TenantPackageServiceImpl.class)
public class TenantPackageServiceImplTest extends BaseDbUnitTest {

    /**
     * 租户套餐服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantPackageServiceImpl tenantPackageService;

    /**
     * 租户套餐数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantPackageMapper tenantPackageMapper;

    /**
     * 模拟租户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantService tenantService;

    /**
     * 验证 createTenantPackage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateTenantPackage_success() {
        TenantPackageSaveReqVO reqVO = randomPojo(TenantPackageSaveReqVO.class,
                o -> o.setStatus(randomCommonStatus()))
                .setId(null); // 防止 id 被赋值

        reqVO.setMenuIds(Collections.singleton(1000000000001L));
        assertServiceException(() -> tenantPackageService.createTenantPackage(reqVO), MENU_NOT_EXISTS);
        menuMapper.insert(randomPojo(MenuDO.class).setMenuId(1L));
        reqVO.setMenuIds(Collections.singleton(1L));
        Long tenantPackageId = tenantPackageService.createTenantPackage(reqVO);
        assertNotNull(tenantPackageId);
        TenantPackageDO tenantPackage = tenantPackageMapper.selectById(tenantPackageId);
        assertPojoEquals(reqVO, tenantPackage, "id");
    }

    /**
     * 验证 updateTenantPackage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateTenantPackage_success() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class,
                o -> o.setStatus(randomCommonStatus()));
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据
        TenantPackageSaveReqVO reqVO = randomPojo(TenantPackageSaveReqVO.class, o -> {
            o.setId(dbTenantPackage.getTenantPackageId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
        });
        menuMapper.insert(randomPojo(MenuDO.class).setMenuId(2L));
        reqVO.setMenuIds(Collections.singleton(2L));
        Long tenantId01 = randomLongId();
        Long tenantId02 = randomLongId();
        when(tenantService.getTenantListByPackageId(eq(reqVO.getId()))).thenReturn(
                asList(randomPojo(TenantDO.class, o -> o.setTenantId(tenantId01)),
                        randomPojo(TenantDO.class, o -> o.setTenantId(tenantId02))));

        tenantPackageService.updateTenantPackage(reqVO);
        TenantPackageDO tenantPackage = tenantPackageMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, tenantPackage);
        // 校验调用租户的菜单
        verify(tenantService).updateTenantRoleMenu(eq(tenantId01), eq(reqVO.getMenuIds()));
        verify(tenantService).updateTenantRoleMenu(eq(tenantId02), eq(reqVO.getMenuIds()));
    }

    /**
     * 验证 updateTenantPackage 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateTenantPackage_notExists() {
        TenantPackageSaveReqVO reqVO = randomPojo(TenantPackageSaveReqVO.class);

        assertServiceException(() -> tenantPackageService.updateTenantPackage(reqVO), TENANT_PACKAGE_NOT_EXISTS);
    }

    /**
     * 验证 deleteTenantPackage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenantPackage_success() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class);
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据
        Long id = dbTenantPackage.getTenantPackageId();
        // mock 租户未使用该套餐
        when(tenantService.getTenantCountByPackageId(eq(id))).thenReturn(0L);

        tenantPackageService.deleteTenantPackage(id);
       assertNull(tenantPackageMapper.selectById(id));
    }

    /**
     * 验证 deleteTenantPackage 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenantPackage_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> tenantPackageService.deleteTenantPackage(id), TENANT_PACKAGE_NOT_EXISTS);
    }

    /**
     * 验证 deleteTenantPackage 在 used 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteTenantPackage_used() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class);
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据
        Long id = dbTenantPackage.getTenantPackageId();
        // mock 租户在使用该套餐
        when(tenantService.getTenantCountByPackageId(eq(id))).thenReturn(1L);

        assertServiceException(() -> tenantPackageService.deleteTenantPackage(id), TENANT_PACKAGE_USED);
    }

    /**
     * 逐项核对 getTenantPackagePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantPackagePage() {
       TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class, o -> { // 等会查询到
           o.setName("芋道源码");
           o.setStatus(CommonStatusEnum.ENABLE.getStatus());
           o.setRemark("源码解析");
           o.setCreateTime(buildTime(2022, 10, 10));
       });
       tenantPackageMapper.insert(dbTenantPackage);
       // 测试 name 不匹配
       tenantPackageMapper.insert(cloneIgnoreId(dbTenantPackage, o -> o.setName("源码")));
       // 测试 status 不匹配
       tenantPackageMapper.insert(cloneIgnoreId(dbTenantPackage, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
       // 测试 remark 不匹配
       tenantPackageMapper.insert(cloneIgnoreId(dbTenantPackage, o -> o.setRemark("解析")));
       // 测试 createTime 不匹配
       tenantPackageMapper.insert(cloneIgnoreId(dbTenantPackage, o -> o.setCreateTime(buildTime(2022, 11, 11))));
       TenantPackagePageReqVO reqVO = new TenantPackagePageReqVO();
       reqVO.setName("芋道");
       reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
       reqVO.setRemark("源码");
       reqVO.setCreateTime(buildBetweenTime(2022, 10, 9, 2022, 10, 11));

       PageResult<TenantPackageDO> pageResult = tenantPackageService.getTenantPackagePage(reqVO);
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbTenantPackage, pageResult.getList().get(0));
    }

    /**
     * 验证 validTenantPackage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenantPackage_success() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class,
                o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据

        TenantPackageDO result = tenantPackageService.validTenantPackage(dbTenantPackage.getTenantPackageId());
        assertPojoEquals(dbTenantPackage, result);
    }

    /**
     * 验证 validTenantPackage 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenantPackage_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> tenantPackageService.validTenantPackage(id), TENANT_PACKAGE_NOT_EXISTS);
    }

    /**
     * 验证 validTenantPackage 在 disable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidTenantPackage_disable() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class,
                o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据

        assertServiceException(() -> tenantPackageService.validTenantPackage(dbTenantPackage.getTenantPackageId()),
                TENANT_PACKAGE_DISABLE, dbTenantPackage.getName());
    }

    /**
     * 逐项核对 getTenantPackage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantPackage() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class);
        tenantPackageMapper.insert(dbTenantPackage);// @Sql: 先插入出一条存在的数据

        TenantPackageDO result = tenantPackageService.getTenantPackage(dbTenantPackage.getTenantPackageId());
        assertPojoEquals(result, dbTenantPackage);
    }

    /**
     * 逐项核对 getTenantPackageListByStatus 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTenantPackageListByStatus() {
        TenantPackageDO dbTenantPackage = randomPojo(TenantPackageDO.class,
                o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        tenantPackageMapper.insert(dbTenantPackage);
        // 测试 status 不匹配
        tenantPackageMapper.insert(cloneIgnoreId(dbTenantPackage,
                o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));

        List<TenantPackageDO> list = tenantPackageService.getTenantPackageListByStatus(
                CommonStatusEnum.ENABLE.getStatus());
        assertEquals(1, list.size());
        assertPojoEquals(dbTenantPackage, list.get(0));
    }

    /**
     * 用于校验套餐中的标准菜单。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuMapper menuMapper;

}
