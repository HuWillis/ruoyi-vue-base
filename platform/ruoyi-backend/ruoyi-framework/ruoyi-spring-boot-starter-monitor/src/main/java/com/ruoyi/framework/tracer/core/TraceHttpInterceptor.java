package com.ruoyi.framework.tracer.core;

import com.ruoyi.common.util.monitor.TracerUtils;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 将当前调用作为远端请求的父节点。日志只含方法、状态和耗时，不输出完整 URL 或请求体。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Slf4j
public class TraceHttpInterceptor implements ClientHttpRequestInterceptor {

    /**
     * 外发 HTTP 请求使用的追踪器。
     *
     * @since 1.0.0
     */
    private final Tracer tracer;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        long start = System.nanoTime();
        String method = request.getMethod().name();
        try (Scope ignored = TracerUtils.startSpan(tracer, method, SpanKind.CLIENT, Context.current())) {
            W3CTraceContextPropagator.getInstance().inject(Context.current(), request.getHeaders(), HttpHeaders::set);
            ClientHttpResponse response = null;
            try {
                response = execution.execute(request, body);
                int status = response.getStatusCode().value();
                Span.current().setAttribute("http.response.status_code", (long) status);
                if (status >= 400) {
                    Span.current().setStatus(StatusCode.ERROR);
                }
                log.info("HTTP 出站 method={} status={} durationMs={}", method, status,
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
                return response;
            } catch (IOException | RuntimeException ex) {
                // 响应尚未交给调用方，读取状态失败时由拦截器释放连接。
                if (response != null) {
                    try {
                        response.close();
                    } catch (RuntimeException closeFailure) {
                        ex.addSuppressed(closeFailure);
                    }
                }
                Span.current().setStatus(StatusCode.ERROR);
                log.warn("HTTP 出站失败 method={} errorType={} durationMs={}", method, ex.getClass().getSimpleName(),
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
                throw ex;
            }
        }
    }
}
