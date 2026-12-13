package com.ruoyi.system.tenant.service.handler;

import java.util.Set;

/**
 * 租户菜单处理。
 * <p>
 * 目的：尽量减少租户逻辑耦合到系统中
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantMenuHandler {

    /**
     * 基于传入的租户菜单【全】列表，进行相关逻辑的执行。
     * <p>
     * 例如，返回可分配菜单的时候，可以移除多余的
     *
     * @param menuIds 菜单列表
     * @since 1.0.0
     */
    void handle(Set<Long> menuIds);

}
