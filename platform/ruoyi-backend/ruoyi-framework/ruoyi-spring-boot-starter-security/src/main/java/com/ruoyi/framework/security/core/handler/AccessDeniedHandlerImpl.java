package com.ruoyi.framework.security.core.handler;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.web.core.util.ServletUtils;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;

/**
 * 访问一个需要认证的 URL 资源，已经认证（登录）但是没有权限的情况下，返回 {@link GlobalErrorCodeConstants#FORBIDDEN} 错误码。
 * <p>
 * 补充：Spring Security 通过 {@link ExceptionTranslationFilter#handleAccessDeniedException(HttpServletRequest, HttpServletResponse, FilterChain, AccessDeniedException)} 方法，调用当前类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@SuppressWarnings("JavadocReference")
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException, ServletException {
        // 打印 warn 的原因是，不定期合并 warn，看看有没恶意破坏
        log.warn("[commence][访问 URL({}) 时，用户({}) 权限不够]", request.getRequestURI(),
                SecurityFrameworkUtils.getLoginUserId(), e);
        // 直接返回的权限错误不会经过控制器的统一响应处理。
        CommonResult<?> result = CommonResult.error(FORBIDDEN);
        WebFrameworkUtils.setCommonResult(request, result);
        ServletUtils.writeJSON(response, result);
    }

}
