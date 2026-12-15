package com.ruoyi.infra.job.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface JobMapper extends BaseMapperX<JobDO> {

    /**
     * 按处理器名称查询记录。
     *
     * @param handlerName 处理器的名字
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default JobDO selectByHandlerName(String handlerName) {
        return selectOne(JobDO::getHandlerName, handlerName);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端定时任务分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<JobDO> selectPage(JobPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<JobDO>()
                .likeIfPresent(JobDO::getName, reqVO.getName())
                .eqIfPresent(JobDO::getStatus, reqVO.getStatus())
                .likeIfPresent(JobDO::getHandlerName, reqVO.getHandlerName())
                .orderByDesc(JobDO::getJobId));
    }

}
