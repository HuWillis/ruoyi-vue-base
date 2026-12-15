package com.ruoyi.framework.apilog.core.interceptor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.spring.SpringUtils;
import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.framework.apilog.core.filter.ApiAccessLogFilter;
import com.ruoyi.framework.web.core.util.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.StopWatch;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * API 访问日志 Interceptor。
 * <p>
 * 目的：在非 prod 环境时，打印 request 和 response 两条日志到日志文件（控制台）中。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class ApiAccessLogInterceptor implements HandlerInterceptor {

    /**
     * 请求中保存目标处理方法的属性名。
     *
     * @since 1.0.0
     */
    public static final String ATTRIBUTE_HANDLER_METHOD = "HANDLER_METHOD";

    /**
     * 请求中保存耗时计时器的属性名。
     *
     * @since 1.0.0
     */
    private static final String ATTRIBUTE_STOP_WATCH = "ApiAccessLogInterceptor.StopWatch";

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @Nullable Object handler) {
        // 记录 HandlerMethod，提供给 ApiAccessLogFilter 使用
        HandlerMethod handlerMethod = handler instanceof HandlerMethod ? (HandlerMethod) handler : null;
        if (handlerMethod != null) {
            request.setAttribute(ATTRIBUTE_HANDLER_METHOD, handlerMethod);
        }

        // 打印 request 日志
        if (!SpringUtils.isProd()) {
            Map<String, String> queryString = ServletUtils.getParamMap(request);
            String requestBody = ServletUtils.getBody(request);
            if (CollUtil.isEmpty(queryString) && StrUtil.isEmpty(requestBody)) {
                log.info("[preHandle][开始请求 URL({}) 无参数]", request.getRequestURI());
            } else {
                // 与访问日志入库使用相同的脱敏规则，避免密码、令牌、注解声明的凭据打印到日志文件
                ApiAccessLog accessLogAnnotation = ApiAccessLogFilter.getApiAccessLogAnnotation(handlerMethod);
                String[] sanitizeKeys = accessLogAnnotation != null ? accessLogAnnotation.sanitizeKeys() : null;
                log.info("[preHandle][开始请求 URL({}) 参数({})]", request.getRequestURI(), StrUtil.isNotBlank(requestBody)
                        ? ApiAccessLogFilter.sanitizeJson(requestBody, sanitizeKeys)
                        : ApiAccessLogFilter.sanitizeMap(queryString, sanitizeKeys));
            }
            // 计时
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            request.setAttribute(ATTRIBUTE_STOP_WATCH, stopWatch);
        }
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response, @Nullable Object handler, @Nullable Exception ex) {
        // 打印 response 日志
        if (!SpringUtils.isProd()) {
            StopWatch stopWatch = (StopWatch) request.getAttribute(ATTRIBUTE_STOP_WATCH);
            stopWatch.stop();
            log.info("[afterCompletion][完成请求 URL({}) 耗时({} ms)]",
                    request.getRequestURI(), stopWatch.getTotalTimeMillis());
        }
    }

}
