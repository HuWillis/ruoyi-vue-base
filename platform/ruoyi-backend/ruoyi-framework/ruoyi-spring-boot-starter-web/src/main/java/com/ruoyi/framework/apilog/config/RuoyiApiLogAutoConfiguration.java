package com.ruoyi.framework.apilog.config;

import com.ruoyi.framework.apilog.core.filter.ApiAccessLogFilter;
import com.ruoyi.framework.apilog.core.interceptor.ApiAccessLogInterceptor;
import com.ruoyi.framework.apilog.spi.ApiAccessLogCommonApi;
import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.config.RuoyiWebAutoConfiguration;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 配置接口访问与异常日志的采集组件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = RuoyiWebAutoConfiguration.class)
public class RuoyiApiLogAutoConfiguration implements WebMvcConfigurer {

    /**
     * 创建 ApiAccessLogFilter Bean，记录 API 请求日志。
     *
     * @param webProperties Web配置属性
     * @param applicationName 应用名
     * @param apiAccessLogApi API 访问日志的跨模块接口
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnProperty(prefix = "ruoyi.access-log", value = "enable", matchIfMissing = true) // 允许使用 ruoyi.access-log.enable=false 禁用访问日志
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter(WebProperties webProperties,
                                                                         @Value("${spring.application.name}") String applicationName,
                                                                         ApiAccessLogCommonApi apiAccessLogApi) {
        ApiAccessLogFilter filter = new ApiAccessLogFilter(webProperties, applicationName, apiAccessLogApi);
        return createFilterBean(filter, WebFilterOrderEnum.API_ACCESS_LOG_FILTER);
    }

    /**
     * 创建过滤条件组件。
     *
     * @param <T> 数据类型
     * @param filter 过滤条件
     * @param order 顺序
     * @return 包含过滤器和执行顺序的注册信息
     * @since 1.0.0
     */
    private static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiAccessLogInterceptor());
    }

}
