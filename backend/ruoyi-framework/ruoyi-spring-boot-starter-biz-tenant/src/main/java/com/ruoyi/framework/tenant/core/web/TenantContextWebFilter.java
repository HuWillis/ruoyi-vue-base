package com.ruoyi.framework.tenant.core.web;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 多租户 Context Web 过滤器。
 * <p>
 * 按部署方式选择固定身份或请求中的租户编号，添加到 {@link TenantContextHolder} 中，这样后续的 DB 等操作，可以获得到租户编号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TenantContextWebFilter extends OncePerRequestFilter {

    /**
     * 单租户启动时已核验的身份。多租户模式下为 null。
     *
     * @since 1.0.0
     */
    private final Long singleTenantId;

    /**
     * 使用请求声明的租户身份。
     *
     * @since 1.0.0
     */
    public TenantContextWebFilter() {
        this(null);
    }

    /**
     * 单租户模式在服务端固定身份，忽略客户端的租户参数。
     *
     * @param singleTenantId 唯一系统租户编号，多租户模式传 null
     * @since 1.0.0
     */
    public TenantContextWebFilter(Long singleTenantId) {
        this.singleTenantId = singleTenantId;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {
        Long tenantId = singleTenantId != null ? singleTenantId : WebFrameworkUtils.getTenantId(request);
        if (tenantId != null) {
            TenantContextHolder.setTenantId(tenantId);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            // 清理
            TenantContextHolder.clear();
        }
    }

}
