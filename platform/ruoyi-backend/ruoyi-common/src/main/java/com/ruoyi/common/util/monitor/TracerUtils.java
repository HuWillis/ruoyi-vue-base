package com.ruoyi.common.util.monitor;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;

/**
 * 链路追踪工具类。
 * <p>
 * 各 Starter 通过该工具读取当前 OpenTelemetry 上下文中的追踪编号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TracerUtils {

    /**
     * 私有化构造方法。
     *
     * @since 1.0.0
     */
    private TracerUtils() {
    }

    /**
     * 获取当前链路的追踪编号。
     *
     * @return 当前有效上下文的 Trace ID，没有有效上下文时返回空字符串
     * @since 1.0.0
     */
    public static String getTraceId() {
        SpanContext context = Span.current().getSpanContext();
        return context.isValid() ? context.getTraceId() : "";
    }

}
