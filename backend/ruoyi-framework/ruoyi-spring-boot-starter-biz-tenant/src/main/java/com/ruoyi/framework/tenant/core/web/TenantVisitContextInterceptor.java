package com.ruoyi.framework.tenant.core.web;

import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import org.springframework.web.method.HandlerMethod;
import cn.hutool.core.util.ObjUtil;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.service.SecurityFrameworkService;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 租户访问上下文拦截器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Slf4j
public class TenantVisitContextInterceptor implements HandlerInterceptor {

    /**
     * 权限。
     *
     * @since 1.0.0
     */
    private static final String PERMISSION = "system:tenant:visit";

    /**
     * 平台身份与目标租户有效性校验。
     *
     * @since 1.0.0
     */
    private final TenantCommonApi tenantApi;

    /**
     * 安全框架服务。
     *
     * @since 1.0.0
     */
    private final SecurityFrameworkService securityFrameworkService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        // 如果和当前租户编号一致，则直接跳过
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        Long visitTenantId = WebFrameworkUtils.getVisitTenantId(request);
        HandlerMethod method = handler instanceof HandlerMethod ? (HandlerMethod) handler : null;
        if (method != null && (method.hasMethodAnnotation(PlatformOnly.class)
                || method.getBeanType().isAnnotationPresent(PlatformOnly.class))) {
            if (loginUser == null || !tenantApi.isSystemTenant(loginUser.getTenantId())
                    || !ObjUtil.equal(loginUser.getTenantId(), TenantContextHolder.getTenantId())
                    || (visitTenantId != null && !visitTenantId.equals(loginUser.getTenantId()))) {
                throw exception0(GlobalErrorCodeConstants.FORBIDDEN.getCode(), "仅平台租户可管理此资源");
            }
        }
        if (visitTenantId == null) {
            return true;
        }
        if (ObjUtil.equal(visitTenantId, TenantContextHolder.getTenantId())) {
            return true;
        }
        // 必须是登录用户
        if (loginUser == null) {
            return true;
        }

        // 校验用户是否可切换租户
        if (visitTenantId <= 0 || !tenantApi.isSystemTenant(loginUser.getTenantId())
                || !securityFrameworkService.hasAnyPermissions(PERMISSION)) {
            throw exception0(GlobalErrorCodeConstants.FORBIDDEN.getCode(), "您无权切换租户");
        }

        // 【重点】切换租户编号
        tenantApi.validateTenant(visitTenantId);
        loginUser.setVisitTenantId(visitTenantId);
        TenantContextHolder.setTenantId(visitTenantId);
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        // 【重点】清理切换，换回原租户编号
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser != null && loginUser.getTenantId() != null) {
            loginUser.setVisitTenantId(null);
            TenantContextHolder.setTenantId(loginUser.getTenantId());
        }
    }

}
