package com.ruoyi.framework.tenant.core.db;

import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;

import java.util.Collection;
import java.util.Map;

/**
 * 沿用 MyBatis-Plus 行过滤，对显式携带租户列的实体插入额外检查归属。
 * 插件遇到已有 tenant_id 列时不会覆盖该列，因此必须在生成 SQL 前校验。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantWriteInterceptor extends TenantLineInnerInterceptor {

    /**
     * 使用同一租户规则处理读写。
     *
     * @param handler 租户列与共享表规则
     * @since 1.0.0
     */
    public TenantWriteInterceptor(TenantDatabaseInterceptor handler) {
        super(handler);
    }

    /**
     * 普通插入、批量插入和带参数名的实体插入均需校验。
     *
     * @param executor MyBatis 执行器
     * @param ms 当前映射语句
     * @param parameter 插入参数
     * @since 1.0.0
     */
    @Override
    public void beforeUpdate(Executor executor, MappedStatement ms, Object parameter) {
        if (ms.getSqlCommandType() != SqlCommandType.INSERT || TenantContextHolder.isIgnore()) {
            return;
        }
        if (parameter instanceof Map<?, ?>) {
            ((Map<?, ?>) parameter).values().forEach(this::validateParameter);
        } else {
            validateParameter(parameter);
        }
    }

    /**
     * 拒绝显式指定其他租户的实体，缺省的租户列由 SQL 插件自动补齐。
     *
     * @param value 单个实体或批量参数
     * @since 1.0.0
     */
    private void validateParameter(Object value) {
        if (value instanceof Collection<?>) {
            ((Collection<?>) value).forEach(this::validateParameter);
        } else if (value instanceof TenantBaseDO) {
            Long tenantId = ((TenantBaseDO) value).getTenantId();
            if (tenantId != null && !tenantId.equals(TenantContextHolder.getRequiredTenantId())) {
                throw new IllegalArgumentException("禁止向其他租户写入数据");
            }
        }
    }
}
