package com.ruoyi.framework.security.config;

import com.ruoyi.framework.web.config.WebProperties;
import jakarta.annotation.Resource;
import org.springframework.core.Ordered;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * 自定义的 URL 的安全配置。
 * <p>
 * 目的：每个 Maven Module 可以自定义规则！
 *
 * @author HuWillis
 * @since 1.0.0
 */
public abstract class AuthorizeRequestsCustomizer
        implements Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>, Ordered {

    /**
     * 接口路径前缀和控制器匹配规则。
     *
     * @since 1.0.0
     */
    @Resource
    private WebProperties webProperties;

    /**
     * 构建后台接口。
     *
     * @param url 访问地址
     * @return 后台接口
     * @since 1.0.0
     */
    protected String buildAdminApi(String url) {
        return webProperties.getAdminApi().getPrefix() + url;
    }

    /**
     * 构建应用接口。
     *
     * @param url 访问地址
     * @return 应用接口
     * @since 1.0.0
     */
    protected String buildAppApi(String url) {
        return webProperties.getAppApi().getPrefix() + url;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public int getOrder() {
        return 0;
    }

}
