package com.ruoyi.workflow.engine.candidate.strategy.user;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.dept.api.PostApi;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Set;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidatePostStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidatePostStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidatePostStrategy strategy;

    /**
     * 模拟岗位跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private PostApi postApi;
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
        String param = "1,2";
        List<AdminUserRespDTO> users = convertList(asSet(11L, 22L),
                id -> new AdminUserRespDTO().setId(id));
        when(adminUserApi.getUserListByPostIds(eq(asSet(1L, 2L)))).thenReturn(users);

        Set<Long> userIds = strategy.calculateUsersByTask(null, param);
        assertEquals(asSet(11L, 22L), userIds);
    }

}
