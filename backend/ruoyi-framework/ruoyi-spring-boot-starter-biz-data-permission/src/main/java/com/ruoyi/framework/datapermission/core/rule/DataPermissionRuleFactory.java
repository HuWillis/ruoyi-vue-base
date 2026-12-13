package com.ruoyi.framework.datapermission.core.rule;

import java.util.List;

/**
 * {@link DataPermissionRule} 工厂接口
 * <p>
 * 作为 {@link DataPermissionRule} 的容器，提供管理能力
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DataPermissionRuleFactory {

    /**
     * 获取所有数据权限规则数组。
     *
     * @return 数据权限规则数组
     * @since 1.0.0
     */
    List<DataPermissionRule> getDataPermissionRules();

    /**
     * 获取指定 Mapper 的数据权限规则数组。
     *
     * @param mappedStatementId 指定 Mapper 的编号
     * @return 数据权限规则数组
     * @since 1.0.0
     */
    List<DataPermissionRule> getDataPermissionRule(String mappedStatementId);

}
