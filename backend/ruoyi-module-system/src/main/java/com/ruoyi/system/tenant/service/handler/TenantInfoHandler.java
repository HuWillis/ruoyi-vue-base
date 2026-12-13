package com.ruoyi.system.tenant.service.handler;

import com.ruoyi.system.tenant.model.entity.TenantDO;

/**
 * 租户信息处理。
 * <p>
 * 目的：尽量减少租户逻辑耦合到系统中
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantInfoHandler {

    /**
     * 基于传入的租户信息，进行相关逻辑的执行。
     * <p>
     * 例如，创建用户时，超过最大账户配额
     *
     * @param tenant 租户信息
     * @since 1.0.0
     */
    void handle(TenantDO tenant);

}
