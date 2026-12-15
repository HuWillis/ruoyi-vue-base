package com.ruoyi.workflow.engine.candidate.strategy.dept;

import com.ruoyi.common.util.collection.SetUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.assertj.core.util.Sets;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Set;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidateDeptMemberStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateDeptMemberStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateDeptMemberStrategy strategy;

    /**
     * 模拟部门跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private DeptApi deptApi;
    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserApi adminUserApi;

    /**
     * 核对 calculateUsers 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers() {
        String param = "10,20";
        when(adminUserApi.getUserListByDeptIds(eq(SetUtils.asSet(10L, 20L)))).thenReturn(asList(
                randomPojo(AdminUserRespDTO.class, o -> o.setId(11L)),
                randomPojo(AdminUserRespDTO.class, o -> o.setId(21L))));

        Set<Long> userIds = strategy.calculateUsers(param);
        // 断言结果
        assertEquals(Sets.newLinkedHashSet(11L, 21L), userIds);
    }

}
