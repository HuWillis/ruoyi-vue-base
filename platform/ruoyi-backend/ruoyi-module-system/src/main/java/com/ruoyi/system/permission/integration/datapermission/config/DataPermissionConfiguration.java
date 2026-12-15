package com.ruoyi.system.permission.integration.datapermission.config;

import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * system 模块的数据权限 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
public class DataPermissionConfiguration {

    /**
     * 配置应用数据表的部门权限字段。
     *
     * @return 交由 Spring 管理的 DeptDataPermissionRuleCustomizer 实例
     * @since 1.0.0
     */
    @Bean
    public DeptDataPermissionRuleCustomizer sysDeptDataPermissionRuleCustomizer() {
        return rule -> {
            // dept
            rule.addDeptColumn(AdminUserDO.class);
            rule.addDeptColumn(DeptDO.class, "dept_id");
            // user
            rule.addUserColumn(AdminUserDO.class, "user_id");
        };
    }

}
