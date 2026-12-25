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
     * 分批清理过期任务日志，所有批次共用本轮开始时计算的截止时间。
     *
     * @param exceedDay 保留天数，0 表示清理本轮开始前的日志
     * @param deleteLimit 每批最多删除的条数，必须大于 0
     * @return 本轮实际删除的任务日志总数，无过期记录时为 0
     * @throws IllegalArgumentException 保留天数为负数或每批条数不为正数
     * @throws ArithmeticException 累计删除条数超出整数范围
     * @since 1.0.0
     */
    Integer cleanJobLog(Integer exceedDay, Integer deleteLimit);

}
