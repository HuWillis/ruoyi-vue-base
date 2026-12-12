package com.ruoyi.framework.tenant.core.db;

import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拓展多租户的 BaseDO 基类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class TenantBaseDO extends BaseDO {

    /**
     * 多租户编号。
     *
     * @since 1.0.0
     */
    private Long tenantId;

}
