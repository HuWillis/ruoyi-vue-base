package com.ruoyi.system.oauth2.job;

import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 物理删除过期 N 天的令牌的 Job。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class TokenCleanJob implements JobHandler {

    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2TokenService oauth2TokenService;

    /**
     * 清理过期（14）天的令牌。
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
        Integer refreshCount = oauth2TokenService.cleanRefreshToken(JOB_CLEAN_RETAIN_DAY, DELETE_LIMIT);
        log.info("[execute][定时执行清理刷新令牌数量 ({}) 个]", refreshCount);
        Integer accessCount = oauth2TokenService.cleanAccessToken(JOB_CLEAN_RETAIN_DAY, DELETE_LIMIT);
        log.info("[execute][定时执行清理访问令牌数量 ({}) 个]", accessCount);
        return String.format("定时执行清理刷新令牌数量 %s 个，访问令牌数量 %s 个", refreshCount, accessCount);
    }

}
