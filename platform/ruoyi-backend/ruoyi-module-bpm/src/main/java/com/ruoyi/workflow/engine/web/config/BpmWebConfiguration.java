package com.ruoyi.workflow.engine.web.config;

import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.swagger.config.RuoyiSwaggerAutoConfiguration;
import com.ruoyi.workflow.engine.web.core.FlowableWebFilter;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * bpm 模块的 web 组件的 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
public class BpmWebConfiguration {

    /**
     * bpm 模块的 API 分组。
     *
     * @return 交由 Spring 管理的 GroupedOpenApi 实例
     * @since 1.0.0
     */
    @Bean
    public GroupedOpenApi bpmGroupedOpenApi() {
        return RuoyiSwaggerAutoConfiguration.buildGroupedOpenApi("bpm");
    }

    /**
     * 配置 Flowable Web 过滤器。
     *
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<FlowableWebFilter> flowableWebFilter() {
        FilterRegistrationBean<FlowableWebFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new FlowableWebFilter());
        registrationBean.setOrder(WebFilterOrderEnum.FLOWABLE_FILTER);
        return registrationBean;
    }

}
