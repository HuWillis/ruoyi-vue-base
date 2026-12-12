package com.ruoyi.framework.encrypt.config;

import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.encrypt.core.filter.ApiEncryptFilter;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static com.ruoyi.framework.web.config.RuoyiWebAutoConfiguration.createFilterBean;

/**
 * 装配接口请求解密和响应加密组件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@Slf4j
@EnableConfigurationProperties(ApiEncryptProperties.class)
@ConditionalOnProperty(prefix = "ruoyi.api-encrypt", name = "enable", havingValue = "true")
public class RuoyiApiEncryptAutoConfiguration {

    /**
     * 在请求进入控制器前注册接口加解密过滤器。
     *
     * @param webProperties Web配置属性
     * @param apiEncryptProperties HTTP API 加解密配置
     * @param requestMappingHandlerMapping 请求路径与控制器方法的映射
     * @param globalExceptionHandler 全局异常处理器
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<ApiEncryptFilter> apiEncryptFilter(WebProperties webProperties,
                                                                     ApiEncryptProperties apiEncryptProperties,
                                                                     RequestMappingHandlerMapping requestMappingHandlerMapping,
                                                                     GlobalExceptionHandler globalExceptionHandler) {
        ApiEncryptFilter filter = new ApiEncryptFilter(webProperties, apiEncryptProperties,
                requestMappingHandlerMapping, globalExceptionHandler);
        return createFilterBean(filter, WebFilterOrderEnum.API_ENCRYPT_FILTER);

    }

}
