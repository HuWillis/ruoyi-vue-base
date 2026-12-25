package com.ruoyi.infra.job.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.job.model.vo.log.JobLogPageReqVO;
import com.ruoyi.infra.job.model.entity.JobLogDO;
import com.ruoyi.infra.job.mapper.JobLogMapper;
import com.ruoyi.infra.job.model.enums.JobLogStatusEnum;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.addTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证 JobLogServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(JobLogServiceImpl.class)
public class JobLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 任务日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private JobLogServiceImpl jobLogService;
    /**
     * 任务日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private JobLogMapper jobLogMapper;

    /**
     * 核对 createJobLog 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateJobLog() {
        JobLogDO reqVO = randomPojo(JobLogDO.class, o -> o.setExecuteIndex(1));

        Long id = jobLogService.createJobLog(reqVO.getJobId(), reqVO.getBeginTime(),
                reqVO.getHandlerName(), reqVO.getHandlerParam(), reqVO.getExecuteIndex());
        assertNotNull(id);
        JobLogDO job = jobLogMapper.selectById(id);
        assertEquals(JobLogStatusEnum.RUNNING.getStatus(), job.getStatus());
    }

    /**
     * 验证 updateJobLogResultAsync 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobLogResultAsync_success() {
        JobLogDO log = randomPojo(JobLogDO.class, o -> {
            o.setExecuteIndex(1);
            o.setStatus(JobLogStatusEnum.RUNNING.getStatus());
        });
        jobLogMapper.insert(log);
        Long logId = log.getJobLogId();
        LocalDateTime endTime = randomLocalDateTime();
        Integer duration = randomInteger();
        boolean success = true;
        String result = randomString();

        jobLogService.updateJobLogResultAsync(logId, endTime, duration, success, result);
        JobLogDO dbLog = jobLogMapper.selectById(log.getJobLogId());
        assertEquals(endTime, dbLog.getEndTime());
        assertEquals(duration, dbLog.getDuration());
        assertEquals(JobLogStatusEnum.SUCCESS.getStatus(), dbLog.getStatus());
        assertEquals(result, dbLog.getResult());
    }

    /**
     * 验证 updateJobLogResultAsync 失败时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateJobLogResultAsync_failure() {
        JobLogDO log = randomPojo(JobLogDO.class, o -> {
            o.setExecuteIndex(1);
            o.setStatus(JobLogStatusEnum.RUNNING.getStatus());
        });
        jobLogMapper.insert(log);
        Long logId = log.getJobLogId();
        LocalDateTime endTime = randomLocalDateTime();
        Integer duration = randomInteger();
        boolean success = false;
        String result = randomString();

        jobLogService.updateJobLogResultAsync(logId, endTime, duration, success, result);
        JobLogDO dbLog = jobLogMapper.selectById(log.getJobLogId());
        assertEquals(endTime, dbLog.getEndTime());
        assertEquals(duration, dbLog.getDuration());
        assertEquals(JobLogStatusEnum.FAILURE.getStatus(), dbLog.getStatus());
        assertEquals(result, dbLog.getResult());
    }

    /**
     * 逐项核对 cleanJobLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCleanJobLog() {
        JobLogDO log01 = randomPojo(JobLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-3))))
                .setExecuteIndex(1);
        jobLogMapper.insert(log01);
        JobLogDO log02 = randomPojo(JobLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-1)).withNano(0)))
                .setExecuteIndex(1);
        jobLogMapper.insert(log02);
        Integer exceedDay = 2;
        Integer deleteLimit = 1;

        Integer count = jobLogService.cleanJobLog(exceedDay, deleteLimit);
        assertEquals(1, count);
        List<JobLogDO> logs = jobLogMapper.selectList();
        assertEquals(1, logs.size());
        assertPojoEquals(log02, logs.get(0));
    }

    /**
     * 逐项核对 getJobLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetJobLog() {
        JobLogDO dbJobLog = randomPojo(JobLogDO.class, o -> o.setExecuteIndex(1));
        jobLogMapper.insert(dbJobLog);
        Long id = dbJobLog.getJobLogId();

        JobLogDO jobLog = jobLogService.getJobLog(id);
        assertPojoEquals(dbJobLog, jobLog);
    }

    /**
     * 逐项核对 insert 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetJobPage() {
        JobLogDO dbJobLog = randomPojo(JobLogDO.class, o -> {
            o.setExecuteIndex(1);
            o.setHandlerName("handlerName 单元测试");
            o.setStatus(JobLogStatusEnum.SUCCESS.getStatus());
            o.setBeginTime(buildTime(2021, 1, 8));
            o.setEndTime(buildTime(2021, 1, 8));
        });
        jobLogMapper.insert(dbJobLog);
        // 测试 jobId 不匹配
        jobLogMapper.insert(cloneIgnoreId(dbJobLog, o -> o.setJobId(randomLongId())));
        // 测试 handlerName 不匹配
        jobLogMapper.insert(cloneIgnoreId(dbJobLog, o -> o.setHandlerName(randomString())));
        // 测试 beginTime 不匹配
        jobLogMapper.insert(cloneIgnoreId(dbJobLog, o -> o.setBeginTime(buildTime(2021, 1, 7))));
        // 测试 endTime 不匹配
        jobLogMapper.insert(cloneIgnoreId(dbJobLog, o -> o.setEndTime(buildTime(2021, 1, 9))));
        // 测试 status 不匹配
        jobLogMapper.insert(cloneIgnoreId(dbJobLog, o -> o.setStatus(JobLogStatusEnum.FAILURE.getStatus())));
        JobLogPageReqVO reqVo = new JobLogPageReqVO();
        reqVo.setJobId(dbJobLog.getJobId());
        reqVo.setHandlerName("单元");
        reqVo.setBeginTime(dbJobLog.getBeginTime());
        reqVo.setEndTime(dbJobLog.getEndTime());
        reqVo.setStatus(JobLogStatusEnum.SUCCESS.getStatus());

        PageResult<JobLogDO> pageResult = jobLogService.getJobLogPage(reqVo);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbJobLog, pageResult.getList().get(0));
    }

    /**
     * 错误的保留期不能清掉当日日志，零批次也不能反复执行删除。
     *
     * @since 1.0.0
     */
    @Test
    public void testRejectInvalidCleanupArguments() {
        assertThrows(IllegalArgumentException.class, () -> jobLogService.cleanJobLog(-1, 10));
        assertThrows(IllegalArgumentException.class, () -> jobLogService.cleanJobLog(30, 0));
    }

}
