package com.ruoyi.infra.job.service;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.framework.quartz.core.scheduler.SchedulerManager;
import com.ruoyi.framework.quartz.core.util.CronUtils;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.vo.JobSaveReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.infra.job.mapper.JobMapper;
import com.ruoyi.infra.job.model.enums.JobStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.containsAny;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;

/**
 * 定时任务服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class JobServiceImpl implements JobService {

    /**
     * 定时任务数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private JobMapper jobMapper;

    /**
     * 调度器管理器。
     *
     * @since 1.0.0
     */
    @Resource
    private SchedulerManager schedulerManager;

    /**
     * 任务范围和处理器授权。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantJobDispatcher dispatcher;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createJob(JobSaveReqVO createReqVO) throws SchedulerException {
        validateCronExpression(createReqVO.getCronExpression());
        // 1.1 校验唯一性
        if (jobMapper.selectByHandlerName(createReqVO.getHandlerName()) != null) {
            throw exception(JOB_HANDLER_EXISTS);
        }
        // 1.2 校验 JobHandler 是否存在
        if (createReqVO.getJobType() == null) {
            createReqVO.setJobType(JobDO.OWN_TENANT);
        }
        dispatcher.validate(TenantContextHolder.getTenantId(), createReqVO.getJobType(), createReqVO.getHandlerName());
        validateJobHandlerExists(createReqVO.getHandlerName());

        // 2. 插入 JobDO
        JobDO job = BeanUtils.toBean(createReqVO, JobDO.class);
        job.setJobId(null);
        job.setStatus(JobStatusEnum.INIT.getStatus());
        fillJobMonitorTimeoutEmpty(job);
        jobMapper.insert(job);

        // 3.1 添加 Job 到 Quartz 中
        schedulerManager.addJob(job.getJobId(), job.getHandlerName(), job.getHandlerParam(), job.getCronExpression(),
                createReqVO.getRetryCount(), createReqVO.getRetryInterval());
        // 3.2 更新 JobDO
        JobDO updateObj = JobDO.builder().jobId(job.getJobId()).status(JobStatusEnum.NORMAL.getStatus()).build();
        jobMapper.updateById(updateObj);
        return job.getJobId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(JobSaveReqVO updateReqVO) throws SchedulerException {
        validateCronExpression(updateReqVO.getCronExpression());
        JobDO job = lockJob(updateReqVO.getId());
        // 修改 Quartz 触发器会恢复调度，必须在锁内检查任务是否仍在运行。
        if (!job.getStatus().equals(JobStatusEnum.NORMAL.getStatus())) {
            throw exception(JOB_UPDATE_ONLY_NORMAL_STATUS);
        }
        // 调度键绑定原处理器，编辑不能替换处理器。
        if (!Objects.equals(job.getHandlerName(), updateReqVO.getHandlerName())) {
            throw exception(JOB_HANDLER_BEAN_TYPE_ERROR);
        }
        if (updateReqVO.getJobType() == null) {
            updateReqVO.setJobType(job.getJobType());
        }
        dispatcher.validate(job.getTenantId(), updateReqVO.getJobType(), job.getHandlerName());
        validateJobHandlerExists(updateReqVO.getHandlerName());

        JobDO updateObj = BeanUtils.toBean(updateReqVO, JobDO.class);
        fillJobMonitorTimeoutEmpty(updateObj);
        if (jobMapper.updateById(updateObj) == 0) {
            throw exception(JOB_NOT_EXISTS);
        }

        // 省略参数时 MyBatis 保留旧值，显式空串表示清空。触发器必须使用实际持久化的参数。
        JobDO saved = requireJob(jobMapper.selectById(job.getJobId()));
        schedulerManager.updateJob(SchedulerManager.scheduleKey(saved.getJobId()), saved.getHandlerParam(),
                saved.getCronExpression(), saved.getRetryCount(), saved.getRetryInterval());
    }

    /**
     * 校验定时任务处理器是否存在。
     *
     * @param handlerName 处理器的名字
     * @since 1.0.0
     */
    private void validateJobHandlerExists(String handlerName) {
        try {
            Object handler = SpringUtil.getBean(handlerName);
            assert handler != null;
            if (!(handler instanceof JobHandler)) {
                throw exception(JOB_HANDLER_BEAN_TYPE_ERROR);
            }
        } catch (NoSuchBeanDefinitionException e) {
            throw exception(JOB_HANDLER_BEAN_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJobStatus(Long id, Integer status) throws SchedulerException {
        // 校验 status
        if (!containsAny(status, JobStatusEnum.NORMAL.getStatus(), JobStatusEnum.STOP.getStatus())) {
            throw exception(JOB_CHANGE_STATUS_INVALID);
        }
        JobDO job = lockJob(id);
        // 校验是否已经为当前状态
        if (job.getStatus().equals(status)) {
            throw exception(JOB_CHANGE_STATUS_EQUALS);
        }
        // 更新 Job 状态
        JobDO updateObj = JobDO.builder().jobId(id).status(status).build();
        jobMapper.updateById(updateObj);

        // 更新状态 Job 到 Quartz 中
        if (JobStatusEnum.NORMAL.getStatus().equals(status)) { // 开启
            schedulerManager.resumeJob(SchedulerManager.scheduleKey(job.getJobId()));
        } else { // 暂停
            schedulerManager.pauseJob(SchedulerManager.scheduleKey(job.getJobId()));
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void triggerJob(Long id) throws SchedulerException {
        JobDO job = requireJob(jobMapper.selectById(id));

        // 触发 Quartz 中的 Job
        dispatcher.validate(job.getTenantId(), job.getJobType(), job.getHandlerName());
        schedulerManager.triggerJob(job.getJobId(), job.getHandlerName(), job.getHandlerParam());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncJob() throws SchedulerException {
        // 重建期间按编号锁定任务，避免使用并发编辑或暂停前的配置覆盖调度。
        List<JobDO> jobList = jobMapper.selectListForUpdate(new LambdaQueryWrapper<JobDO>().orderByAsc(JobDO::getJobId));

        for (JobDO job : jobList) {
            schedulerManager.deleteJob(SchedulerManager.scheduleKey(job.getJobId()));
            schedulerManager.addJob(job.getJobId(), job.getHandlerName(), job.getHandlerParam(), job.getCronExpression(),
                    job.getRetryCount(), job.getRetryInterval());
            // 新触发器默认启用，需要恢复数据库中保存的暂停状态。
            if (Objects.equals(job.getStatus(), JobStatusEnum.STOP.getStatus())) {
                schedulerManager.pauseJob(SchedulerManager.scheduleKey(job.getJobId()));
            }
            log.info("[syncJob][id({}) handlerName({}) 同步完成]", job.getJobId(), job.getHandlerName());
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Long id) throws SchedulerException {
        JobDO job = lockJob(id);
        jobMapper.deleteById(id);

        schedulerManager.deleteJob(SchedulerManager.scheduleKey(job.getJobId()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJobList(List<Long> ids) throws SchedulerException {
        List<JobDO> jobs = jobMapper.selectListForUpdate(JobDO::getJobId, ids);
        if (jobs.isEmpty()) {
            return;
        }
        // 数据库和 Quartz 使用同一批已锁定的编号，忽略请求中未命中和重复的编号。
        List<Long> lockedIds = convertList(jobs, JobDO::getJobId);
        jobMapper.deleteByIds(lockedIds);
        for (Long id : lockedIds) {
            schedulerManager.deleteJob(SchedulerManager.scheduleKey(id));
        }
    }

    /**
     * 检查查询结果。只读操作和加锁写入使用相同的缺失处理。
     *
     * @param job 当前租户可见的任务
     * @return 已存在的任务
     * @since 1.0.0
     */
    private static JobDO requireJob(JobDO job) {
        if (job == null) {
            throw exception(JOB_NOT_EXISTS);
        }
        return job;
    }

    /**
     * 校验任务调度表达式。
     *
     * @param cronExpression CRON 表达式
     * @since 1.0.0
     */
    private void validateCronExpression(String cronExpression) {
        if (!CronUtils.isValid(cronExpression)) {
            throw exception(JOB_CRON_EXPRESSION_VALID);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public JobDO getJob(Long id) {
        return jobMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<JobDO> getJobPage(JobPageReqVO pageReqVO) {
        return jobMapper.selectPage(pageReqVO);
    }

    /**
     * 为未指定监控超时的任务补充默认值。
     *
     * @param job 定时任务持久化对象
     * @since 1.0.0
     */
    private static void fillJobMonitorTimeoutEmpty(JobDO job) {
        if (job.getMonitorTimeout() == null) {
            job.setMonitorTimeout(0);
        }
    }

    /**
     * 在变更调度状态前锁定当前租户的任务，等待中的操作以最新状态为准。
     *
     * @param id 任务编号
     * @return 已加锁的任务
     * @since 1.0.0
     */
    private JobDO lockJob(Long id) {
        return requireJob(jobMapper.selectOneForUpdate(JobDO::getJobId, id));
    }

}
