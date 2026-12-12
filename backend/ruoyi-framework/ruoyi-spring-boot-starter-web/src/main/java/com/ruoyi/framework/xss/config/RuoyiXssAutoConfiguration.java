package com.ruoyi.framework.xss.config;

import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.xss.core.clean.JsoupXssCleaner;
import com.ruoyi.framework.xss.core.clean.XssCleaner;
import com.ruoyi.framework.xss.core.filter.XssFilter;
import com.ruoyi.framework.xss.core.json.XssStringJsonDeserializer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.util.PathMatcher;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static com.ruoyi.framework.web.config.RuoyiWebAutoConfiguration.createFilterBean;

/**
 * 配置请求内容的 XSS 过滤处理。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(XssProperties.class)
@ConditionalOnProperty(prefix = "ruoyi.xss", name = "enable", havingValue = "true", matchIfMissing = true) // 设置为 false 时，禁用
public class RuoyiXssAutoConfiguration implements WebMvcConfigurer {

    /**
     * Xss 清理者。
     *
     * @return XssCleaner
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean(XssCleaner.class)
    public XssCleaner xssCleaner() {
        return new JsoupXssCleaner();
    }

    /**
     * 注册 Jackson 的序列化器，用于处理 json 类型参数的 xss 过滤。
     *
     * @param properties Xss 配置属性
     * @param pathMatcher 路径匹配器
     * @param xssCleaner 对 html 文本中的有 Xss 风险的数据进行清理
     * @return Jackson2ObjectMapperBuilderCustomizer
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean(name = "xssJacksonCustomizer")
    @ConditionalOnProperty(value = "ruoyi.xss.enable", havingValue = "true")
    public Jackson2ObjectMapperBuilderCustomizer xssJacksonCustomizer(XssProperties properties,
                                                                      PathMatcher pathMatcher,
                                                                      XssCleaner xssCleaner) {
        // 在反序列化时进行 xss 过滤，可以替换使用 XssStringJsonSerializer，在序列化时进行处理
        return builder ->
                builder.deserializerByType(String.class, new XssStringJsonDeserializer(properties, pathMatcher, xssCleaner));
    }

    /**
     * 创建 XssFilter Bean，解决 Xss 安全问题。
     *
     * @param properties Xss 配置属性
     * @param pathMatcher 路径匹配器
     * @param xssCleaner 对 html 文本中的有 Xss 风险的数据进行清理
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnBean(XssCleaner.class)
    public FilterRegistrationBean<XssFilter> xssFilter(XssProperties properties, PathMatcher pathMatcher, XssCleaner xssCleaner) {
        return createFilterBean(new XssFilter(properties, pathMatcher, xssCleaner), WebFilterOrderEnum.XSS_FILTER);
    }

}
