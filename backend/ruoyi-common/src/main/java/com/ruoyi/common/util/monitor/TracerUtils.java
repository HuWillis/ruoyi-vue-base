package com.ruoyi.common.util.monitor;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;

/**
 * 链路追踪工具类。
 *
 * 考虑到每个 starter 都需要用到该工具类，所以放到 common 模块下的 util 包下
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
     * 获取链路追踪编号，直接返回 OpenTelemetry 的 TraceId。
     *
     * 如果不存在的话为空字符串！！！
     *
     * @return 链路追踪编号
     * @since 1.0.0
     */
    public static String getTraceId() {
        SpanContext context = Span.current().getSpanContext();
        return context.isValid() ? context.getTraceId() : "";
    }

}
