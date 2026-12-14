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

    /**
     * 单租户启动时解析唯一系统租户，不接受请求头指定的编号。
     *
     * @return 唯一有效系统租户的正编号
     * @throws IllegalStateException 现有数据库不符合单租户条件
     * @since 1.0.0
     */
    Long requireSingleTenantId();

}
