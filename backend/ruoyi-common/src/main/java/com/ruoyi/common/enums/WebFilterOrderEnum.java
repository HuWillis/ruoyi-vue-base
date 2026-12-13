package com.ruoyi.common.enums;

/**
 * Web 过滤器顺序的枚举类，保证过滤器按照符合我们的预期。
 * <p>
 *  考虑到每个 starter 都需要用到该工具类，所以放到 common 模块下的 enums 包下
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface WebFilterOrderEnum {

    /**
     * CORS过滤器的执行顺序。
     *
     * @since 1.0.0
     */
    int CORS_FILTER = Integer.MIN_VALUE;

    /**
     * TRACE过滤器的执行顺序。
     *
     * @since 1.0.0
     */
    int TRACE_FILTER = CORS_FILTER + 1;

    /**
     * 请求正文缓存过滤器的执行顺序。
     *
     * @since 1.0.0
     */
    int REQUEST_BODY_CACHE_FILTER = Integer.MIN_VALUE + 500;

    /**
     * 接口加密过滤器的执行顺序。
     *
     * @since 1.0.0
     */
    int API_ENCRYPT_FILTER = REQUEST_BODY_CACHE_FILTER + 1;

    // OrderedRequestContextFilter 默认为 -105，用于国际化上下文等等

    /**
     * 需要保证在 ApiAccessLogFilter 前面。
     *
     * @since 1.0.0
     */
    int TENANT_CONTEXT_FILTER = - 104;

    /**
     * 需要保证在 RequestBodyCacheFilter 后面。
     *
     * @since 1.0.0
     */
    int API_ACCESS_LOG_FILTER = -103;

    /**
     * 需要保证在 RequestBodyCacheFilter 后面。
     *
     * @since 1.0.0
     */
    int XSS_FILTER = -102;

    // Spring Security Filter 默认为 -100，可见 org.springframework.boot.autoconfigure.security.SecurityProperties 配置属性类

    /**
     * 需要保证在 Spring Security 过滤器后面。
     *
     * @since 1.0.0
     */
    int TENANT_SECURITY_FILTER = -99;

    /**
     * 需要保证在 Spring Security 过滤后面。
     *
     * @since 1.0.0
     */
    int FLOWABLE_FILTER = -98;

    /**
     * 示例过滤器的执行顺序。
     *
     * @since 1.0.0
     */
    int DEMO_FILTER = Integer.MAX_VALUE;

}
