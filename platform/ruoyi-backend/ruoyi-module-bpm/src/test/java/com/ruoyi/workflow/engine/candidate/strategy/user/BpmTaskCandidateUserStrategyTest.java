package com.ruoyi.workflow.engine.candidate.strategy.user;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证 BpmTaskCandidateUserStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateUserStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateUserStrategy strategy;

    /**
     * 核对 BpmTaskCandidateUserStrategy 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void test() {
        String param = "1,2";

        Set<Long> userIds = strategy.calculateUsersByTask(null, param);
        assertEquals(asSet(1L, 2L), userIds);
    }

}
