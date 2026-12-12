package com.ruoyi.framework.datapermission.config;

import com.ruoyi.framework.datapermission.core.aop.DataPermissionAnnotationAdvisor;
import com.ruoyi.framework.datapermission.core.db.DataPermissionRuleHandler;
import com.ruoyi.framework.datapermission.core.rule.DataPermissionRule;
import com.ruoyi.framework.datapermission.core.rule.DataPermissionRuleFactory;
import com.ruoyi.framework.datapermission.core.rule.DataPermissionRuleFactoryImpl;
import com.ruoyi.framework.mybatis.core.util.MyBatisUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 数据权限的自动配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
public class RuoyiDataPermissionAutoConfiguration {

    /**
     * 汇集已注册的数据权限规则，供SQL拦截器按表选择。
     *
     * @param rules 规则
     * @return 交由 Spring 管理的 DataPermissionRuleFactory 实例
     * @since 1.0.0
     */
    @Bean
    public DataPermissionRuleFactory dataPermissionRuleFactory(List<DataPermissionRule> rules) {
        return new DataPermissionRuleFactoryImpl(rules);
    }

    /**
     * 将匹配的数据权限规则转换为查询条件。
     *
     * @param interceptor 拦截器
     * @param ruleFactory 规则工厂
     * @return 交由 Spring 管理的 DataPermissionRuleHandler 实例
     * @since 1.0.0
     */
    @Bean
    public DataPermissionRuleHandler dataPermissionRuleHandler(MybatisPlusInterceptor interceptor,
                                                               DataPermissionRuleFactory ruleFactory) {
        // 创建 DataPermissionInterceptor 拦截器
        DataPermissionRuleHandler handler = new DataPermissionRuleHandler(ruleFactory);
        DataPermissionInterceptor inner = new DataPermissionInterceptor(handler);
        // 添加到 interceptor 中
        // 需要加在首个，主要是为了在分页插件前面。这个是 MyBatis Plus 的规定
        MyBatisUtils.addInterceptor(interceptor, inner, 0);
        return handler;
    }

    /**
     * 拦截带数据权限注解的调用并维护规则上下文。
     *
     * @return 交由 Spring 管理的 DataPermissionAnnotationAdvisor 实例
     * @since 1.0.0
     */
    @Bean
    public DataPermissionAnnotationAdvisor dataPermissionAnnotationAdvisor() {
        return new DataPermissionAnnotationAdvisor();
    }

}
