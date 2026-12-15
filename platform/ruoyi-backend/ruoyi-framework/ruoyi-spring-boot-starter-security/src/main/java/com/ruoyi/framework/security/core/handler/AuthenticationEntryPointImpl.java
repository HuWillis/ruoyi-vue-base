package com.ruoyi.framework.security.core.handler;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.web.core.util.ServletUtils;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;

/**
 * 访问一个需要认证的 URL 资源，但是此时自己尚未认证（登录）的情况下，返回 {@link GlobalErrorCodeConstants#UNAUTHORIZED} 错误码，从而使前端重定向到登录页。
 * <p>
 * 补充：Spring Security 通过 {@link ExceptionTranslationFilter#sendStartAuthentication(HttpServletRequest, HttpServletResponse, FilterChain, AuthenticationException)} 方法，调用当前类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@SuppressWarnings("JavadocReference") // 忽略文档引用报错
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) {
        log.debug("[commence][访问 URL({}) 时，没有登录]", request.getRequestURI(), e);
        // 未进入控制器，访问日志需要从请求中读取同一份拒绝结果。
        CommonResult<?> result = CommonResult.error(UNAUTHORIZED);
        WebFrameworkUtils.setCommonResult(request, result);
        ServletUtils.writeJSON(response, result);
    }

}
