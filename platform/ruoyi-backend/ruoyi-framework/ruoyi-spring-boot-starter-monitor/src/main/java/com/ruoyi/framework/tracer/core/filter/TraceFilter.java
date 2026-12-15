package com.ruoyi.framework.tracer.core.filter;

import com.ruoyi.common.util.monitor.TracerUtils;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 复用已有的服务端节点，或从标准请求头继续链路，并向调用方回传追踪编号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class TraceFilter extends OncePerRequestFilter {

    /**
     * 请求入口使用的追踪器。
     *
     * @since 1.0.0
     */
    private final Tracer tracer;

    /**
     * Header 名 - 链路追踪编号。
     *
     * @since 1.0.0
     */
    private static final String HEADER_NAME_TRACE_ID = "trace-id";

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws IOException, ServletException {
        // Java Agent 已建立服务端节点时只绑定 MDC，避免重复创建、结束 Agent 的节点。
        try (Scope ignored = Span.current().getSpanContext().isValid()
                ? TracerUtils.makeCurrent(Context.current())
                : TracerUtils.startSpan(tracer, request.getMethod(), SpanKind.SERVER,
                        TracerUtils.extract(request::getHeader))) {
            response.setHeader(HEADER_NAME_TRACE_ID, TracerUtils.getTraceId());
            try {
                chain.doFilter(request, response);
            } catch (IOException | ServletException | RuntimeException ex) {
                Span.current().setStatus(StatusCode.ERROR);
                throw ex;
            } finally {
                Span.current().setAttribute("http.response.status_code", (long) response.getStatus());
                if (response.getStatus() >= 500) {
                    Span.current().setStatus(StatusCode.ERROR);
                }
            }
        }
    }

}
