package com.ruoyi.workflow.engine.candidate.expression;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskAssignLeaderExpression 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskAssignLeaderExpressionTest extends BaseMockitoUnitTest {

    /**
     * 表达式。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskAssignLeaderExpression expression;

    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserApi adminUserApi;
    /**
     * 模拟部门跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private DeptApi deptApi;
    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 核对 calculateUsers 在 noDept 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers_noDept() {
        DelegateExecution execution = mockDelegateExecution(1L);
        // mock 方法(startUser)
        AdminUserRespDTO startUser = randomPojo(AdminUserRespDTO.class, o -> o.setDeptId(10L));
        when(adminUserApi.getUser(eq(1L))).thenReturn(startUser);
        // mock 方法(getStartUserDept)没有部门
        when(deptApi.getDept(eq(10L))).thenReturn(null);

        Set<Long> result = expression.calculateUsers(execution, 1);
        assertEquals(0, result.size());
    }

    /**
     * 核对 calculateUsers 在 noParentDept 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers_noParentDept() {
        DelegateExecution execution = mockDelegateExecution(1L);
        // mock 方法(startUser)
        AdminUserRespDTO startUser = randomPojo(AdminUserRespDTO.class, o -> o.setDeptId(10L));
        when(adminUserApi.getUser(eq(1L))).thenReturn(startUser);
        DeptRespDTO startUserDept = randomPojo(DeptRespDTO.class, o -> o.setId(10L).setParentId(100L)
                .setLeaderUserId(20L));
        // mock 方法（getDept）
        when(deptApi.getDept(eq(10L))).thenReturn(startUserDept);
        when(deptApi.getDept(eq(100L))).thenReturn(null);

        Set<Long> result = expression.calculateUsers(execution, 2);
        assertEquals(asSet(20L), result);
    }

    /**
     * 核对 calculateUsers 在 existParentDept 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers_existParentDept() {
        DelegateExecution execution = mockDelegateExecution(1L);
        // mock 方法(startUser)
        AdminUserRespDTO startUser = randomPojo(AdminUserRespDTO.class, o -> o.setDeptId(10L));
        when(adminUserApi.getUser(eq(1L))).thenReturn(startUser);
        DeptRespDTO startUserDept = randomPojo(DeptRespDTO.class, o -> o.setId(10L).setParentId(100L)
                .setLeaderUserId(20L));
        when(deptApi.getDept(eq(10L))).thenReturn(startUserDept);
        // mock 方法（父 dept）
        DeptRespDTO parentDept = randomPojo(DeptRespDTO.class, o -> o.setId(100L).setParentId(1000L)
                .setLeaderUserId(200L));
        when(deptApi.getDept(eq(100L))).thenReturn(parentDept);

        Set<Long> result = expression.calculateUsers(execution, 2);
        assertEquals(asSet(200L), result);
    }

    /**
     * 模拟委派执行上下文。
     *
     * @param startUserId 发起人编号
     * @return 按当前测试场景配置的 DelegateExecution 模拟对象
     * @since 1.0.0
     */
    @SuppressWarnings("SameParameterValue")
    private DelegateExecution mockDelegateExecution(Long startUserId) {
        ExecutionEntityImpl execution = new ExecutionEntityImpl();
        execution.setProcessInstanceId(randomString());
        // mock 返回 startUserId
        ExecutionEntityImpl processInstance = new ExecutionEntityImpl();
        processInstance.setStartUserId(String.valueOf(startUserId));
        when(processInstanceQueryService.getProcessInstance(eq(execution.getProcessInstanceId())))
                .thenReturn(processInstance);
        return execution;
    }

}
