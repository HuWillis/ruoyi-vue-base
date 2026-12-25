package com.ruoyi.system.dept.service;

import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.framework.datapermission.core.util.DataPermissionUtils;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.model.vo.DeptListReqVO;
import com.ruoyi.system.dept.model.vo.DeptSaveReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.mapper.DeptMapper;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.tenant.service.TenantService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link DeptServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@MockitoBean(types = TenantService.class)
@Import(DeptServiceImpl.class)
public class DeptServiceImplTest extends BaseDbUnitTest {

    /**
     * 部门服务。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptServiceImpl deptService;
    /**
     * 部门数据访问接口。
     *
     * @since 1.0.0
     */
    @MockitoSpyBean
    private DeptMapper deptMapper;

    /**
     * 模拟权限服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private PermissionService permissionService;

    /**
     * 逐项核对 createDept 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateDept() {
        DeptSaveReqVO reqVO = randomPojo(DeptSaveReqVO.class, o -> {
            o.setId(null); // 防止 id 被设置
            o.setParentId(DeptDO.PARENT_ID_ROOT);
            o.setStatus(randomCommonStatus());
        });

        Long deptId = deptService.createDept(reqVO);
        assertNotNull(deptId);
        DeptDO deptDO = deptMapper.selectById(deptId);
        assertPojoEquals(reqVO, deptDO, "id");
    }

    /**
     * 逐项核对 updateDept 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateDept() {
        DeptDO dbDeptDO = randomPojo(DeptDO.class, o -> o.setStatus(randomCommonStatus()));
        deptMapper.insert(dbDeptDO);// @Sql: 先插入出一条存在的数据
        DeptSaveReqVO reqVO = randomPojo(DeptSaveReqVO.class, o -> {
            // 设置更新的 ID
            o.setParentId(DeptDO.PARENT_ID_ROOT);
            o.setId(dbDeptDO.getDeptId());
            o.setStatus(randomCommonStatus());
        });

        deptService.updateDept(reqVO);
        DeptDO deptDO = deptMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, deptDO);
    }

    /**
     * 验证 deleteDept 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDept_success() {
        DeptDO dbDeptDO = randomPojo(DeptDO.class);
        deptMapper.insert(dbDeptDO);// @Sql: 先插入出一条存在的数据
        Long id = dbDeptDO.getDeptId();

        deptService.deleteDept(id);
        assertNull(deptMapper.selectById(id));
    }

    /**
     * 验证 deleteDept 在 exitsChildren 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDept_exitsChildren() {
        DeptDO parentDept = randomPojo(DeptDO.class);
        deptMapper.insert(parentDept);// @Sql: 先插入出一条存在的数据
        DeptDO childrenDeptDO = randomPojo(DeptDO.class, o -> {
            o.setParentId(parentDept.getDeptId());
            o.setStatus(randomCommonStatus());
        });
        // 插入子部门
        deptMapper.insert(childrenDeptDO);

        assertServiceException(() -> deptService.deleteDept(parentDept.getDeptId()), DEPT_EXITS_CHILDREN);
    }

    /**
     * 验证 deleteDeptList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_success() {
        DeptDO deptDO1 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO1);
        DeptDO deptDO2 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO2);
        List<Long> ids = Arrays.asList(deptDO1.getDeptId(), deptDO2.getDeptId());
        Long userId = randomLongId();
        // mock 方法（数据权限包含全部部门）
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setDeptIds(asSet(deptDO1.getDeptId(), deptDO2.getDeptId()));
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        deptService.deleteDeptList(ids, userId);
        assertNull(deptMapper.selectById(deptDO1.getDeptId()));
        assertNull(deptMapper.selectById(deptDO2.getDeptId()));
        // 校验使用传入的用户编号，获取数据权限
        verify(permissionService).getDeptDataPermission(eq(userId));
    }

    /**
     * 验证 deleteDeptList 在 exitsChildren 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_exitsChildren() {
        DeptDO parentDept = randomPojo(DeptDO.class);
        deptMapper.insert(parentDept);
        DeptDO childrenDeptDO = randomPojo(DeptDO.class, o -> {
            o.setParentId(parentDept.getDeptId());
            o.setStatus(randomCommonStatus());
        });
        deptMapper.insert(childrenDeptDO);
        DeptDO anotherDept = randomPojo(DeptDO.class);
        deptMapper.insert(anotherDept);

        // 准备参数（包含有子部门的 parentDept）
        List<Long> ids = Arrays.asList(parentDept.getDeptId(), anotherDept.getDeptId());
        Long userId = randomLongId();
        // mock 方法（数据权限为全部）
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setAll(true);
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        assertServiceException(() -> deptService.deleteDeptList(ids, userId), DEPT_EXITS_CHILDREN);
    }

    /**
     * 验证 deleteDeptList 在 notInScope 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_notInScope() {
        DeptDO deptDO1 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO1);
        DeptDO deptDO2 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO2);
        List<Long> ids = Arrays.asList(deptDO1.getDeptId(), deptDO2.getDeptId());
        Long userId = randomLongId();
        // mock 方法（数据权限只包含 deptDO1）
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setDeptIds(asSet(deptDO1.getDeptId()));
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        assertServiceException(() -> deptService.deleteDeptList(ids, userId), DEPT_NOT_IN_SCOPE, deptDO2.getDeptId());
        // 校验整体拒绝，范围内的部门也未被删除
        assertNotNull(deptMapper.selectById(deptDO1.getDeptId()));
        assertNotNull(deptMapper.selectById(deptDO2.getDeptId()));
    }

    /**
     * 验证 deleteDeptList 在 selfScope 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_selfScope() {
        DeptDO deptDO = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO);
        List<Long> ids = singletonList(deptDO.getDeptId());
        Long userId = randomLongId();
        // mock 方法（数据权限为仅本人，部门表无对应的用户字段，无法操作任何部门）
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setSelf(true);
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        assertServiceException(() -> deptService.deleteDeptList(ids, userId), DEPT_NOT_IN_SCOPE, deptDO.getDeptId());
        assertNotNull(deptMapper.selectById(deptDO.getDeptId()));
    }

    /**
     * 验证 deleteDeptList 在 allScope 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_allScope() {
        DeptDO deptDO1 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO1);
        DeptDO deptDO2 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO2);
        List<Long> ids = Arrays.asList(deptDO1.getDeptId(), deptDO2.getDeptId());
        Long userId = randomLongId();
        // mock 方法（数据权限为全部，deptIds 为空）
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setAll(true);
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        deptService.deleteDeptList(ids, userId);
        assertNull(deptMapper.selectById(deptDO1.getDeptId()));
        assertNull(deptMapper.selectById(deptDO2.getDeptId()));
    }

    /**
     * 验证 deleteDeptList 在 duplicateIds 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_duplicateIds() {
        DeptDO deptDO1 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO1);
        DeptDO deptDO2 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO2);
        // 准备参数（deptDO1 重复）
        List<Long> ids = Arrays.asList(deptDO1.getDeptId(), deptDO1.getDeptId(), deptDO2.getDeptId());
        Long userId = randomLongId();
        DeptDataPermissionRespDTO deptDataPermission = new DeptDataPermissionRespDTO();
        deptDataPermission.setDeptIds(asSet(deptDO1.getDeptId(), deptDO2.getDeptId()));
        when(permissionService.getDeptDataPermission(eq(userId))).thenReturn(deptDataPermission);

        deptService.deleteDeptList(ids, userId);
        assertNull(deptMapper.selectById(deptDO1.getDeptId()));
        assertNull(deptMapper.selectById(deptDO2.getDeptId()));
    }

    /**
     * 验证 deleteDeptList 在 visitTenant 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_visitTenant() {
        DeptDO deptDO = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO);
        List<Long> ids = singletonList(deptDO.getDeptId());
        Long userId = randomLongId();
        // mock 登录用户（跨租户访问）
        LoginUser loginUser = new LoginUser().setId(userId).setUserType(UserTypeEnum.ADMIN.getValue())
                .setTenantId(1L).setVisitTenantId(2L);
        SecurityFrameworkUtils.setLoginUser(loginUser, new MockHttpServletRequest());

        try {
            deptService.deleteDeptList(ids, userId);
        } finally {
            SecurityContextHolder.clearContext();
        }
        // 校验数据不存在了，且未获取目标租户的数据权限
        assertNull(deptMapper.selectById(deptDO.getDeptId()));
        verify(permissionService, never()).getDeptDataPermission(anyLong());
    }

    /**
     * 验证 deleteDeptList 在 ignoreDataPermission 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDeptList_ignoreDataPermission() {
        DeptDO deptDO = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO);
        List<Long> ids = singletonList(deptDO.getDeptId());
        Long userId = randomLongId();

        // 调用（忽略数据权限）
        DataPermissionUtils.executeIgnore(() -> deptService.deleteDeptList(ids, userId));
        assertNull(deptMapper.selectById(deptDO.getDeptId()));
        verify(permissionService, never()).getDeptDataPermission(anyLong());
    }

    /** 校验深层父链时只按主键读取一次可见上级，不能在持有租户锁期间逐级查库。 */
    @Test
    void validateDeepParentChainWithoutRepeatedLookups() {
        for (long id = 1; id <= 64; id++) {
            deptMapper.insert(new DeptDO().setDeptId(id).setParentId(id - 1).setName("部门" + id)
                    .setSort(0).setStatus(CommonStatusEnum.ENABLE.getStatus()));
        }

        assertServiceException(() -> deptService.validateParentDept(1L, 64L), DEPT_PARENT_IS_CHILD);
        verify(deptMapper).selectById(anyLong());
        verify(deptMapper).selectHierarchy();
    }

    /**
     * 验证 validateParentDept 在 parentError 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentDept_parentError() {
        Long id = randomLongId();

        assertServiceException(() -> deptService.validateParentDept(id, id),
                DEPT_PARENT_ERROR);
    }

    /**
     * 验证 validateParentDept 在 parentIsChild 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateParentDept_parentIsChild() {
        // mock 数据（父节点）
        DeptDO parentDept = randomPojo(DeptDO.class);
        deptMapper.insert(parentDept);
        // mock 数据（子节点）
        DeptDO childDept = randomPojo(DeptDO.class, o -> {
            o.setParentId(parentDept.getDeptId());
        });
        deptMapper.insert(childDept);

        Long id = parentDept.getDeptId();
        Long parentId = childDept.getDeptId();

        assertServiceException(() -> deptService.validateParentDept(id, parentId), DEPT_PARENT_IS_CHILD);
    }

    /**
     * 验证 insert 重复输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateNameUnique_duplicate() {
        DeptDO deptDO = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO);

        Long id = randomLongId();
        Long parentId = deptDO.getParentId();
        String name = deptDO.getName();

        assertServiceException(() -> deptService.validateDeptNameUnique(id, parentId, name),
                DEPT_NAME_DUPLICATE);
    }

    /**
     * 核对 getDept 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDept() {
        DeptDO deptDO = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO);
        Long id = deptDO.getDeptId();

        DeptDO dbDept = deptService.getDept(id);
        assertEquals(deptDO, dbDept);
    }

    /**
     * 核对 getDeptList 在 ids 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptList_ids() {
        DeptDO deptDO01 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO01);
        DeptDO deptDO02 = randomPojo(DeptDO.class);
        deptMapper.insert(deptDO02);
        List<Long> ids = Arrays.asList(deptDO01.getDeptId(), deptDO02.getDeptId());

        List<DeptDO> deptDOList = deptService.getDeptList(ids);
        assertEquals(2, deptDOList.size());
        assertEquals(deptDO01, deptDOList.get(0));
        assertEquals(deptDO02, deptDOList.get(1));
    }

    /**
     * 逐项核对 getDeptList 在 reqVO 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeptList_reqVO() {
        DeptDO dept = randomPojo(DeptDO.class, o -> { // 等会查询到
            o.setName("开发部");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        deptMapper.insert(dept);
        // 测试 name 不匹配
        deptMapper.insert(ObjectUtils.cloneIgnoreId(dept, o -> o.setName("发")));
        // 测试 status 不匹配
        deptMapper.insert(ObjectUtils.cloneIgnoreId(dept, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        DeptListReqVO reqVO = new DeptListReqVO();
        reqVO.setName("开");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        List<DeptDO> sysDeptDOS = deptService.getDeptList(reqVO);
        assertEquals(1, sysDeptDOS.size());
        assertPojoEquals(dept, sysDeptDOS.get(0));
    }

    /**
     * 逐项核对 getChildDeptList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetChildDeptList() {
        // mock 数据（1 级别子节点）
        DeptDO dept1 = randomPojo(DeptDO.class, o -> o.setName("1"));
        deptMapper.insert(dept1);
        DeptDO dept2 = randomPojo(DeptDO.class, o -> o.setName("2"));
        deptMapper.insert(dept2);
        // mock 数据（2 级子节点）
        DeptDO dept1a = randomPojo(DeptDO.class, o -> o.setName("1-a").setParentId(dept1.getDeptId()));
        deptMapper.insert(dept1a);
        DeptDO dept2a = randomPojo(DeptDO.class, o -> o.setName("2-a").setParentId(dept2.getDeptId()));
        deptMapper.insert(dept2a);
        Long id = dept1.getParentId();

        List<DeptDO> result = deptService.getChildDeptList(id);
        assertEquals(2, result.size());
        assertPojoEquals(dept1, result.get(0));
        assertPojoEquals(dept1a, result.get(1));
    }

    /**
     * 验证 insert 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetChildDeptListFromCache() {
        // mock 数据（1 级别子节点）
        DeptDO dept1 = randomPojo(DeptDO.class, o -> o.setName("1"));
        deptMapper.insert(dept1);
        DeptDO dept2 = randomPojo(DeptDO.class, o -> o.setName("2"));
        deptMapper.insert(dept2);
        // mock 数据（2 级子节点）
        DeptDO dept1a = randomPojo(DeptDO.class, o -> o.setName("1-a").setParentId(dept1.getDeptId()));
        deptMapper.insert(dept1a);
        DeptDO dept2a = randomPojo(DeptDO.class, o -> o.setName("2-a").setParentId(dept2.getDeptId()));
        deptMapper.insert(dept2a);
        Long id = dept1.getParentId();

        Set<Long> result = deptService.getChildDeptIdListFromCache(id);
        assertEquals(2, result.size());
        assertTrue(result.contains(dept1.getDeptId()));
        assertTrue(result.contains(dept1a.getDeptId()));
    }

    /**
     * 验证 validateDeptList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDeptList_success() {
        DeptDO deptDO = randomPojo(DeptDO.class).setStatus(CommonStatusEnum.ENABLE.getStatus());
        deptMapper.insert(deptDO);
        List<Long> ids = singletonList(deptDO.getDeptId());

        // 调用，无需断言
        deptService.validateDeptList(ids);
    }

    /**
     * 验证 validateDeptList 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDeptList_notFound() {
        List<Long> ids = singletonList(randomLongId());

        assertServiceException(() -> deptService.validateDeptList(ids), DEPT_NOT_FOUND);
    }

    /**
     * 验证 validateDeptList 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDeptList_notEnable() {
        DeptDO deptDO = randomPojo(DeptDO.class).setStatus(CommonStatusEnum.DISABLE.getStatus());
        deptMapper.insert(deptDO);
        List<Long> ids = singletonList(deptDO.getDeptId());

        assertServiceException(() -> deptService.validateDeptList(ids), DEPT_NOT_ENABLE, deptDO.getName());
    }

    /**
     * 历史部门形成环路时不能反复查询父子节点或把起点放回子部门列表。
     *
     * @since 1.0.0
     */
    @Test
    public void testDepartmentCycleIsBounded() {
        DeptDO first = randomPojo(DeptDO.class, row -> row.setDeptId(71L).setParentId(72L));
        DeptDO second = randomPojo(DeptDO.class, row -> row.setDeptId(72L).setParentId(71L));
        deptMapper.insert(first);
        deptMapper.insert(second);

        List<DeptDO> children = deptService.getChildDeptList(71L);
        assertEquals(1, children.size());
        assertEquals(72L, children.get(0).getDeptId());
        assertEquals(1, deptService.getParentDeptList(71L).size());
        assertServiceException(() -> deptService.validateParentDept(73L, 71L), DEPT_PARENT_IS_CHILD);
    }

}
