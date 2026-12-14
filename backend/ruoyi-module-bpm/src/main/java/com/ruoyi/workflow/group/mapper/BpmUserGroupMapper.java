package com.ruoyi.workflow.group.mapper;

import com.ruoyi.workflow.group.model.vo.BpmUserGroupPageReqVO;
import com.ruoyi.workflow.group.model.entity.BpmUserGroupDO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户组数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmUserGroupMapper extends BaseMapperX<BpmUserGroupDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端用户组分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmUserGroupDO> selectPage(BpmUserGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmUserGroupDO>()
                .likeIfPresent(BpmUserGroupDO::getName, reqVO.getName())
                .eqIfPresent(BpmUserGroupDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BpmUserGroupDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BpmUserGroupDO::getUserGroupId));
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return BPM 用户组列表
     * @since 1.0.0
     */
    default List<BpmUserGroupDO> selectListByStatus(Integer status) {
        return selectList(BpmUserGroupDO::getStatus, status);
    }

}
