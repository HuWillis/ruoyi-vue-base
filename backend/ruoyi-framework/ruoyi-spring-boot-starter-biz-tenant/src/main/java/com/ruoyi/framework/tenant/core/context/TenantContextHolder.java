package com.ruoyi.framework.tenant.core.context;

import com.ruoyi.common.enums.DocumentEnum;
import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * 多租户上下文 Holder。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantContextHolder {

    /**
     * 当前租户编号。
     *
     * @since 1.0.0
     */
    private static final ThreadLocal<Long> TENANT_ID = new TransmittableThreadLocal<>();

    /**
     * 是否忽略租户。
     *
     * @since 1.0.0
     */
    private static final ThreadLocal<Boolean> IGNORE = new TransmittableThreadLocal<>();

    /**
     * 获取租户编号。
     *
     * @return 租户编号
     * @since 1.0.0
     */
    public static Long getTenantId() {
        return TENANT_ID.get();
    }

    /**
     * 获取租户编号。如果不存在，则抛出 NullPointerException 异常。
     *
     * @return 租户编号
     * @since 1.0.0
     */
    public static Long getRequiredTenantId() {
        Long tenantId = getTenantId();
        if (tenantId == null) {
            throw new NullPointerException("TenantContextHolder 不存在租户编号！可参考文档："
                + DocumentEnum.TENANT.getUrl());
        }
        return tenantId;
    }

    /**
     * 设置租户编号。
     *
     * @param tenantId 租户编号
     * @since 1.0.0
     */
    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    /**
     * 设置当前上下文的租户忽略标记。
     *
     * @param ignore 是否忽略
     * @since 1.0.0
     */
    public static void setIgnore(Boolean ignore) {
        IGNORE.set(ignore);
    }

    /**
     * 当前是否忽略租户。
     *
     * @return 是否忽略
     * @since 1.0.0
     */
    public static boolean isIgnore() {
        return Boolean.TRUE.equals(IGNORE.get());
    }

    /**
     * 清理当前线程保存的上下文。
     *
     * @since 1.0.0
     */
    public static void clear() {
        TENANT_ID.remove();
        IGNORE.remove();
    }

}
