package com.ruoyi.framework.tenant.core.db;

import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.toolkit.SqlParserUtils;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

import java.util.HashMap;
import java.util.Map;

/**
 * 基于 MyBatis Plus 多租户的功能，实现 DB 层面的多租户的功能。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantDatabaseInterceptor implements TenantLineHandler {

    /**
     * 忽略的表。
     * <p>
     * KEY：表名
     * VALUE：是否忽略
     *
     * @since 1.0.0
     */
    private final Map<String, Boolean> ignoreTables = new HashMap<>();

    /**
     * 创建 TenantDatabaseInterceptor 实例并初始化配置属性。
     *
     * @param properties 多租户配置
     * @since 1.0.0
     */
    public TenantDatabaseInterceptor(TenantProperties properties) {
        // 不同 DB 下，大小写的习惯不同，所以需要都添加进去
        properties.getIgnoreTables().forEach(table -> {
            addIgnoreTable(table, true);
        });
        // 在 OracleKeyGenerator 中，生成主键时，会查询这个表，查询这个表后，会自动拼接 TENANT_ID 导致报错
        addIgnoreTable("DUAL", true);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Expression getTenantId() {
        return new LongValue(TenantContextHolder.getRequiredTenantId());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean ignoreTable(String tableName) {
        // 情况一，全局忽略多租户
        if (TenantContextHolder.isIgnore()) {
            return true;
        }
        // 情况二，忽略多租户的表
        tableName = SqlParserUtils.removeWrapperSymbol(tableName);
        Boolean ignore = ignoreTables.get(tableName.toLowerCase());
        if (ignore == null) {
            ignore = computeIgnoreTable(tableName);
            synchronized (ignoreTables) {
                addIgnoreTable(tableName, ignore);
            }
        }
        return ignore;
    }

    /**
     * 将指定表加入租户过滤忽略列表。
     *
     * @param tableName 表名
     * @param ignore 是否忽略
     * @since 1.0.0
     */
    private void addIgnoreTable(String tableName, boolean ignore) {
        ignoreTables.put(tableName.toLowerCase(), ignore);
        ignoreTables.put(tableName.toUpperCase(), ignore);
    }

    /**
     * 计算指定表是否需要跳过租户过滤。
     *
     * @param tableName 表名
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    private boolean computeIgnoreTable(String tableName) {
        // 找不到的表，说明不是 ruoyi 项目里的，不进行拦截（忽略租户）
        TableInfo tableInfo = TableInfoHelper.getTableInfo(tableName);
        if (tableInfo == null) {
            return true;
        }
        // 如果继承了 TenantBaseDO 基类，显然不忽略租户
        if (TenantBaseDO.class.isAssignableFrom(tableInfo.getEntityType())) {
            return false;
        }
        // 如果添加了 @TenantIgnore 注解，则忽略租户
        TenantIgnore tenantIgnore = tableInfo.getEntityType().getAnnotation(TenantIgnore.class);
        return tenantIgnore != null;
    }

}
