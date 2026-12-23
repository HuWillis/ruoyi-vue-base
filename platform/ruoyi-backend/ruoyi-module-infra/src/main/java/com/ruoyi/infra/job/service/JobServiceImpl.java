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
        JobDO job = validateJobExists(updateReqVO.getId());
        // 1.2 只有开启状态，才可以修改.原因是，如果出暂停状态，修改 Quartz Job 时，会导致任务又开始执行
        if (!job.getStatus().equals(JobStatusEnum.NORMAL.getStatus())) {
            throw exception(JOB_UPDATE_ONLY_NORMAL_STATUS);
        }
        // 1.3 校验 JobHandler 是否存在
        if (!Objects.equals(job.getHandlerName(), updateReqVO.getHandlerName())) {
            throw exception(JOB_HANDLER_BEAN_TYPE_ERROR);
        }
        if (updateReqVO.getJobType() == null) {
            updateReqVO.setJobType(job.getJobType());
        }
        dispatcher.validate(job.getTenantId(), updateReqVO.getJobType(), job.getHandlerName());
        validateJobHandlerExists(updateReqVO.getHandlerName());

        // 2. 更新 JobDO
        JobDO updateObj = BeanUtils.toBean(updateReqVO, JobDO.class);
        fillJobMonitorTimeoutEmpty(updateObj);
        if (jobMapper.updateById(updateObj) == 0) {
            throw exception(JOB_NOT_EXISTS);
        }

        // 省略参数时 MyBatis 保留旧值，显式空串表示清空。触发器必须使用实际持久化的参数。
        JobDO saved = validateJobExists(job.getJobId());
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
        JobDO job = validateJobExists(id);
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
        JobDO job = validateJobExists(id);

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
        // 1. 查询 Job 配置
        List<JobDO> jobList = jobMapper.selectList();

        // 2. 遍历处理
        for (JobDO job : jobList) {
            // 2.1 先删除，再创建
            schedulerManager.deleteJob(SchedulerManager.scheduleKey(job.getJobId()));
            schedulerManager.addJob(job.getJobId(), job.getHandlerName(), job.getHandlerParam(), job.getCronExpression(),
                    job.getRetryCount(), job.getRetryInterval());
            // 2.2 如果 status 为暂停，则需要暂停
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
        JobDO job = validateJobExists(id);
        jobMapper.deleteById(id);

        // 删除 Job 到 Quartz 中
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
        // 批量删除
        List<JobDO> jobs = jobMapper.selectByIds(ids);
        jobMapper.deleteByIds(ids);

        // 删除 Job 到 Quartz 中
        for (JobDO job : jobs) {
            schedulerManager.deleteJob(SchedulerManager.scheduleKey(job.getJobId()));
        }
    }

    /**
     * 校验定时任务是否存在。
     *
     * @param id 编号
     * @return 定时任务持久化对象
     * @since 1.0.0
     */
    private JobDO validateJobExists(Long id) {
        JobDO job = jobMapper.selectById(id);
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

}
