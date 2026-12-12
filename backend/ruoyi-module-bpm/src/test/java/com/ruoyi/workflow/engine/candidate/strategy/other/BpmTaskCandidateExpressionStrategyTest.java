package com.ruoyi.workflow.engine.candidate.strategy.other;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 验证 BpmTaskCandidateExpressionStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateExpressionStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateExpressionStrategy strategy;

    /**
     * 核对 calculateUsersByTask 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByTask() {
        try (MockedStatic<FlowableUtils> flowableUtilMockedStatic = mockStatic(FlowableUtils.class)) {
            String param = "1,2";
            DelegateExecution execution = mock(DelegateExecution.class);
            flowableUtilMockedStatic.when(() -> FlowableUtils.getExpressionValue(same(execution), eq(param)))
                    .thenReturn(asSet(1L, 2L));

            Set<Long> results = strategy.calculateUsersByTask(execution, param);
            assertEquals(asSet(1L, 2L), results);
        }
    }

    /**
     * 核对 calculateUsersByActivity 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsersByActivity() {
        try (MockedStatic<FlowableUtils> flowableUtilMockedStatic = mockStatic(FlowableUtils.class)) {
            String param = "1,2";
            Map<String, Object> processVariables = new HashMap<>();
            flowableUtilMockedStatic.when(() -> FlowableUtils.getExpressionValue(same(processVariables), eq(param)))
                    .thenReturn(asSet(1L, 2L));

            Set<Long> results = strategy.calculateUsersByActivity(null, null, param,
                    null, null, processVariables);
            assertEquals(asSet(1L, 2L), results);
        }
    }

}
