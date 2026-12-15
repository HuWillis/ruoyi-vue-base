package com.ruoyi.framework.web.core.filter;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.web.config.WebProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 过滤 /admin-api、/app-api 等 API 请求的过滤器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public abstract class ApiRequestFilter extends OncePerRequestFilter {

    /**
     * 接口路径前缀和控制器匹配规则。
     *
     * @since 1.0.0
     */
    protected final WebProperties webProperties;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 只过滤 API 请求的地址
        String apiUri = request.getRequestURI().substring(request.getContextPath().length());
        return !StrUtil.startWithAny(apiUri, webProperties.getAdminApi().getPrefix(), webProperties.getAppApi().getPrefix());
    }

}
