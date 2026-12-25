package com.ruoyi.infra.job.service;

import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.quartz.core.scheduler.SchedulerManager;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.vo.JobSaveReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import com.ruoyi.infra.job.mapper.JobMapper;
import com.ruoyi.infra.job.model.enums.JobStatusEnum;
import com.ruoyi.infra.job.job.JobLogCleanJob;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.quartz.SchedulerException;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Arrays;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * 验证 JobServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(JobServiceImpl.class)
public class JobServiceImplTest extends BaseDbUnitTest {

    /**
     * 定时任务服务。
     *
     * @since 1.0.0
     */
    @Resource
    private JobServiceImpl jobService;
    /**
     * 定时任务数据访问接口。
     *
     * @since 1.0.0
     */
    @MockitoSpyBean
    private JobMapper jobMapper;
    /**
     * 模拟调度器管理器的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SchedulerManager schedulerManager;

    /**
     * 清理过期调度日志的定时任务。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private JobLogCleanJob jobLogCleanJob;

    /**
     * 验证 createJob 在 cronExpressionValid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateJob_cronExpressionValid() {
        // 准备参数。Cron 表达式为 String 类型，默认随机字符串。
        JobSaveReqVO reqVO = randomPojo(JobSaveReqVO.class);

        assertServiceException(() -> jobService.createJob(reqVO), JOB_CRON_EXPRESSION_VALID);
    }

    /**
     * 验证 createJob 在 jobHandlerExists 场景下的处理行为。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateJob_jobHandlerExists() throws SchedulerException {
        // 准备参数 指定 Cron 表达式
        JobSaveReqVO reqVO = randomPojo(JobSaveReqVO.class, o -> o.setCronExpression("0 0/1 * * * ? *"));
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(reqVO.getHandlerName())))
                    .thenReturn(jobLogCleanJob);

            jobService.createJob(reqVO);
            assertServiceException(() -> jobService.createJob(reqVO), JOB_HANDLER_EXISTS);
        }
    }

    /**
     * 验证 createJob 正常输入时的处理结果。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateJob_success() throws SchedulerException {
        // 准备参数 指定 Cron 表达式
        JobSaveReqVO reqVO = randomPojo(JobSaveReqVO.class, o -> o.setCronExpression("0 0/1 * * * ? *"))
                .setId(null);
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(reqVO.getHandlerName())))
                    .thenReturn(jobLogCleanJob);

            Long jobId = jobService.createJob(reqVO);
            assertNotNull(jobId);
            JobDO job = jobMapper.selectById(jobId);
            assertPojoEquals(reqVO, job, "id");
            assertEquals(JobStatusEnum.NORMAL.getStatus(), job.getStatus());
            verify(schedulerManager).addJob(eq(job.getJobId()), eq(job.getHandlerName()), eq(job.getHandlerParam()),
                    eq(job.getCronExpression()), eq(reqVO.getRetryCount()), eq(reqVO.getRetryInterval()));
        }
    }

    /**
     * 验证 updateJob 在 jobNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJob_jobNotExists(){
        JobSaveReqVO reqVO = randomPojo(JobSaveReqVO.class, o -> o.setCronExpression("0 0/1 * * * ? *"));

        assertServiceException(() -> jobService.updateJob(reqVO), JOB_NOT_EXISTS);
    }

    /**
     * 验证 updateJob 在 onlyNormalStatus 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJob_onlyNormalStatus(){
        JobDO job = randomPojo(JobDO.class, o -> o.setStatus(JobStatusEnum.INIT.getStatus()));
        jobMapper.insert(job);
        JobSaveReqVO updateReqVO = randomPojo(JobSaveReqVO.class, o -> {
            o.setId(job.getJobId());
            o.setHandlerName(job.getHandlerName());
            o.setCronExpression("0 0/1 * * * ? *");
        });

        assertServiceException(() -> jobService.updateJob(updateReqVO),
                JOB_UPDATE_ONLY_NORMAL_STATUS);
    }

    /**
     * 验证 updateJob 正常输入时的处理结果。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testUpdateJob_success() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class, o -> o.setStatus(JobStatusEnum.NORMAL.getStatus()));
        jobMapper.insert(job);
        JobSaveReqVO updateReqVO = randomPojo(JobSaveReqVO.class, o -> {
            o.setId(job.getJobId());
            o.setHandlerName(job.getHandlerName());
            o.setCronExpression("0 0/1 * * * ? *");
        });
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(eq(updateReqVO.getHandlerName())))
                    .thenReturn(jobLogCleanJob);

            jobService.updateJob(updateReqVO);
            JobDO updateJob = jobMapper.selectById(updateReqVO.getId());
            assertPojoEquals(updateReqVO, updateJob);
            String firstParam = updateReqVO.getHandlerParam();
            jobService.updateJob(updateReqVO.setHandlerParam(null));
            assertEquals(firstParam, jobMapper.selectById(job.getJobId()).getHandlerParam());
            verify(schedulerManager, times(2)).updateJob(eq(SchedulerManager.scheduleKey(job.getJobId())), eq(firstParam),
                    eq(updateReqVO.getCronExpression()), eq(updateReqVO.getRetryCount()), eq(updateReqVO.getRetryInterval()));
            jobService.updateJob(updateReqVO.setHandlerParam(""));
            assertEquals("", jobMapper.selectById(job.getJobId()).getHandlerParam());
            verify(schedulerManager).updateJob(eq(SchedulerManager.scheduleKey(job.getJobId())), eq(""),
                    eq(updateReqVO.getCronExpression()), eq(updateReqVO.getRetryCount()), eq(updateReqVO.getRetryInterval()));
        }
    }

    /**
     * 验证 updateJobStatus 在 changeStatusInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobStatus_changeStatusInvalid() {
        assertServiceException(() -> jobService.updateJobStatus(1L, JobStatusEnum.INIT.getStatus()),
                JOB_CHANGE_STATUS_INVALID);
    }

    /**
     * 验证 updateJobStatus 在 changeStatusEquals 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobStatus_changeStatusEquals() {
        JobDO job = randomPojo(JobDO.class, o -> o.setStatus(JobStatusEnum.NORMAL.getStatus()));
        jobMapper.insert(job);

        assertServiceException(() -> jobService.updateJobStatus(job.getJobId(), job.getStatus()),
                JOB_CHANGE_STATUS_EQUALS);
    }

    /**
     * 核对 updateJobStatus 在 stopSuccess 场景下的调用参数与执行次数。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobStatus_stopSuccess() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class, o -> o.setStatus(JobStatusEnum.NORMAL.getStatus()));
        jobMapper.insert(job);

        jobService.updateJobStatus(job.getJobId(), JobStatusEnum.STOP.getStatus());
        JobDO dbJob = jobMapper.selectById(job.getJobId());
        assertEquals(JobStatusEnum.STOP.getStatus(), dbJob.getStatus());
        verify(schedulerManager).pauseJob(eq(SchedulerManager.scheduleKey(job.getJobId())));
    }

    /**
     * 核对 updateJobStatus 在 normalSuccess 场景下的调用参数与执行次数。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobStatus_normalSuccess() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class, o -> o.setStatus(JobStatusEnum.STOP.getStatus()));
        jobMapper.insert(job);

        jobService.updateJobStatus(job.getJobId(), JobStatusEnum.NORMAL.getStatus());
        JobDO dbJob = jobMapper.selectById(job.getJobId());
        assertEquals(JobStatusEnum.NORMAL.getStatus(), dbJob.getStatus());
        verify(schedulerManager).resumeJob(eq(SchedulerManager.scheduleKey(job.getJobId())));
    }

    /**
     * 验证 triggerJob 正常输入时的处理结果。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testTriggerJob_success() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class);
        jobMapper.insert(job);

        jobService.triggerJob(job.getJobId());
        verify(schedulerManager).triggerJob(eq(job.getJobId()),
                eq(job.getHandlerName()), eq(job.getHandlerParam()));
    }

    /**
     * 验证 deleteJob 正常输入时的处理结果。
     *
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDeleteJob_success() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class);
        jobMapper.insert(job);

        jobService.deleteJob(job.getJobId());
        // 校验不存在
        assertNull(jobMapper.selectById(job.getJobId()));
        verify(schedulerManager).deleteJob(eq(SchedulerManager.scheduleKey(job.getJobId())));
    }

    /** 重复、缺失编号不应进入数据库删除范围，Quartz 只移除已命中任务的调度。 */
    @Test
    void deleteOnlyLockedJobs() throws SchedulerException {
        JobDO job = randomPojo(JobDO.class);
        jobMapper.insert(job);
        Long id = job.getJobId();

        jobService.deleteJobList(Arrays.asList(id, -1L, id));

        verify(jobMapper).deleteByIds(argThat(ids -> ids.size() == 1 && ids.contains(id)));
        assertNull(jobMapper.selectById(id));
        verify(schedulerManager).deleteJob(SchedulerManager.scheduleKey(id));
        verifyNoMoreInteractions(schedulerManager);
    }

    /**
     * 逐项核对 getJobPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetJobPage() {
        JobDO dbJob = randomPojo(JobDO.class, o -> {
            o.setName("定时任务测试");
            o.setHandlerName("handlerName 单元测试");
            o.setStatus(JobStatusEnum.INIT.getStatus());
        });
        jobMapper.insert(dbJob);
        // 测试 name 不匹配
        jobMapper.insert(cloneIgnoreId(dbJob, o -> o.setName("土豆")));
        // 测试 status 不匹配
        jobMapper.insert(cloneIgnoreId(dbJob, o -> o.setStatus(JobStatusEnum.NORMAL.getStatus())));
        // 测试 handlerName 不匹配
        jobMapper.insert(cloneIgnoreId(dbJob, o -> o.setHandlerName(randomString())));
        JobPageReqVO reqVo = new JobPageReqVO();
        reqVo.setName("定时");
        reqVo.setStatus(JobStatusEnum.INIT.getStatus());
        reqVo.setHandlerName("单元");

        PageResult<JobDO> pageResult = jobService.getJobPage(reqVo);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbJob, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getJob 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetJob() {
        JobDO dbJob = randomPojo(JobDO.class);
        jobMapper.insert(dbJob);
        JobDO job = jobService.getJob(dbJob.getJobId());
        assertPojoEquals(dbJob, job);
    }

    /**
     * 调度权限策略在独立集成测试中验证。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantJobDispatcher dispatcher;

}
