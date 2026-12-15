package com.ruoyi.infra.job.service;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.framework.quartz.core.enums.JobDataKeyEnum;
import com.ruoyi.framework.quartz.core.scheduler.SchedulerManager;
import com.ruoyi.framework.quartz.core.service.JobExecutionScope;
import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.infra.job.mapper.JobMapper;
import com.ruoyi.infra.job.model.entity.JobDO;
import lombok.RequiredArgsConstructor;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.stream.Collectors;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 从应用任务记录确定执行租户，在执行前复核处理器和租户状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class TenantJobDispatcher implements JobExecutionScope {

    /**
     * 调度定义查询。
     *
     * @since 1.0.0
     */
    private final JobMapper jobs;

    /**
     * 租户状态校验。
     *
     * @since 1.0.0
     */
    private final TenantCommonApi tenants;

    /**
     * 平台允许普通租户使用的处理器名称。
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.job.tenant-handlers:demoJob}")
    private Set<String> tenantHandlers;

    /**
     * 是否按租户调度。
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.tenant.enable:true}")
    private boolean tenantEnabled;

    /**
     * 校验任务管理权限及执行范围，避免将未授权的名称传入 Spring 容器。
     *
     * @param owner 任务所属租户
     * @param type 任务类型
     * @param handler 处理器名称
     * @since 1.0.0
     */
    public void validate(Long owner, Integer type, String handler) {
        if (owner == null || owner <= 0 || type == null || type < JobDO.PLATFORM || type > JobDO.OWN_TENANT
                || (!tenants.isSystemTenant(owner)
                && (!JobDO.OWN_TENANT.equals(type) || !tenantHandlers.contains(handler)))) {
            throw exception0(GlobalErrorCodeConstants.FORBIDDEN.getCode(), "此租户无权使用该任务范围或处理器");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(JobExecutionContext context, Execution action) throws JobExecutionException {
        JobDataMap data = context.getMergedJobDataMap();
        long id = data.getLong(JobDataKeyEnum.JOB_ID.name());
        JobDO job = TenantUtils.executeIgnore(() -> jobs.selectById(id));
        if (job == null || !SchedulerManager.scheduleKey(id).equals(context.getJobDetail().getKey().getName())
                || !Objects.equals(job.getHandlerName(), data.getString(JobDataKeyEnum.JOB_HANDLER_NAME.name()))
                || !Objects.equals(job.getHandlerParam(), data.getString(JobDataKeyEnum.JOB_HANDLER_PARAM.name()))) {
            throw new JobExecutionException("任务已失效或调度参数过期，请重新同步");
        }
        validate(job.getTenantId(), job.getJobType(), job.getHandlerName());
        tenants.validateTenant(job.getTenantId());
        if (!tenantEnabled && !job.getTenantId().equals(tenants.requireSingleTenantId())) {
            throw new JobExecutionException("任务不属于当前系统租户");
        }
        List<Long> targets = tenantEnabled && JobDO.EACH_TENANT.equals(job.getJobType())
                ? tenants.getTenantIdList() : Collections.singletonList(Objects.requireNonNull(job.getTenantId()));
        // Quartz 立即重试时只重跑失败的租户，避免重复提交已成功的业务操作。
        Object previous = context.get("retryTenants");
        Set<Long> retries = new HashSet<>();
        List<JobExecutionException> failures = new ArrayList<>();
        for (Long tenant : targets) {
            if (previous instanceof Set<?> && !((Set<?>) previous).contains(tenant)) {
                continue;
            }
            TenantUtils.execute(tenant, () -> {
                try {
                    action.run();
                } catch (JobExecutionException ex) {
                    failures.add(ex);
                    if (ex.refireImmediately()) {
                        retries.add(tenant);
                    }
                }
            });
        }
        context.put("retryTenants", retries);
        if (!failures.isEmpty()) {
            throw new JobExecutionException(failures.get(0), !retries.isEmpty());
        }
    }

    /**
     * 返回平台允许普通租户配置的处理器。
     *
     * @return 可选处理器名称，按名称排序
     * @since 1.0.0
     */
    public List<String> availableHandlers() {
        return tenantHandlers.stream().filter(StringUtils::hasText).sorted()
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
    }

}
