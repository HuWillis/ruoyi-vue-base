package com.ruoyi.framework.tracer.config;

import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.tracer.core.aop.BizTraceAspect;
import com.ruoyi.framework.tracer.core.filter.TraceFilter;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

/**
 * Tracer 配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnClass(name = {
        "io.opentelemetry.api.trace.Tracer", // 来自 opentelemetry-api.jar
        "jakarta.servlet.Filter"
})
@EnableConfigurationProperties(TracerProperties.class)
@ConditionalOnProperty(prefix = "ruoyi.tracer", value = "enable", matchIfMissing = true)
public class RuoyiTracerAutoConfiguration {

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Value("${spring.application.name:application}")
    private String applicationName;

    /**
     * 提供创建调用链跟踪片段的入口。
     *
     * @return 交由 Spring 管理的 Tracer 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean
    public Tracer tracer() {
        return GlobalOpenTelemetry.getTracer(applicationName);
    }

    /**
     * 为标注的业务调用记录跟踪信息。
     *
     * @param tracer 链路跟踪器
     * @return 交由 Spring 管理的 BizTraceAspect 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean
    public BizTraceAspect bizTracingAop(Tracer tracer) {
        return new BizTraceAspect(tracer);
    }

    /**
     * 创建 TraceFilter 过滤器，响应 header 设置 traceId。
     *
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<TraceFilter> traceFilter() {
        FilterRegistrationBean<TraceFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TraceFilter());
        registrationBean.setOrder(WebFilterOrderEnum.TRACE_FILTER);
        return registrationBean;
    }

}
