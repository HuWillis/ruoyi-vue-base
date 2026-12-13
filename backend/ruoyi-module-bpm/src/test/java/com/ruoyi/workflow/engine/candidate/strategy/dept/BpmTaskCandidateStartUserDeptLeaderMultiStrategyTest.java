package com.ruoyi.workflow.engine.candidate.strategy.dept;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.assertj.core.util.Sets;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidateStartUserDeptLeaderMultiStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateStartUserDeptLeaderMultiStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateStartUserDeptLeaderMultiStrategy strategy;

    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;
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
     * 核对 calculateUsersByTask 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByTask() {
        String param = "2";
        // mock 方法（获得流程发起人）
        long startUserId = 1L;
        Long processVariableStartUserId = 2L;
        ProcessInstance processInstance = mock(ProcessInstance.class);
        DelegateExecution execution = mock(DelegateExecution.class);
        when(processInstanceQueryService.getProcessInstance(eq(execution.getProcessInstanceId()))).thenReturn(processInstance);
        when(processInstance.getStartUserId()).thenReturn(Long.toString(startUserId));
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID, processVariableStartUserId);
        when(processInstance.getProcessVariables()).thenReturn(processVariables);
        // mock 方法（获取发起人的 multi 部门负责人）
        mockGetStartUserDept(processVariableStartUserId);

        Set<Long> userIds = strategy.calculateUsersByTask(execution, param);
        assertEquals(Sets.newLinkedHashSet(11L, 1001L), userIds);
    }

    /**
     * 核对 calculateUsersByActivity 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByActivity() {
        String param = "2";
        long startUserId = 1L;
        Long processVariableStartUserId = 2L;
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID, processVariableStartUserId);
        mockGetStartUserDept(processVariableStartUserId);

        Set<Long> userIds = strategy.calculateUsersByActivity(null, null, param,
                startUserId, null, processVariables);
        assertEquals(Sets.newLinkedHashSet(11L, 1001L), userIds);
    }

    /**
     * 模拟流程发起人的所属部门。
     *
     * @param startUserId 发起人编号
     * @since 1.0.0
     */
    private void mockGetStartUserDept(Long startUserId) {
        when(adminUserApi.getUser(eq(startUserId))).thenReturn(
                randomPojo(AdminUserRespDTO.class, o -> o.setId(startUserId).setDeptId(10L)));
        when(deptApi.getDept(any())).thenAnswer((Answer<DeptRespDTO>) invocationOnMock -> {
            Long deptId = invocationOnMock.getArgument(0);
            return randomPojo(DeptRespDTO.class, o -> o.setId(deptId).setParentId(deptId * 100).setLeaderUserId(deptId + 1));
        });
    }

}
