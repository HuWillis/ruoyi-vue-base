package com.ruoyi.workflow.engine.candidate.strategy.dept;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import org.assertj.core.util.Sets;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidateStartUserSelectStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateStartUserSelectStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateStartUserSelectStrategy strategy;

    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 核对 calculateUsersByTask 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByTask() {
        String param = "2";
        // mock 方法（获得流程发起人）
        ProcessInstance processInstance = mock(ProcessInstance.class);
        DelegateExecution execution = mock(DelegateExecution.class);
        when(processInstanceQueryService.getProcessInstance(eq(execution.getProcessInstanceId()))).thenReturn(processInstance);
        when(execution.getCurrentActivityId()).thenReturn("activity_001");
        // mock 方法（FlowableUtils）
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES,
                MapUtil.of("activity_001", ListUtil.of(1L, 2L)));
        when(processInstance.getProcessVariables()).thenReturn(processVariables);

        Set<Long> userIds = strategy.calculateUsersByTask(execution, param);
        assertEquals(Sets.newLinkedHashSet(1L, 2L), userIds);
    }

    /**
     * 核对 calculateUsersByActivity 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByActivity() {
        String activityId = "activity_001";
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES,
                MapUtil.of("activity_001", ListUtil.of(1L, 2L)));

        Set<Long> userIds = strategy.calculateUsersByActivity(null, activityId, null,
                null, null, processVariables);
        assertEquals(Sets.newLinkedHashSet(1L, 2L), userIds);
    }

}
