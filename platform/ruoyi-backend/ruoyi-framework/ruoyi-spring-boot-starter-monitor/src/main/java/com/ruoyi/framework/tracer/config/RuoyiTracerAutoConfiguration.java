package com.ruoyi.framework.tracer.config;

import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.tracer.core.TraceHttpInterceptor;
import com.ruoyi.framework.tracer.core.TraceLogProcessor;
import com.ruoyi.framework.tracer.core.aop.BizTraceAspect;
import com.ruoyi.framework.tracer.core.filter.TraceFilter;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.TracerProvider;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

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
     * 没有外接采集器时仍生成有效的链路编号，不分配本地导出队列。
     *
     * @return 随应用关闭的本地追踪提供器
     * @since 1.0.0
     */
    @Lazy
    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean({Tracer.class, TracerProvider.class, OpenTelemetry.class})
    public SdkTracerProvider localTracerProvider() {
        // 1.68 在没有 SpanProcessor 时直接返回空追踪器，不能生成本地链路编号。
        return SdkTracerProvider.builder().addSpanProcessor(new TraceLogProcessor()).build();
    }

    /**
     * 优先使用应用注入的 OpenTelemetry 或 Java Agent，未安装时使用本地提供器。
     *
     * @param telemetry 应用已有的遥测实现
     * @param providers 应用或本地追踪提供器
     * @return 交由 Spring 管理的 Tracer 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean
    public Tracer tracer(ObjectProvider<OpenTelemetry> telemetry, ObjectProvider<TracerProvider> providers) {
        OpenTelemetry configured = telemetry.getIfAvailable(GlobalOpenTelemetry::getOrNoop);
        TracerProvider provider = configured.getTracerProvider();
        if (provider == TracerProvider.noop()) {
            provider = providers.getIfAvailable(TracerProvider::noop);
        }
        return provider.get(applicationName);
    }

    /**
     * 为 Spring Boot 构建的 RestTemplate 注入 W3C 请求头。
     *
     * @param tracer 应用追踪器
     * @return 客户端定制器
     * @since 1.0.0
     */
    @Bean
    public RestTemplateCustomizer traceRestTemplateCustomizer(Tracer tracer) {
        return template -> template.getInterceptors().add(new TraceHttpInterceptor(tracer));
    }

    /**
     * 为 Spring Boot 构建的 RestClient 注入 W3C 请求头。
     *
     * @param tracer 应用追踪器
     * @return 客户端定制器
     * @since 1.0.0
     */
    @Bean
    public RestClientCustomizer traceRestClientCustomizer(Tracer tracer) {
        return builder -> builder.requestInterceptor(new TraceHttpInterceptor(tracer));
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
     * 在租户、权限与访问日志过滤器外建立请求链路。
     *
     * @param tracer 应用追踪器
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<TraceFilter> traceFilter(Tracer tracer) {
        FilterRegistrationBean<TraceFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TraceFilter(tracer));
        registrationBean.setOrder(WebFilterOrderEnum.TRACE_FILTER);
        return registrationBean;
    }

}
