package com.ruoyi.workflow.engine.candidate.strategy.user;

import com.ruoyi.common.util.string.StrUtils;
import com.ruoyi.workflow.group.model.entity.BpmUserGroupDO;
import com.ruoyi.workflow.engine.candidate.BpmTaskCandidateStrategy;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.ruoyi.workflow.group.service.BpmUserGroupService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSetByFlatMap;

/**
 * 用户组 {@link BpmTaskCandidateStrategy} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
public class BpmTaskCandidateGroupStrategy implements BpmTaskCandidateStrategy {

    /**
     * 用户组服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmUserGroupService userGroupService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmTaskCandidateStrategyEnum getStrategy() {
        return BpmTaskCandidateStrategyEnum.USER_GROUP;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateParam(String param) {
        Set<Long> groupIds = StrUtils.splitToLongSet(param);
        userGroupService.validUserGroups(groupIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<Long> calculateUsers(String param) {
        Set<Long> groupIds = StrUtils.splitToLongSet(param);
        List<BpmUserGroupDO> groups = userGroupService.getUserGroupList(groupIds);
        return convertSetByFlatMap(groups, BpmUserGroupDO::getUserIds, Collection::stream);
    }

}