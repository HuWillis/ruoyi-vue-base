package com.ruoyi.workflow.listener.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerPageReqVO;
import com.ruoyi.workflow.listener.model.entity.BpmProcessListenerDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * BPM 流程监听器数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmProcessListenerMapper extends BaseMapperX<BpmProcessListenerDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端BPM 流程监听器分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmProcessListenerDO> selectPage(BpmProcessListenerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmProcessListenerDO>()
                .likeIfPresent(BpmProcessListenerDO::getName, reqVO.getName())
                .eqIfPresent(BpmProcessListenerDO::getType, reqVO.getType())
                .eqIfPresent(BpmProcessListenerDO::getEvent, reqVO.getEvent())
                .eqIfPresent(BpmProcessListenerDO::getStatus, reqVO.getStatus())
                .orderByDesc(BpmProcessListenerDO::getProcessListenerId));
    }

}