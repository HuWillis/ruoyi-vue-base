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

    /**
     * 判断指定租户是否管理全平台资源。
     *
     * @param id 登录用户所属租户编号
     * @return 仅系统租户返回 true
     * @since 1.0.0
     */
    boolean isSystemTenant(Long id);

}
