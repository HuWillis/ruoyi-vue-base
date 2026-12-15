package com.ruoyi.framework.datapermission.config;

import com.ruoyi.framework.security.spi.permission.PermissionCommonApi;
import com.ruoyi.framework.datapermission.core.rule.dept.DeptDataPermissionRule;
import com.ruoyi.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import com.ruoyi.framework.security.core.LoginUser;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 基于部门的数据权限 AutoConfiguration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnClass(LoginUser.class)
@ConditionalOnBean(value = {DeptDataPermissionRuleCustomizer.class})
public class RuoyiDeptDataPermissionAutoConfiguration {

    /**
     * 按用户的部门授权范围构造数据过滤条件。
     *
     * @param permissionApi 权限跨模块接口
     * @param customizers 参与处理的元素集合
     * @return 交由 Spring 管理的 DeptDataPermissionRule 实例
     * @since 1.0.0
     */
    @Bean
    public DeptDataPermissionRule deptDataPermissionRule(PermissionCommonApi permissionApi,
                                                         List<DeptDataPermissionRuleCustomizer> customizers) {
        // 创建 DeptDataPermissionRule 对象
        DeptDataPermissionRule rule = new DeptDataPermissionRule(permissionApi);
        // 补全表配置
        customizers.forEach(customizer -> customizer.customize(rule));
        return rule;
    }

}
