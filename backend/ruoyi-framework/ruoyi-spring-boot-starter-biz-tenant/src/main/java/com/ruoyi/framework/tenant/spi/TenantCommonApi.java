package com.ruoyi.framework.tenant.spi;

import java.util.List;

/**
 * 多租户的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantCommonApi {

    /**
     * 获取所有租户。
     *
     * @return 租户编号数组
     * @since 1.0.0
     */
    List<Long> getTenantIdList();

    /**
     * 校验租户是否合法。
     *
     * @param id 租户编号
     * @since 1.0.0
     */
    void validateTenant(Long id);

}
