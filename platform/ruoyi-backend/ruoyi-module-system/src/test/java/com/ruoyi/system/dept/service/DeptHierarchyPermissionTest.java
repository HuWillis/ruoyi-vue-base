package com.ruoyi.system.dept.service;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.datapermission.config.RuoyiDataPermissionAutoConfiguration;
import com.ruoyi.framework.datapermission.config.RuoyiDeptDataPermissionAutoConfiguration;
import com.ruoyi.framework.datapermission.core.db.DataPermissionRuleHandler;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.security.spi.permission.PermissionCommonApi;
import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.mapper.DeptMapper;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.model.vo.DeptSaveReqVO;
import com.ruoyi.system.permission.integration.datapermission.config.DataPermissionConfiguration;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.tenant.service.TenantService;
import com.ruoyi.system.user.mapper.AdminUserMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 用实际数据权限拦截器验证部门树。操作人只能看到祖孙两级，中间的部门对其不可见。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@MockitoBean(types = TenantService.class)
@Import({DeptServiceImpl.class, DataPermissionConfiguration.class})
@ImportAutoConfiguration({RuoyiDeptDataPermissionAutoConfiguration.class, RuoyiDataPermissionAutoConfiguration.class})
class DeptHierarchyPermissionTest extends BaseDbUnitTest {

    /** 通过服务入口提交移动和删除请求。 */
    @Resource
    private DeptService departments;

    /** 使用真实部门表验证权限拦截后的查询结果。 */
    @Resource
    private DeptMapper mapper;

    /** SQL 拦截器读取的操作人权限。 */
    @MockitoBean
    private PermissionCommonApi permissionApi;

    /** 批量删除显式校验的操作人权限。 */
    @MockitoBean
    private PermissionService permissions;

    /**
     * 写入完整的三级树，再以仅可见首尾节点的操作人执行测试。
     *
     * @param context 懒加载的数据库测试上下文
     * @since 1.0.0
     */
    @BeforeEach
    void setUp(@Autowired ApplicationContext context) {
        // 部门规则同时依赖用户和部门表的元数据。先装配两个 Mapper，再注册 SQL 拦截器。
        context.getBean(AdminUserMapper.class);
        context.getBean(DataPermissionRuleHandler.class);
        for (long id = 1L; id <= 3L; id++) {
            mapper.insert(new DeptDO().setDeptId(id).setParentId(id - 1).setName("部门" + id).setSort(0).setStatus(0));
        }
        DeptDataPermissionRespDTO scope = new DeptDataPermissionRespDTO().setDeptIds(asSet(1L, 3L));
        when(permissionApi.getDeptDataPermission(7L)).thenReturn(scope);
        when(permissions.getDeptDataPermission(7L)).thenReturn(scope);
        LoginUser user = new LoginUser().setId(7L).setUserType(UserTypeEnum.ADMIN.getValue());
        SecurityFrameworkUtils.setLoginUser(user, new MockHttpServletRequest());
        assertNull(departments.getDept(2L));
        assertNotNull(departments.getDept(3L));
    }

    /** 避免测试线程复用时将本次操作人的权限带入其他用例。 */
    @AfterEach
    void clearLogin() {
        SecurityContextHolder.clearContext();
    }

    /** 隐藏的中间节点不能截断祖先检查，操作人也不能把隐藏部门直接选为新上级。 */
    @Test
    void rejectCyclesAndInvisibleParents() {
        DeptSaveReqVO move = new DeptSaveReqVO().setId(1L).setParentId(3L).setName("部门1").setSort(0).setStatus(0);
        assertServiceException(() -> departments.updateDept(move), DEPT_PARENT_IS_CHILD);
        assertServiceException(() -> departments.updateDept(move.setParentId(2L)), DEPT_PARENT_NOT_EXITS);
        assertEquals(0L, departments.getDept(1L).getParentId());
        assertNull(departments.getDept(2L));
    }

    /** 单删和批删都必须保留有隐藏子项的部门，叶子仍可正常删除。 */
    @Test
    void protectParentsWithoutBlockingLeafDeletion() {
        assertServiceException(() -> departments.deleteDept(1L), DEPT_EXITS_CHILDREN);
        assertServiceException(() -> departments.deleteDeptList(singletonList(1L), 7L), DEPT_EXITS_CHILDREN);
        departments.deleteDept(3L);
        assertNotNull(departments.getDept(1L));
        assertNull(departments.getDept(3L));
        assertNull(departments.getDept(2L));
    }
}
