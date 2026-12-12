package com.ruoyi.framework.tracer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * BizTracer配置类，绑定配置前缀 {@code ruoyi.tracer}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties("ruoyi.tracer")
@Data
public class TracerProperties {
}
