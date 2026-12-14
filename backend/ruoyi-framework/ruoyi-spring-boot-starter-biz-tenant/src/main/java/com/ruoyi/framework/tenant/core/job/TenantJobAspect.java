package com.ruoyi.framework.tenant.core.job;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.tenant.core.service.TenantFrameworkService;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 多租户 JobHandler AOP。
 * <p>
 * 任务执行时，会按照租户逐个执行 Job 的逻辑
 * <p>
 * 注意，需要保证 JobHandler 的幂等性。因为 Job 因为某个租户执行失败重试时，之前执行成功的租户也会再次执行。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Aspect
@RequiredArgsConstructor
@Slf4j
public class TenantJobAspect {

    /**
     * 租户框架服务。
     *
     * @since 1.0.0
     */
    private final TenantFrameworkService tenantFrameworkService;

    /**
     * 在目标方法执行前后应用切面逻辑。
     *
     * @param joinPoint 切面连接点
     * @param tenantJob 多租户 Job 注解
     * @return 处理后的字符串，无结果时为 null
     * @since 1.0.0
     */
    @Around("@annotation(tenantJob)")
    public String around(ProceedingJoinPoint joinPoint, TenantJob tenantJob) throws Throwable {
        // 调度器已选择执行租户时只运行本次，禁止嵌套遍历其他租户。
        if (TenantContextHolder.getTenantId() != null && !TenantContextHolder.isIgnore()) {
            return StrUtil.toStringOrEmpty(joinPoint.proceed());
        }
        // 获得租户列表
        List<Long> tenantIds = tenantFrameworkService.getTenantIds();
        if (CollUtil.isEmpty(tenantIds)) {
            return null;
        }

        // 逐个租户，执行 Job
        Map<Long, String> results = new ConcurrentHashMap<>();
        tenantIds.parallelStream().forEach(tenantId -> {
            // 先通过 parallel 实现并行；1）多个租户，是一条执行日志；2）异常的情况
            TenantUtils.execute(tenantId, () -> {
                try {
                    Object result = joinPoint.proceed();
                    results.put(tenantId, StrUtil.toStringOrEmpty(result));
                } catch (Throwable e) {
                    log.error("[execute][租户({}) 执行 Job 发生异常", tenantId, e);
                    results.put(tenantId, ExceptionUtil.getRootCauseMessage(e));
                }
            });
        });
        return JsonUtils.toJsonString(results);
    }

}
