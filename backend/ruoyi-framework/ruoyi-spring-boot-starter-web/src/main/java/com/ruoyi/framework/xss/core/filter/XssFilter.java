package com.ruoyi.framework.xss.core.filter;

import com.ruoyi.framework.xss.config.XssProperties;
import com.ruoyi.framework.xss.core.clean.XssCleaner;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.util.PathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Xss 过滤器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
public class XssFilter extends OncePerRequestFilter {

    /**
     * 属性。
     *
     * @since 1.0.0
     */
    private final XssProperties properties;
    /**
     * 路径匹配器。
     *
     * @since 1.0.0
     */
    private final PathMatcher pathMatcher;

    /**
     * 过滤不安全HTML内容的清理器。
     *
     * @since 1.0.0
     */
    private final XssCleaner xssCleaner;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws IOException, ServletException {
        filterChain.doFilter(new XssRequestWrapper(request, xssCleaner), response);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        // 如果关闭，则不过滤
        if (!properties.isEnable()) {
            return true;
        }

        // 如果匹配到无需过滤，则不过滤
        String uri = request.getRequestURI();
        return properties.getExcludeUrls().stream().anyMatch(excludeUrl -> pathMatcher.match(excludeUrl, uri));
    }

}
