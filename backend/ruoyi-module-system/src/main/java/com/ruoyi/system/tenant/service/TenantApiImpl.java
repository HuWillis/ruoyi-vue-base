package com.ruoyi.system.tenant.service;

import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.system.tenant.service.TenantService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 多租户的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class TenantApiImpl implements TenantCommonApi {

    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantService tenantService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Long> getTenantIdList() {
        return tenantService.getTenantIdList();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateTenant(Long id) {
        tenantService.validTenant(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean isSystemTenant(Long id) {
        TenantDO tenant = id == null ? null : tenantService.getTenant(id);
        return tenant != null && TenantDO.PACKAGE_ID_SYSTEM.equals(tenant.getPackageId());
    }

}
