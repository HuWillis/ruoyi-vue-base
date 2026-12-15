package com.ruoyi.framework.tenant.core.security;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.service.TenantFrameworkService;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.core.filter.ApiRequestFilter;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import com.ruoyi.framework.web.core.util.ServletUtils;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.util.Objects;
import java.util.Set;

/**
 * 多租户 Security Web 过滤器。
 * <p>
 * 1. 如果是登陆的用户，校验是否有权限访问该租户，避免越权问题。
 * 2. 如果请求未带租户的编号，检查是否是忽略的 URL，否则也不允许访问。
 * 3. 校验租户是合法，例如说被禁用、到期
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class TenantSecurityWebFilter extends ApiRequestFilter {

    /**
     * 租户隔离和忽略路径配置。
     *
     * @since 1.0.0
     */
    private final TenantProperties tenantProperties;

    /**
     * 允许忽略租户的 URL 列表。
     * <p>
     * 目的：解决 <a href="https://gitee.com/zhijiantianya/yudao-cloud/issues/ICUQL9">修改配置会导致 @TenantIgnore Controller 接口过滤失效</a>
     *
     * @since 1.0.0
     */
    private final Set<String> ignoreUrls;

    /**
     * 路径匹配器。
     *
     * @since 1.0.0
     */
    private final AntPathMatcher pathMatcher;

    /**
     * 全局异常处理器。
     *
     * @since 1.0.0
     */
    private final GlobalExceptionHandler globalExceptionHandler;
    /**
     * 租户框架服务。
     *
     * @since 1.0.0
     */
    private final TenantFrameworkService tenantFrameworkService;

    /**
     * 创建 TenantSecurityWebFilter 实例并初始化Web配置属性、租户配置属性。
     *
     * @param webProperties Web配置属性
     * @param tenantProperties 多租户配置
     * @param ignoreUrls 参与处理的元素集合
     * @param globalExceptionHandler 全局异常处理器
     * @param tenantFrameworkService 租户框架服务
     * @since 1.0.0
     */
    public TenantSecurityWebFilter(WebProperties webProperties,
                                   TenantProperties tenantProperties,
                                   Set<String> ignoreUrls,
                                   GlobalExceptionHandler globalExceptionHandler,
                                   TenantFrameworkService tenantFrameworkService) {
        super(webProperties);
        this.tenantProperties = tenantProperties;
        this.ignoreUrls = ignoreUrls;
        this.pathMatcher = new AntPathMatcher();
        this.globalExceptionHandler = globalExceptionHandler;
        this.tenantFrameworkService = tenantFrameworkService;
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
        Long tenantId = TenantContextHolder.getTenantId();
        // 1. 登陆的用户，校验是否有权限访问该租户，避免越权问题。
        LoginUser user = SecurityFrameworkUtils.getLoginUser();
        if (user != null) {
            // 如果获取不到租户编号，则尝试使用登陆用户的租户编号
            if (tenantId == null) {
                tenantId = user.getTenantId();
                TenantContextHolder.setTenantId(tenantId);
            // 如果传递了租户编号，则进行比对租户编号，避免越权问题
            } else if (!Objects.equals(user.getTenantId(), TenantContextHolder.getTenantId())) {
                log.error("[doFilterInternal][租户({}) User({}/{}) 越权访问租户({}) URL({}/{})]",
                        user.getTenantId(), user.getId(), user.getUserType(),
                        TenantContextHolder.getTenantId(), request.getRequestURI(), request.getMethod());
                writeTenantError(request, response,
                        CommonResult.error(GlobalErrorCodeConstants.FORBIDDEN.getCode(), "您无权访问该租户的数据"));
                return;
            }
        }

        // 如果非允许忽略租户的 URL，则校验租户是否合法
        if (!isIgnoreUrl(request)) {
            // 2. 如果请求未带租户的编号，不允许访问。
            if (tenantId == null) {
                log.error("[doFilterInternal][URL({}/{}) 未传递租户编号]", request.getRequestURI(), request.getMethod());
                writeTenantError(request, response,
                        CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "请求的租户标识未传递，请进行排查"));
                return;
            }
            // 3. 校验租户是合法，例如说被禁用、到期
            try {
                tenantFrameworkService.validTenant(tenantId);
            } catch (Throwable ex) {
                CommonResult<?> result = globalExceptionHandler.allExceptionHandler(request, ex);
                writeTenantError(request, response, result);
                return;
            }
        } else { // 如果是允许忽略租户的 URL，若未传递租户编号，则默认忽略租户编号，避免报错
            if (tenantId == null) {
                TenantContextHolder.setIgnore(true);
            }
        }

        // 继续过滤
        chain.doFilter(request, response);
    }

    /**
     * 租户校验失败时不会进入 MVC 响应处理器，将同一份错误结果交给访问日志和客户端。
     *
     * @param request 供访问日志读取结果的请求
     * @param response 当前 HTTP 响应
     * @param result 租户校验的错误码和拒绝原因
     * @since 1.0.0
     */
    private void writeTenantError(HttpServletRequest request, HttpServletResponse response, CommonResult<?> result) {
        WebFrameworkUtils.setCommonResult(request, result);
        ServletUtils.writeJSON(response, result);
    }

    /**
     * 判断当前地址是否免于租户检查。
     *
     * @param request 当前 HTTP 请求
     * @return 当前地址免于租户检查时为 true，否则为 false
     * @since 1.0.0
     */
    private boolean isIgnoreUrl(HttpServletRequest request) {
        String apiUri = request.getRequestURI().substring(request.getContextPath().length());
        // 快速匹配，保证性能
        if (CollUtil.contains(tenantProperties.getIgnoreUrls(), apiUri)
            || CollUtil.contains(ignoreUrls, apiUri)) {
            return true;
        }
        // 逐个 Ant 路径匹配
        for (String url : tenantProperties.getIgnoreUrls()) {
            if (pathMatcher.match(url, apiUri)) {
                return true;
            }
        }
        for (String url : ignoreUrls) {
            if (pathMatcher.match(url, apiUri)) {
                return true;
            }
        }
        return false;
    }

}
