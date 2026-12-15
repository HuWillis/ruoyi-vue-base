package com.ruoyi.framework.tenant.core.service;

import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.util.cache.CacheUtils;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.time.Duration;
import java.util.List;
import org.springframework.lang.NonNull;

/**
 * Tenant 框架服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class TenantFrameworkServiceImpl implements TenantFrameworkService {

    /**
     * 服务异常空值。
     *
     * @since 1.0.0
     */
    private static final ServiceException SERVICE_EXCEPTION_NULL = new ServiceException();

    /**
     * 多租户的跨模块接口。
     *
     * @since 1.0.0
     */
    private final TenantCommonApi tenantApi;

    /**
     * 针对 {@link #getTenantIds()} 的缓存。
     *
     * @since 1.0.0
     */
    private final LoadingCache<Object, List<Long>> getTenantIdsCache = CacheUtils.buildAsyncReloadingCache(
            Duration.ofMinutes(1L), // 过期时间 1 分钟
            new CacheLoader<Object, List<Long>>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                @NonNull
                public List<Long> load(@NonNull Object key) {
                    return tenantApi.getTenantIdList();
                }

            });

    /**
     * 针对 {@link #validTenant(Long)} 的缓存。
     *
     * @since 1.0.0
     */
    private final LoadingCache<Long, ServiceException> validTenantCache = CacheUtils.buildAsyncReloadingCache(
            Duration.ofMinutes(1L), // 过期时间 1 分钟
            new CacheLoader<Long, ServiceException>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                @NonNull
                public ServiceException load(@NonNull Long id) {
                    try {
                        tenantApi.validateTenant(id);
                        return SERVICE_EXCEPTION_NULL;
                    } catch (ServiceException ex) {
                        return ex;
                    }
                }

            });

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @SneakyThrows
    public List<Long> getTenantIds() {
        return getTenantIdsCache.get(Boolean.TRUE);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validTenant(Long id) {
        ServiceException serviceException = validTenantCache.getUnchecked(id);
        if (serviceException != SERVICE_EXCEPTION_NULL) {
            throw serviceException;
        }
    }

}
