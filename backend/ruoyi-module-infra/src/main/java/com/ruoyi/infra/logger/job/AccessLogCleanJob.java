package com.ruoyi.infra.logger.job;

import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.infra.logger.service.ApiAccessLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 物理删除 N 天前的访问日志的 Job。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class AccessLogCleanJob implements JobHandler {

    /**
     * API 访问日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiAccessLogService apiAccessLogService;

    /**
     * 清理超过（14）天的日志。
     *
     * @since 1.0.0
     */
    private static final Integer JOB_CLEAN_RETAIN_DAY = 14;

    /**
     * 每次删除间隔的条数，如果值太高可能会造成数据库的压力过大。
     *
     * @since 1.0.0
     */
    private static final Integer DELETE_LIMIT = 100;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @TenantIgnore
    public String execute(String param) {
        Integer count = apiAccessLogService.cleanAccessLog(JOB_CLEAN_RETAIN_DAY, DELETE_LIMIT);
        log.info("[execute][定时执行清理访问日志数量 ({}) 个]", count);
        return String.format("定时执行清理访问日志数量 %s 个", count);
    }

}
