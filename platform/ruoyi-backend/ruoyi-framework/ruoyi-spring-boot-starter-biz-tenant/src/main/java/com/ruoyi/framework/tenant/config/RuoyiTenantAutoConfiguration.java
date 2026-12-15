package com.ruoyi.framework.tenant.config;

import com.ruoyi.framework.tenant.core.db.TenantWriteInterceptor;
import org.springframework.context.annotation.Lazy;
import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.common.enums.WebFilterOrderEnum;
import com.ruoyi.framework.mybatis.core.util.MyBatisUtils;
import com.ruoyi.framework.redis.config.RuoyiCacheProperties;
import com.ruoyi.framework.security.core.service.SecurityFrameworkService;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.framework.tenant.core.aop.TenantIgnoreAspect;
import com.ruoyi.framework.tenant.core.db.TenantDatabaseInterceptor;
import com.ruoyi.framework.tenant.core.job.TenantJobAspect;
import com.ruoyi.framework.tenant.core.mq.rabbitmq.TenantRabbitMQInitializer;
import com.ruoyi.framework.tenant.core.mq.redis.TenantRedisMessageInterceptor;
import com.ruoyi.framework.tenant.core.mq.rocketmq.TenantRocketMQInitializer;
import com.ruoyi.framework.tenant.core.redis.TenantRedisCacheManager;
import com.ruoyi.framework.tenant.core.security.TenantSecurityWebFilter;
import com.ruoyi.framework.tenant.core.service.TenantFrameworkService;
import com.ruoyi.framework.tenant.core.service.TenantFrameworkServiceImpl;
import com.ruoyi.framework.tenant.core.web.TenantContextWebFilter;
import com.ruoyi.framework.tenant.core.web.TenantVisitContextInterceptor;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.pattern.PathPattern;

import java.util.*;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;

/**
 * 多租户模式支持选择和代访，单租户模式固定身份。两种模式均需隔离平台基线、历史隔离区及缓存。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(TenantProperties.class)
public class RuoyiTenantAutoConfiguration {

    /**
     * Spring应用上下文。
     *
     * @since 1.0.0
     */
    @Resource
    private ApplicationContext applicationContext;

    /**
     * 向租户框架提供租户查询与可用性校验接口。
     *
     * @param tenantApi 多租户的跨模块接口
     * @return 交由 Spring 管理的 TenantFrameworkService 实例
     * @since 1.0.0
     */
    @Bean
    public TenantFrameworkService tenantFrameworkService(TenantCommonApi tenantApi) {
        return new TenantFrameworkServiceImpl(tenantApi);
    }

    // ========== AOP ==========

    /**
     * 在标记为忽略租户的调用期间切换租户过滤状态。
     *
     * @return 交由 Spring 管理的 TenantIgnoreAspect 实例
     * @since 1.0.0
     */
    @Bean
    public TenantIgnoreAspect tenantIgnoreAspect() {
        return new TenantIgnoreAspect();
    }

    // ========== DB ==========

    /**
     * 为需要隔离的SQL语句追加租户条件。
     *
     * @param properties 多租户配置
     * @param interceptor 拦截器
     * @return 交由 Spring 管理的 TenantLineInnerInterceptor 实例
     * @since 1.0.0
     */
    @Bean
    @Lazy(false) // 必须在首条应用 SQL 之前注册，即使应用启用了全局懒加载。
    public TenantLineInnerInterceptor tenantLineInnerInterceptor(TenantProperties properties,
                                                                 MybatisPlusInterceptor interceptor) {
        TenantLineInnerInterceptor inner = new TenantWriteInterceptor(new TenantDatabaseInterceptor(properties));
        // 添加到 interceptor 中
        // 需要加在首个，主要是为了在分页插件前面。这个是 MyBatis Plus 的规定
        MyBatisUtils.addInterceptor(interceptor, inner, 0);
        return inner;
    }

    // ========== WEB ==========

    /**
     * 在请求入口建立线程上下文。单租户启动时只解析一次身份，不接受请求切换。
     *
     * @param properties 租户模式配置
     * @param tenantApi 系统租户核验接口
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<TenantContextWebFilter> tenantContextWebFilter(TenantProperties properties,
                                                                                   TenantCommonApi tenantApi) {
        FilterRegistrationBean<TenantContextWebFilter> registrationBean = new FilterRegistrationBean<>();
        Long singleId = properties.getEnable() ? null : tenantApi.requireSingleTenantId();
        registrationBean.setFilter(new TenantContextWebFilter(singleId));
        registrationBean.setOrder(WebFilterOrderEnum.TENANT_CONTEXT_FILTER);
        return registrationBean;
    }

    /**
     * 在控制器执行期间切换被访问租户的上下文。
     *
     * @param tenantApi 平台与租户校验接口
     * @param securityFrameworkService 安全框架服务
     * @return 交由 Spring 管理的 TenantVisitContextInterceptor 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnProperty(prefix = "ruoyi.tenant", value = "enable", matchIfMissing = true)
    public TenantVisitContextInterceptor tenantVisitContextInterceptor(TenantCommonApi tenantApi,
                                                                       SecurityFrameworkService securityFrameworkService) {
        return new TenantVisitContextInterceptor(tenantApi, securityFrameworkService);
    }

    /**
     * 将跨租户访问拦截器加入MVC请求链。
     *
     * @param tenantProperties 多租户配置
     * @param tenantVisitContextInterceptor 租户访问上下文拦截器
     * @return 交由 Spring 管理的 WebMvcConfigurer 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnProperty(prefix = "ruoyi.tenant", value = "enable", matchIfMissing = true)
    public WebMvcConfigurer tenantWebMvcConfigurer(TenantProperties tenantProperties,
                                                   TenantVisitContextInterceptor tenantVisitContextInterceptor) {
        return new WebMvcConfigurer() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public void addInterceptors(@NonNull InterceptorRegistry registry) {
                registry.addInterceptor(tenantVisitContextInterceptor)
                        .excludePathPatterns(tenantProperties.getIgnoreVisitUrls().toArray(new String[0]));
            }
        };
    }

    // ========== Security ==========

    /**
     * 核对请求租户与登录身份，校验目标租户是否可用。
     *
     * @param tenantProperties 多租户配置
     * @param webProperties Web配置属性
     * @param globalExceptionHandler 全局异常处理器
     * @param tenantFrameworkService 租户框架服务
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<TenantSecurityWebFilter> tenantSecurityWebFilter(TenantProperties tenantProperties,
                                                                                   WebProperties webProperties,
                                                                                   GlobalExceptionHandler globalExceptionHandler,
                                                                                   TenantFrameworkService tenantFrameworkService) {
        FilterRegistrationBean<TenantSecurityWebFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TenantSecurityWebFilter(webProperties, tenantProperties, getTenantIgnoreUrls(),
                globalExceptionHandler, tenantFrameworkService));
        registrationBean.setOrder(WebFilterOrderEnum.TENANT_SECURITY_FILTER);
        return registrationBean;
    }

    /**
     * 如果 Controller 接口上，有 {@link TenantIgnore} 注解，则添加到忽略租户的 URL 集合中。
     *
     * @return 忽略租户的 URL 集合
     * @since 1.0.0
     */
    private Set<String> getTenantIgnoreUrls() {
        Set<String> ignoreUrls = new HashSet<>();
        // 获得接口对应的 HandlerMethod 集合
        RequestMappingHandlerMapping requestMappingHandlerMapping = (RequestMappingHandlerMapping)
                applicationContext.getBean("requestMappingHandlerMapping");
        Map<RequestMappingInfo, HandlerMethod> handlerMethodMap = requestMappingHandlerMapping.getHandlerMethods();
        // 获得有 @TenantIgnore 注解的接口
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethodMap.entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            if (!handlerMethod.hasMethodAnnotation(TenantIgnore.class) // 方法级
                && !handlerMethod.getBeanType().isAnnotationPresent(TenantIgnore.class)) { // 接口级
                continue;
            }
            // 添加到忽略的 URL 中
            if (entry.getKey().getPatternsCondition() != null) {
                ignoreUrls.addAll(entry.getKey().getPatternsCondition().getPatterns());
            }
            if (entry.getKey().getPathPatternsCondition() != null) {
                ignoreUrls.addAll(
                        convertList(entry.getKey().getPathPatternsCondition().getPatterns(), PathPattern::getPatternString));
            }
        }
        return ignoreUrls;
    }

    // ========== MQ ==========

    /**
     * 装配租户RedisMQ组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "com.ruoyi.framework.mq.redis.core.interceptor.RedisMessageInterceptor")
    public static class TenantRedisMQConfiguration {

        /**
         * 在Redis消息发送和消费时传递租户标识。
         *
         * @return 交由 Spring 管理的 TenantRedisMessageInterceptor 实例
         * @since 1.0.0
         */
        @Bean
        public TenantRedisMessageInterceptor tenantRedisMessageInterceptor() {
            return new TenantRedisMessageInterceptor();
        }

    }

    /**
     * 装配租户RabbitMQ组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.amqp.rabbit.core.RabbitTemplate")
    public static class TenantRabbitMQConfiguration {

        /**
         * 为RabbitMQ消息收发配置租户上下文传递。
         *
         * @return 交由 Spring 管理的 TenantRabbitMQInitializer 实例
         * @since 1.0.0
         */
        @Bean
        public TenantRabbitMQInitializer tenantRabbitMQInitializer() {
            return new TenantRabbitMQInitializer();
        }

    }

    /**
     * 装配租户RocketMQ组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.apache.rocketmq.spring.core.RocketMQTemplate")
    public static class TenantRocketMQConfiguration {

        /**
         * 为RocketMQ消息收发配置租户上下文传递。
         *
         * @return 交由 Spring 管理的 TenantRocketMQInitializer 实例
         * @since 1.0.0
         */
        @Bean
        public TenantRocketMQInitializer tenantRocketMQInitializer() {
            return new TenantRocketMQInitializer();
        }

    }

    // ========== Redis ==========

    /**
     * 按租户区分缓存键并保留配置为共享的缓存。
     *
     * @param redisTemplate Redis操作模板
     * @param redisCacheConfiguration Redis缓存配置
     * @param ruoyiCacheProperties Cache 配置项
     * @param tenantProperties 多租户配置
     * @return 交由 Spring 管理的 RedisCacheManager 实例
     * @since 1.0.0
     */
    @Bean
    @Primary // 引入租户时，tenantRedisCacheManager 为主 Bean
    public RedisCacheManager tenantRedisCacheManager(RedisTemplate<String, Object> redisTemplate,
                                                     RedisCacheConfiguration redisCacheConfiguration,
                                                     RuoyiCacheProperties ruoyiCacheProperties,
                                                     TenantProperties tenantProperties) {
        // 创建 RedisCacheWriter 对象
        RedisConnectionFactory connectionFactory = Objects.requireNonNull(redisTemplate.getConnectionFactory());
        RedisCacheWriter cacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory,
                BatchStrategies.scan(ruoyiCacheProperties.getRedisScanBatchSize()));
        // 创建 TenantRedisCacheManager 对象
        TenantRedisCacheManager cacheManager = new TenantRedisCacheManager(cacheWriter, redisCacheConfiguration,
                tenantProperties.getIgnoreCaches());
        // 开启事务感知：@Transactional 方法内的 @CacheEvict / @CachePut 自动延迟到 afterCommit，
        //             避免事务未提交就清缓存被并发读穿写脏值；无事务时立即生效，行为不变
        cacheManager.setTransactionAware(true);
        return cacheManager;
    }

    // ========== Job ==========

    /**
     * 装配租户定时任务组件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "com.ruoyi.framework.quartz.core.handler.JobHandler")
    public static class TenantJobConfiguration {

        /**
         * 在租户任务执行期间切换租户上下文。
         *
         * @param tenantFrameworkService 租户框架服务
         * @return 交由 Spring 管理的 TenantJobAspect 实例
         * @since 1.0.0
         */
        @Bean
        public TenantJobAspect tenantJobAspect(TenantFrameworkService tenantFrameworkService) {
            return new TenantJobAspect(tenantFrameworkService);
        }

    }

}
