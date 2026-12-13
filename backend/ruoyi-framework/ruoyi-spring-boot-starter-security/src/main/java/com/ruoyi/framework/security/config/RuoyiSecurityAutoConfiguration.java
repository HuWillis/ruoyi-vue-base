package com.ruoyi.framework.security.config;

import com.ruoyi.framework.security.spi.oauth2.OAuth2TokenCommonApi;
import com.ruoyi.framework.security.spi.permission.PermissionCommonApi;
import com.ruoyi.framework.security.core.context.TransmittableThreadLocalSecurityContextHolderStrategy;
import com.ruoyi.framework.security.core.filter.TokenAuthenticationFilter;
import com.ruoyi.framework.security.core.handler.AccessDeniedHandlerImpl;
import com.ruoyi.framework.security.core.handler.AuthenticationEntryPointImpl;
import com.ruoyi.framework.security.core.service.SecurityFrameworkService;
import com.ruoyi.framework.security.core.service.SecurityFrameworkServiceImpl;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.config.MethodInvokingFactoryBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

/**
 * Spring Security 自动配置类，主要用于相关组件的配置。
 * <p>
 * 注意，不能和 {@link RuoyiWebSecurityConfigurerAdapter} 用一个，原因是会导致初始化报错。
 * 参见 <a href="https://stackoverflow.com/questions/53847050/spring-boot-delegatebuilder-cannot-be-null-on-autowiring-authenticationmanager">Stack Overflow</a> 文档。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@AutoConfigureOrder(-1) // 目的：先于 Spring Security 自动配置，避免一键改包后，org.* 基础包无法生效
@EnableConfigurationProperties(SecurityProperties.class)
public class RuoyiSecurityAutoConfiguration {

    /**
     * 认证令牌读取位置及匿名访问规则。
     *
     * @since 1.0.0
     */
    @Resource
    private SecurityProperties securityProperties;

    /**
     * 认证失败处理类 Bean。
     *
     * @return 交由 Spring 管理的 AuthenticationEntryPoint 实例
     * @since 1.0.0
     */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new AuthenticationEntryPointImpl();
    }

    /**
     * 权限不够处理器 Bean。
     *
     * @return 交由 Spring 管理的 AccessDeniedHandler 实例
     * @since 1.0.0
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new AccessDeniedHandlerImpl();
    }

    /**
     * Spring Security 加密器。
     * <p>
     * 考虑到安全性，这里采用 BCryptPasswordEncoder 加密器
     *
     * @return 交由 Spring 管理的 PasswordEncoder 实例
     * @see <a href="http://stackabuse.com/password-encoding-with-spring-security/">Password Encoding with Spring Security</a>
     * @since 1.0.0
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(securityProperties.getPasswordEncoderLength());
    }

    /**
     * Token 认证过滤器 Bean。
     *
     * @param globalExceptionHandler 全局异常处理器
     * @param oauth2TokenApi OAuth2.0 Token跨模块接口
     * @return 交由 Spring 管理的 TokenAuthenticationFilter 实例
     * @since 1.0.0
     */
    @Bean
    public TokenAuthenticationFilter authenticationTokenFilter(GlobalExceptionHandler globalExceptionHandler,
                                                               OAuth2TokenCommonApi oauth2TokenApi) {
        return new TokenAuthenticationFilter(securityProperties, globalExceptionHandler, oauth2TokenApi);
    }

    /**
     * Token 过滤器由 Spring Security FilterChain 管理，禁止 Spring Boot 再注册为 Servlet 全局 Filter。
     *
     * @param filter 过滤条件
     * @return 交由 Spring 管理的 FilterRegistrationBean 实例
     * @see <a href="https://github.com/YunaiV/ruoyi-vue-pro/issues/1198">Issue #1198</a>
     * @since 1.0.0
     */
    @Bean
    public FilterRegistrationBean<TokenAuthenticationFilter> tokenAuthenticationFilterRegistration(
            TokenAuthenticationFilter filter) {
        FilterRegistrationBean<TokenAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    /**
     * 为权限表达式提供登录身份和权限判断能力。
     *
     * @param permissionApi 权限跨模块接口
     * @return 交由 Spring 管理的 SecurityFrameworkService 实例
     * @since 1.0.0
     */
    @Bean("ss") // 使用 Spring Security 的缩写，方便使用
    public SecurityFrameworkService securityFrameworkService(PermissionCommonApi permissionApi) {
        return new SecurityFrameworkServiceImpl(permissionApi);
    }

    /**
     * 声明调用 {@link SecurityContextHolder#setStrategyName(String)} 方法，。
     * <p>
     * 设置使用 {@link TransmittableThreadLocalSecurityContextHolderStrategy} 作为 Security 的上下文策略
     *
     * @return 交由 Spring 管理的 MethodInvokingFactoryBean 实例
     * @since 1.0.0
     */
    @Bean
    public MethodInvokingFactoryBean securityContextHolderMethodInvokingFactoryBean() {
        MethodInvokingFactoryBean methodInvokingFactoryBean = new MethodInvokingFactoryBean();
        methodInvokingFactoryBean.setTargetClass(SecurityContextHolder.class);
        methodInvokingFactoryBean.setTargetMethod("setStrategyName");
        methodInvokingFactoryBean.setArguments(TransmittableThreadLocalSecurityContextHolderStrategy.class.getName());
        return methodInvokingFactoryBean;
    }

}
