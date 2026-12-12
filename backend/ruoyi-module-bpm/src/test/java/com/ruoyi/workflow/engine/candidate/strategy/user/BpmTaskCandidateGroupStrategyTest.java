package com.ruoyi.workflow.engine.candidate.strategy.user;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.group.model.entity.BpmUserGroupDO;
import com.ruoyi.workflow.group.service.BpmUserGroupService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 BpmTaskCandidateGroupStrategy 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTaskCandidateGroupStrategyTest extends BaseMockitoUnitTest {

    /**
     * 处理策略。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmTaskCandidateGroupStrategy strategy;

    /**
     * 模拟用户组服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmUserGroupService userGroupService;

    /**
     * 核对 calculateUsers 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCalculateUsers() {
        String param = "1,2";
        BpmUserGroupDO userGroup1 = randomPojo(BpmUserGroupDO.class, o -> o.setUserIds(asSet(11L, 12L)));
        BpmUserGroupDO userGroup2 = randomPojo(BpmUserGroupDO.class, o -> o.setUserIds(asSet(21L, 22L)));
        when(userGroupService.getUserGroupList(eq(asSet(1L, 2L)))).thenReturn(Arrays.asList(userGroup1, userGroup2));

        Set<Long> userIds = strategy.calculateUsersByTask(null, param);
        assertEquals(asSet(11L, 12L, 21L, 22L), userIds);
    }

}
