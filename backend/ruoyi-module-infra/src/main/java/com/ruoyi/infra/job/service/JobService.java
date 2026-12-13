package com.ruoyi.infra.job.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.vo.JobSaveReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;

import java.util.List;

/**
 * 定时任务服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface JobService {

    /**
     * 创建定时任务。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    Long createJob(@Valid JobSaveReqVO createReqVO) throws SchedulerException;

    /**
     * 更新定时任务。
     *
     * @param updateReqVO 更新信息
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void updateJob(@Valid JobSaveReqVO updateReqVO) throws SchedulerException;

    /**
     * 更新定时任务的状态。
     *
     * @param id 任务编号
     * @param status 状态
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void updateJobStatus(Long id, Integer status) throws SchedulerException;

    /**
     * 触发定时任务。
     *
     * @param id 任务编号
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void triggerJob(Long id) throws SchedulerException;

    /**
     * 同步定时任务。
     * <p>
     * 目的：自己存储的 Job 信息，强制同步到 Quartz 中
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void syncJob() throws SchedulerException;

    /**
     * 删除定时任务。
     *
     * @param id 编号
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void deleteJob(Long id) throws SchedulerException;

    /**
     * 批量删除定时任务。
     *
     * @param ids 编号列表
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    void deleteJobList(List<Long> ids) throws SchedulerException;

    /**
     * 获取定时任务。
     *
     * @param id 编号
     * @return 定时任务
     * @since 1.0.0
     */
    JobDO getJob(Long id);

    /**
     * 获取定时任务分页。
     *
     * @param pageReqVO 分页查询
     * @return 定时任务分页
     * @since 1.0.0
     */
    PageResult<JobDO> getJobPage(JobPageReqVO pageReqVO);

}
