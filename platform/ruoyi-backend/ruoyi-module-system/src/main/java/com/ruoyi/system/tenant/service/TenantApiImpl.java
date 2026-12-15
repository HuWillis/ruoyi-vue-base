package com.ruoyi.system.tenant.service;

import com.ruoyi.system.tenant.mapper.TenantMapper;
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
     * 启动时核验所有未删除租户，包括停用租户。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantMapper tenantMapper;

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

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long requireSingleTenantId() {
        List<TenantDO> tenants = tenantMapper.selectList();
        if (tenants.size() != 1 || !TenantDO.PACKAGE_ID_SYSTEM.equals(tenants.get(0).getPackageId())) {
            throw new IllegalStateException("单租户模式要求数据库中仅有一个系统租户，请核对 ruoyi.tenant.enable");
        }
        Long id = tenants.get(0).getTenantId();
        tenantService.validTenant(id);
        return id;
    }

}
