package com.ruoyi.system.permission.service;

import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.permission.model.vo.role.RolePageReqVO;
import com.ruoyi.system.permission.model.vo.role.RoleSaveReqVO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.mapper.RoleMapper;
import com.ruoyi.system.permission.model.enums.DataScopeEnum;
import com.ruoyi.system.permission.model.enums.RoleTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

/**
 * 验证 RoleServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(RoleServiceImpl.class)
public class RoleServiceImplTest extends BaseDbUnitTest {

    /**
     * 角色服务。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleServiceImpl roleService;

    /**
     * 角色数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleMapper roleMapper;

    /**
     * 模拟权限服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PermissionService permissionService;

    /**
     * 逐项核对 createRole 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateRole() {
        RoleSaveReqVO reqVO = randomPojo(RoleSaveReqVO.class)
                .setId(null)  // 防止 id 被赋值
                .setStatus(randomCommonStatus());

        Long roleId = roleService.createRole(reqVO, null);
        RoleDO roleDO = roleMapper.selectById(roleId);
        assertPojoEquals(reqVO, roleDO, "id");
        assertEquals(RoleTypeEnum.CUSTOM.getType(), roleDO.getType());
        assertEquals(DataScopeEnum.ALL.getScope(), roleDO.getDataScope());
    }

    /**
     * 逐项核对 updateRole 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateRole() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setType(RoleTypeEnum.CUSTOM.getType()));
        roleMapper.insert(roleDO);
        Long id = roleDO.getRoleId();
        RoleSaveReqVO reqVO = randomPojo(RoleSaveReqVO.class, o -> o.setId(id)
                .setStatus(randomCommonStatus()));

        roleService.updateRole(reqVO);
        RoleDO newRoleDO = roleMapper.selectById(id);
        assertPojoEquals(reqVO, newRoleDO);
    }

    /**
     * 核对 updateRoleDataScope 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateRoleDataScope() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setType(RoleTypeEnum.CUSTOM.getType()));
        roleMapper.insert(roleDO);
        Long id = roleDO.getRoleId();
        Integer dataScope = randomEle(DataScopeEnum.values()).getScope();
        Set<Long> dataScopeRoleIds = randomSet(Long.class);

        roleService.updateRoleDataScope(id, dataScope, dataScopeRoleIds);
        RoleDO dbRoleDO = roleMapper.selectById(id);
        assertEquals(dataScope, dbRoleDO.getDataScope());
        assertEquals(dataScopeRoleIds, dbRoleDO.getDataScopeDeptIds());
    }

    /**
     * 验证 deleteRole 的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteRole() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setType(RoleTypeEnum.CUSTOM.getType()));
        roleMapper.insert(roleDO);
        // 参数准备
        Long id = roleDO.getRoleId();

        roleService.deleteRole(id);
        assertNull(roleMapper.selectById(id));
        // verify 删除相关数据
        verify(permissionService).processRoleDeleted(id);
    }

    /**
     * 验证 validateRoleDuplicate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleDuplicate_success() {
        // 调用，不会抛异常
        roleService.validateRoleDuplicate(randomString(), randomString(), null);
    }

    /**
     * 验证 validateRoleDuplicate 在 nameDuplicate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleDuplicate_nameDuplicate() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setName("role_name"));
        roleMapper.insert(roleDO);
        String name = "role_name";

        assertServiceException(() -> roleService.validateRoleDuplicate(name, randomString(), null),
                ROLE_NAME_DUPLICATE, name);
    }

    /**
     * 验证 validateRoleDuplicate 在 codeDuplicate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleDuplicate_codeDuplicate() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setCode("code"));
        roleMapper.insert(roleDO);
        String code = "code";

        assertServiceException(() -> roleService.validateRoleDuplicate(randomString(), code, null),
                ROLE_CODE_DUPLICATE, code);
    }

    /**
     * 验证 insert 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUpdateRole_success() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setType(RoleTypeEnum.CUSTOM.getType()));
        roleMapper.insert(roleDO);
        Long id = roleDO.getRoleId();

        // 调用，无异常
        roleService.validateRoleForUpdate(id);
    }

    /**
     * 验证 validateRoleForUpdate 在 roleIdNotExist 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUpdateRole_roleIdNotExist() {
        assertServiceException(() -> roleService.validateRoleForUpdate(randomLongId()), ROLE_NOT_EXISTS);
    }

    /**
     * 验证 insert 在 systemRoleCanNotBeUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateUpdateRole_systemRoleCanNotBeUpdate() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setType(RoleTypeEnum.SYSTEM.getType()));
        roleMapper.insert(roleDO);
        Long id = roleDO.getRoleId();

        assertServiceException(() -> roleService.validateRoleForUpdate(id),
                ROLE_CAN_NOT_UPDATE_SYSTEM_TYPE_ROLE);
    }

    /**
     * 逐项核对 getRole 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRole() {
        RoleDO roleDO = randomPojo(RoleDO.class);
        roleMapper.insert(roleDO);
        // 参数准备
        Long id = roleDO.getRoleId();

        RoleDO dbRoleDO = roleService.getRole(id);
        assertPojoEquals(roleDO, dbRoleDO);
    }

    /**
     * 逐项核对 getRoleFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleFromCache() {
        // mock 数据（缓存）
        RoleDO roleDO = randomPojo(RoleDO.class);
        roleMapper.insert(roleDO);
        // 参数准备
        Long id = roleDO.getRoleId();

        RoleDO dbRoleDO = roleService.getRoleFromCache(id);
        assertPojoEquals(roleDO, dbRoleDO);
    }

    /**
     * 逐项核对 getRoleListByStatus 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleListByStatus() {
        RoleDO dbRole01 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        roleMapper.insert(dbRole01);
        RoleDO dbRole02 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        roleMapper.insert(dbRole02);

        List<RoleDO> list = roleService.getRoleListByStatus(
                singleton(CommonStatusEnum.ENABLE.getStatus()));
        assertEquals(1, list.size());
        assertPojoEquals(dbRole01, list.get(0));
    }

    /**
     * 逐项核对 getRoleList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleList() {
        RoleDO dbRole01 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        roleMapper.insert(dbRole01);
        RoleDO dbRole02 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        roleMapper.insert(dbRole02);

        List<RoleDO> list = roleService.getRoleList();
        assertEquals(2, list.size());
        assertPojoEquals(dbRole01, list.get(0));
        assertPojoEquals(dbRole02, list.get(1));
    }

    /**
     * 逐项核对 getRoleList 在 ids 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleList_ids() {
        RoleDO dbRole01 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        roleMapper.insert(dbRole01);
        RoleDO dbRole02 = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        roleMapper.insert(dbRole02);
        Collection<Long> ids = singleton(dbRole01.getRoleId());

        List<RoleDO> list = roleService.getRoleList(ids);
        assertEquals(1, list.size());
        assertPojoEquals(dbRole01, list.get(0));
    }

    /**
     * 逐项核对 getRoleListFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRoleListFromCache() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(RoleServiceImpl.class)))
                    .thenReturn(roleService);

            RoleDO dbRole = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
            roleMapper.insert(dbRole);
            // 测试 id 不匹配
            roleMapper.insert(cloneIgnoreId(dbRole, o -> {}));
            Collection<Long> ids = singleton(dbRole.getRoleId());

            List<RoleDO> list = roleService.getRoleListFromCache(ids);
            assertEquals(1, list.size());
            assertPojoEquals(dbRole, list.get(0));
        }
    }

    /**
     * 逐项核对 getRolePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetRolePage() {
        RoleDO dbRole = randomPojo(RoleDO.class, o -> { // 等会查询到
            o.setName("土豆");
            o.setCode("tudou");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCreateTime(buildTime(2022, 2, 8));
        });
        roleMapper.insert(dbRole);
        // 测试 name 不匹配
        roleMapper.insert(cloneIgnoreId(dbRole, o -> o.setName("红薯")));
        // 测试 code 不匹配
        roleMapper.insert(cloneIgnoreId(dbRole, o -> o.setCode("hong")));
        // 测试 createTime 不匹配
        roleMapper.insert(cloneIgnoreId(dbRole, o -> o.setCreateTime(buildTime(2022, 2, 16))));
        RolePageReqVO reqVO = new RolePageReqVO();
        reqVO.setName("土豆");
        reqVO.setCode("tu");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCreateTime(buildBetweenTime(2022, 2, 1, 2022, 2, 12));

        PageResult<RoleDO> pageResult = roleService.getRolePage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbRole, pageResult.getList().get(0));
    }

    /**
     * 验证 hasAnySuperAdmin 在 true 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasAnySuperAdmin_true() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(RoleServiceImpl.class)))
                    .thenReturn(roleService);

            RoleDO dbRole = randomPojo(RoleDO.class).setCode("super_admin");
            roleMapper.insert(dbRole);
            Long id = dbRole.getRoleId();

            // 调用，并调用
            assertTrue(roleService.hasAnySuperAdmin(singletonList(id)));
        }
    }

    /**
     * 验证 hasAnySuperAdmin 在 false 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasAnySuperAdmin_false() {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(RoleServiceImpl.class)))
                    .thenReturn(roleService);

            RoleDO dbRole = randomPojo(RoleDO.class).setCode("tenant_admin");
            roleMapper.insert(dbRole);
            Long id = dbRole.getRoleId();

            // 调用，并调用
            assertFalse(roleService.hasAnySuperAdmin(singletonList(id)));
        }
    }

    /**
     * 验证 validateRoleList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleList_success() {
        RoleDO roleDO = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        roleMapper.insert(roleDO);
        List<Long> ids = singletonList(roleDO.getRoleId());

        // 调用，无需断言
        roleService.validateRoleList(ids);
    }

    /**
     * 验证 validateRoleList 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleList_notFound() {
        List<Long> ids = singletonList(randomLongId());

        assertServiceException(() -> roleService.validateRoleList(ids), ROLE_NOT_EXISTS);
    }

    /**
     * 验证 validateRoleList 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateRoleList_notEnable() {
        RoleDO RoleDO = randomPojo(RoleDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        roleMapper.insert(RoleDO);
        List<Long> ids = singletonList(RoleDO.getRoleId());

        assertServiceException(() -> roleService.validateRoleList(ids), ROLE_IS_DISABLE, RoleDO.getName());
    }
}
