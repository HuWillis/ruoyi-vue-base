package com.ruoyi.infra.job.service;

import com.google.common.collect.ImmutableList;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.quartz.core.enums.JobDataKeyEnum;
import com.ruoyi.framework.quartz.core.handler.JobHandlerInvoker;
import com.ruoyi.framework.quartz.core.scheduler.SchedulerManager;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.infra.job.mapper.JobMapper;
import com.ruoyi.infra.job.model.entity.JobDO;
import org.junit.jupiter.api.Test;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证逐租户执行时的失败隔离、重试范围和线程上下文恢复。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class TenantJobDispatcherTest {

    /**
     * 中途失败不能中断后续租户，重试仅补偿失败租户，调用前后的身份保持不变。
     *
     * @throws JobExecutionException 重试未按预期完成
     * @since 1.0.0
     */
    @Test
    void retryOnlyFailedTenants() throws JobExecutionException {
        JobMapper jobs = mock(JobMapper.class);
        TenantCommonApi tenants = mock(TenantCommonApi.class);
        TenantJobDispatcher dispatcher = new TenantJobDispatcher(jobs, tenants);
        ReflectionTestUtils.setField(dispatcher, "tenantEnabled", true);
        JobDO job = JobDO.builder().jobId(7L).jobType(JobDO.EACH_TENANT).handlerName("demoJob").build();
        job.setTenantId(1L);
        when(jobs.selectById(7L)).thenReturn(job);
        when(tenants.isSystemTenant(1L)).thenReturn(true);
        when(tenants.getTenantIdList()).thenReturn(ImmutableList.of(1L, 2L, 3L));

        JobExecutionContext context = mock(JobExecutionContext.class);
        JobDataMap data = new JobDataMap();
        data.put(JobDataKeyEnum.JOB_ID.name(), 7L);
        data.put(JobDataKeyEnum.JOB_HANDLER_NAME.name(), "demoJob");
        when(context.getMergedJobDataMap()).thenReturn(data);
        when(context.getJobDetail()).thenReturn(JobBuilder.newJob(JobHandlerInvoker.class)
                .withIdentity(SchedulerManager.scheduleKey(7L)).build());
        Map<Object, Object> state = new HashMap<>();
        doAnswer(call -> state.put(call.getArgument(0), call.getArgument(1))).when(context).put(any(), any());
        when(context.get(any())).thenAnswer(call -> state.get(call.getArgument(0)));

        List<Long> executed = new ArrayList<>();
        TenantContextHolder.setTenantId(90L);
        try {
            JobExecutionException failure = assertThrows(JobExecutionException.class, () ->
                    dispatcher.execute(context, () -> {
                        Long tenant = TenantContextHolder.getRequiredTenantId();
                        executed.add(tenant);
                        if (tenant.equals(2L)) {
                            throw new JobExecutionException(new IllegalStateException(), true);
                        }
                    }));
            assertTrue(failure.refireImmediately());
            assertEquals(ImmutableList.of(1L, 2L, 3L), executed);
            assertEquals(90L, TenantContextHolder.getRequiredTenantId());
            dispatcher.execute(context, () -> executed.add(TenantContextHolder.getRequiredTenantId()));
            assertEquals(ImmutableList.of(1L, 2L, 3L, 2L), executed);
            assertEquals(90L, TenantContextHolder.getRequiredTenantId());
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 普通租户即使选中获准的处理器，也不能扩大执行范围。
     *
     * @since 1.0.0
     */
    @Test
    void restrictTenantToOwnApprovedHandler() {
        TenantJobDispatcher dispatcher = new TenantJobDispatcher(mock(JobMapper.class), mock(TenantCommonApi.class));
        ReflectionTestUtils.setField(dispatcher, "tenantEnabled", true);
        ReflectionTestUtils.setField(dispatcher, "tenantHandlers", Collections.singleton("demoJob"));
        dispatcher.validate(2L, JobDO.OWN_TENANT, "demoJob");
        assertThrows(ServiceException.class, () -> dispatcher.validate(2L, JobDO.EACH_TENANT, "demoJob"));
        assertThrows(ServiceException.class, () -> dispatcher.validate(2L, JobDO.PLATFORM, "demoJob"));
        assertThrows(ServiceException.class, () -> dispatcher.validate(2L, JobDO.OWN_TENANT, "maintenanceJob"));
    }

}
