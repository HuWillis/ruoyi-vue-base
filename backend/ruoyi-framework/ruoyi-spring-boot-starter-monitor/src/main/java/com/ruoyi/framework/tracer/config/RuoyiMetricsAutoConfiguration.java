package com.ruoyi.framework.tracer.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Metrics 配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnClass({MeterRegistryCustomizer.class})
@ConditionalOnProperty(prefix = "ruoyi.metrics", value = "enable", matchIfMissing = true) // 允许使用 ruoyi.metrics.enable=false 禁用 Metrics
public class RuoyiMetricsAutoConfiguration {

    /**
     * 为监控指标添加应用公共标签。
     *
     * @param applicationName 应用名
     * @return 交由 Spring 管理的 MeterRegistryCustomizer 实例
     * @since 1.0.0
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags(
            @Value("${spring.application.name}") String applicationName) {
        return registry -> registry.config().commonTags("application", applicationName);
    }

}
