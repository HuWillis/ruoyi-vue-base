package com.ruoyi.infra.job.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.quartz.core.service.JobLogFrameworkService;
import com.ruoyi.infra.job.model.vo.log.JobLogPageReqVO;
import com.ruoyi.infra.job.model.entity.JobLogDO;

/**
 * Job 日志服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface JobLogService extends JobLogFrameworkService {

    /**
     * 获取定时任务。
     *
     * @param id 编号
     * @return 定时任务
     * @since 1.0.0
     */
    JobLogDO getJobLog(Long id);

    /**
     * 获取定时任务分页。
     *
     * @param pageReqVO 分页查询
     * @return 定时任务分页
     * @since 1.0.0
     */
    PageResult<JobLogDO> getJobLogPage(JobLogPageReqVO pageReqVO);

    /**
     * 清理 exceedDay 天前的任务日志。
     *
     * @param exceedDay 超过多少天就进行清理
     * @param deleteLimit 清理的间隔条数
     * @return 本次清理的任务日志条数
     * @since 1.0.0
     */
    Integer cleanJobLog(Integer exceedDay, Integer deleteLimit);

}
