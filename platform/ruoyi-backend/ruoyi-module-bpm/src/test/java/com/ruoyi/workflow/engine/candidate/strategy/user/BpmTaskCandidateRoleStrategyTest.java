package com.ruoyi.workflow.engine.candidate.strategy.user;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.permission.api.PermissionApi;
import com.ruoyi.system.permission.api.RoleApi;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidateRoleStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateRoleStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateRoleStrategy strategy;

    /**
     * 模拟角色跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private RoleApi roleApi;
    /**
     * 模拟权限跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private PermissionApi permissionApi;

    /**
     * 核对 calculateUsers 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers() {
        String param = "1,2";
        when(permissionApi.getUserRoleIdListByRoleIds(eq(asSet(1L, 2L))))
            .thenReturn(asSet(11L, 22L));

        Set<Long> userIds = strategy.calculateUsersByTask(null, param);
        assertEquals(asSet(11L, 22L), userIds);
    }

}
