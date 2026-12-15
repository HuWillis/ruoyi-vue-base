package com.ruoyi.framework.web.config;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.apilog.spi.ApiErrorLogCommonApi;
import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.web.core.filter.CacheRequestBodyFilter;
import com.ruoyi.framework.web.core.filter.DemoFilter;
import com.ruoyi.framework.web.core.handler.GlobalExceptionContentTypeResolver;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import com.ruoyi.framework.web.core.handler.GlobalResponseBodyHandler;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import com.google.common.collect.Maps;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.web.client.RestTemplateAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcRegistrations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 配置接口路径前缀、全局异常处理和请求过滤器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(WebProperties.class)
public class RuoyiWebAutoConfiguration {

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * 为MVC请求映射注册工程扩展。
     *
     * @param webProperties Web配置属性
     * @return 交由 Spring 管理的 WebMvcRegistrations 实例
     * @since 1.0.0
     */
    @Bean
    public WebMvcRegistrations webMvcRegistrations(WebProperties webProperties) {
        return new WebMvcRegistrations() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public RequestMappingHandlerMapping getRequestMappingHandlerMapping() {
                RequestMappingHandlerMapping mapping = new RequestMappingHandlerMapping();
                // 实例化时就带上前缀
                mapping.setPathPrefixes(buildPathPrefixes(webProperties));
                return mapping;
            }

            /**
             * 构建 prefix → 匹配条件的映射。
             *
             * @param webProperties Web配置属性
             * @return 匹配记录的键值映射
             * @since 1.0.0
             */
            private Map<String, Predicate<Class<?>>> buildPathPrefixes(WebProperties webProperties) {
                AntPathMatcher antPathMatcher = new AntPathMatcher(".");
                Map<String, Predicate<Class<?>>> pathPrefixes = Maps.newLinkedHashMapWithExpectedSize(2);
                putPathPrefix(pathPrefixes, webProperties.getAdminApi(), antPathMatcher);
                putPathPrefix(pathPrefixes, webProperties.getAppApi(), antPathMatcher);
                return pathPrefixes;
            }

            /**
             * 设置 API 前缀，仅仅匹配 controller 包下的。
             *
             * @param pathPrefixes 按键组织的映射数据
             * @param api 接口
             * @param matcher 匹配器
             * @since 1.0.0
             */
            private void putPathPrefix(Map<String, Predicate<Class<?>>> pathPrefixes, WebProperties.Api api, AntPathMatcher matcher) {
                if (api == null || StrUtil.isEmpty(api.getPrefix())) {
                    return;
                }
                pathPrefixes.put(api.getPrefix(), // api 前缀
                        clazz -> clazz.isAnnotationPresent(RestController.class)
                                && matcher.match(api.getController(), clazz.getPackage().getName()));
            }

        };
    }

    /**
     * 统一将请求处理异常转换为接口错误响应。
     *
     * @param apiErrorLogApi API 错误日志的跨模块接口
     * @return 交由 Spring 管理的 GlobalExceptionHandler 实例
     * @since 1.0.0
     */
    @Bean
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public GlobalExceptionHandler globalExceptionHandler(ApiErrorLogCommonApi apiErrorLogApi) {
        return new GlobalExceptionHandler(applicationName, apiErrorLogApi);
    }

    /**
     * 将全局异常处理器接入MVC异常处理链。
     *
     * @return 交由 Spring 管理的 WebMvcConfigurer 实例
     * @since 1.0.0
     */
    @Bean
    public WebMvcConfigurer globalExceptionWebMvcConfigurer() {
        return new WebMvcConfigurer() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public void extendHandlerExceptionResolvers(@NonNull List<HandlerExceptionResolver> resolvers) {
                // 放在最前面，保证在 GlobalExceptionHandler 处理异常前，预设 JSON 的 Content-Type
                resolvers.add(0, new GlobalExceptionContentTypeResolver());
            }

        };
    }

    /**
     * 对控制器返回的统一响应执行后置处理。
     *
     * @return 交由 Spring 管理的 GlobalResponseBodyHandler 实例
     * @since 1.0.0
     */
    @Bean
    public GlobalResponseBodyHandler globalResponseBodyHandler() {
        return new GlobalResponseBodyHandler();
    }

    /**
     * 绑定请求地址前缀与终端识别规则。
     *
     * @param webProperties Web配置属性
     * @return 交由 Spring 管理的 WebFrameworkUtils 实例
     * @since 1.0.0
     */
    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public WebFrameworkUtils webFrameworkUtils(WebProperties webProperties) {
        // 由于 WebFrameworkUtils 需要使用到 webProperties 属性，所以注册为一个 Bean
        return new WebFrameworkUtils(webProperties);
    }

    // ========== Filter 相关 ==========

    /**
     * 创建 CorsFilter Bean，解决跨域问题。
     *
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    @Order(value = WebFilterOrderEnum.CORS_FILTER) // 特殊：修复因执行顺序影响到跨域配置不生效问题
    public FilterRegistrationBean<CorsFilter> corsFilterBean() {
        // 创建 CorsConfiguration 对象
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*"); // 设置访问源地址
        config.addAllowedHeader("*"); // 设置访问源请求头
        config.addAllowedMethod("*"); // 设置访问源请求方法
        config.addExposedHeader("trace-id"); // 允许跨域客户端读取本次请求的排查编号
        // 创建 UrlBasedCorsConfigurationSource 对象
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // 对接口配置跨域设置
        return createFilterBean(new CorsFilter(source), WebFilterOrderEnum.CORS_FILTER);
    }

    /**
     * 创建 RequestBodyCacheFilter Bean，可重复读取请求内容。
     *
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<CacheRequestBodyFilter> requestBodyCacheFilter() {
        return createFilterBean(new CacheRequestBodyFilter(), WebFilterOrderEnum.REQUEST_BODY_CACHE_FILTER);
    }

    /**
     * 创建 DemoFilter Bean，演示模式。
     *
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnProperty(value = "ruoyi.demo", havingValue = "true")
    public FilterRegistrationBean<DemoFilter> demoFilter() {
        return createFilterBean(new DemoFilter(), WebFilterOrderEnum.DEMO_FILTER);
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
    public static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }

    /**
     * 创建 RestTemplate 实例。
     *
     * @param restTemplateBuilder {@link RestTemplateAutoConfiguration#restTemplateBuilder}
     * @return 交由 Spring 管理的 RestTemplate 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
        return restTemplateBuilder.build();
    }

}
