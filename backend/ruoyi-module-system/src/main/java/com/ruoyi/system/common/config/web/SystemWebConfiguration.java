package com.ruoyi.system.common.config.web;

import com.ruoyi.framework.swagger.config.RuoyiSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * system 模块的 web 组件的 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
public class SystemWebConfiguration {

    /**
     * system 模块的 API 分组。
     *
     * @return 交由 Spring 管理的 GroupedOpenApi 实例
     * @since 1.0.0
     */
    @Bean
    public GroupedOpenApi systemGroupedOpenApi() {
        return RuoyiSwaggerAutoConfiguration.buildGroupedOpenApi("system");
    }

}
