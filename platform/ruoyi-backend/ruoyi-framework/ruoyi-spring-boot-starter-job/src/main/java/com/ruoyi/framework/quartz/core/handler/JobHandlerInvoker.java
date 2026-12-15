package com.ruoyi.framework.quartz.core.handler;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import com.ruoyi.common.util.monitor.TracerUtils;
import com.ruoyi.framework.quartz.core.enums.JobDataKeyEnum;
import com.ruoyi.framework.quartz.core.service.JobExecutionScope;
import com.ruoyi.framework.quartz.core.service.JobLogFrameworkService;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.quartz.QuartzJobBean;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

import static cn.hutool.core.exceptions.ExceptionUtil.getRootCauseMessage;

/**
 * 基础 Job 调用者，负责调用 {@link JobHandler#execute(String)} 执行任务。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
@Slf4j
public class JobHandlerInvoker extends QuartzJobBean {

    /**
     * Spring应用上下文。
     *
     * @since 1.0.0
     */
    @Resource
    private ApplicationContext applicationContext;

    /**
     * 记录调度执行结果的框架接口。
     *
     * @since 1.0.0
     */
    @Resource
    private JobLogFrameworkService jobLogFrameworkService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void executeInternal(JobExecutionContext executionContext) throws JobExecutionException {
        Tracer tracer = applicationContext.getBeanProvider(Tracer.class).getIfAvailable();
        try (Scope ignored = TracerUtils.startSpan(tracer, "quartz.execute", SpanKind.INTERNAL, Context.current())) {
            JobExecutionScope scope = applicationContext.getBeanProvider(JobExecutionScope.class).getIfAvailable();
            if (scope == null) {
                executeOnce(executionContext);
            } else {
                scope.execute(executionContext, () -> executeOnce(executionContext));
            }
        }
    }

    /**
     * 在同一执行上下文内完成日志创建、处理器调用与结果回写。
     *
     * @param executionContext 当前调度
     * @throws JobExecutionException 执行失败并按配置请求重试
     * @since 1.0.0
     */
    private void executeOnce(JobExecutionContext executionContext) throws JobExecutionException {
        // 第一步，获得 Job 数据
        Long jobId = executionContext.getMergedJobDataMap().getLong(JobDataKeyEnum.JOB_ID.name());
        String jobHandlerName = executionContext.getMergedJobDataMap().getString(JobDataKeyEnum.JOB_HANDLER_NAME.name());
        String jobHandlerParam = executionContext.getMergedJobDataMap().getString(JobDataKeyEnum.JOB_HANDLER_PARAM.name());
        int refireCount  = executionContext.getRefireCount();
        int retryCount = (Integer) executionContext.getMergedJobDataMap().getOrDefault(JobDataKeyEnum.JOB_RETRY_COUNT.name(), 0);
        int retryInterval = (Integer) executionContext.getMergedJobDataMap().getOrDefault(JobDataKeyEnum.JOB_RETRY_INTERVAL.name(), 0);

        // 第二步，执行任务
        Long jobLogId = null;
        LocalDateTime startTime = LocalDateTime.now();
        String data = null;
        Throwable exception = null;
        try {
            // 记录 Job 日志（初始）
            jobLogId = jobLogFrameworkService.createJobLog(jobId, startTime, jobHandlerName, jobHandlerParam, refireCount + 1);
            // 执行任务
            data = this.executeInternal(jobHandlerName, jobHandlerParam);
        } catch (Throwable ex) {
            exception = ex;
        }

        // 第三步，记录执行日志
        this.updateJobLogResultAsync(jobLogId, startTime, data, exception, executionContext);

        // 第四步，处理有异常的情况
        handleException(exception, refireCount, retryCount, retryInterval);
    }

    /**
     * 在调度器触发时调用任务处理器。
     *
     * @param jobHandlerName 定时任务处理器名称
     * @param jobHandlerParam 定时任务处理器参数
     * @return 处理后的字符串
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    private String executeInternal(String jobHandlerName, String jobHandlerParam) throws Exception {
        // 获得 JobHandler 对象
        JobHandler jobHandler = applicationContext.getBean(jobHandlerName, JobHandler.class);
        Assert.notNull(jobHandler, "JobHandler 不会为空");
        // 执行任务
        return jobHandler.execute(jobHandlerParam);
    }

    /**
     * 更新任务日志结果异步。
     *
     * @param jobLogId 任务日志编号
     * @param startTime 开始时间
     * @param data 数据
     * @param exception 异常信息
     * @param executionContext 执行上下文上下文
     * @since 1.0.0
     */
    private void updateJobLogResultAsync(Long jobLogId, LocalDateTime startTime, String data, Throwable exception,
                                         JobExecutionContext executionContext) {
        LocalDateTime endTime = LocalDateTime.now();
        // 处理是否成功
        boolean success = exception == null;
        if (!success) {
            data = getRootCauseMessage(exception);
        }
        // 更新日志
        try {
            jobLogFrameworkService.updateJobLogResultAsync(jobLogId, endTime, (int) LocalDateTimeUtil.between(startTime, endTime).toMillis(), success, data);
        } catch (Exception ex) {
            log.error("[executeInternal][Job({}) logId({}) 记录执行日志失败({}/{})]",
                    executionContext.getJobDetail().getKey(), jobLogId, success, data);
        }
    }

    /**
     * 处理异常信息。
     *
     * @param exception 异常信息
     * @param refireCount 重新触发次数
     * @param retryCount 重试次数
     * @param retryInterval 重试间隔
     * @throws JobExecutionException 底层操作失败时抛出
     * @since 1.0.0
     */
    private void handleException(Throwable exception,
                                 int refireCount, int retryCount, int retryInterval) throws JobExecutionException {
        // 如果有异常，则进行重试
        if (exception == null) {
            return;
        }
        // 情况一：如果到达重试上限，则直接抛出异常即可
        if (refireCount >= retryCount) {
            throw new JobExecutionException(exception);
        }

        // 情况二：如果未到达重试上限，则 sleep 一定间隔时间，然后重试
        // 这里使用 sleep 来实现，主要还是希望实现比较简单。因为，同一时间，不会存在大量失败的 Job。
        if (retryInterval > 0) {
            ThreadUtil.sleep(retryInterval);
        }
        // 第二个参数，refireImmediately = true，表示立即重试
        throw new JobExecutionException(exception, true);
    }

}
