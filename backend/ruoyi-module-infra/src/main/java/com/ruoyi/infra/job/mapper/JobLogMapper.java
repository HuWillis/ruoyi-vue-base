package com.ruoyi.infra.job.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.job.model.vo.log.JobLogPageReqVO;
import com.ruoyi.infra.job.model.entity.JobLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 任务日志数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface JobLogMapper extends BaseMapperX<JobLogDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端定时任务日志分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<JobLogDO> selectPage(JobLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<JobLogDO>()
                .eqIfPresent(JobLogDO::getJobId, reqVO.getJobId())
                .likeIfPresent(JobLogDO::getHandlerName, reqVO.getHandlerName())
                .geIfPresent(JobLogDO::getBeginTime, reqVO.getBeginTime())
                .leIfPresent(JobLogDO::getEndTime, reqVO.getEndTime())
                .eqIfPresent(JobLogDO::getStatus, reqVO.getStatus())
                .orderByDesc(JobLogDO::getJobLogId) // ID 倒序
        );
    }

    /**
     * 物理删除指定时间之前的日志。
     *
     * @param createTime 最大时间
     * @param limit 删除条数，防止一次删除太多
     * @return 删除条数
     * @since 1.0.0
     */
    @Delete("${@com.ruoyi.framework.mybatis.core.util.SqlDialectUtils@deleteBatchByLessThan('infra_job_log', 'job_log_id', 'create_time', 'createTime', 'limit')}")
    Integer deleteByCreateTimeLt(@Param("createTime") LocalDateTime createTime, @Param("limit") Integer limit);

}
