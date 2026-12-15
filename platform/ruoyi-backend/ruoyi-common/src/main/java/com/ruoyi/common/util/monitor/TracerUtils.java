package com.ruoyi.common.util.monitor;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.TextMapGetter;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.function.Function;

/**
 * 链路追踪工具类。
 * <p>
 * 各 Starter 通过该工具读取当前 OpenTelemetry 上下文中的追踪编号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public final class TracerUtils {

    /**
     * 只读取标准链路头，租户和用户身份仍由原有鉴权机制确定。
     *
     * @since 1.0.0
     */
    private static final TextMapGetter<Function<String, String>> HEADERS = new TextMapGetter<Function<String, String>>() {
        @Override
        public Iterable<String> keys(Function<String, String> carrier) {
            return Arrays.asList("traceparent", "tracestate");
        }

        @Override
        public String get(Function<String, String> carrier, String key) {
            return carrier.apply(key);
        }
    };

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

    /**
     * 读取远端父节点，缺失或格式错误时从根上下文开始，避免继承线程上的无关请求。
     *
     * @param header 按名称读取 HTTP 或消息头
     * @return OpenTelemetry 校验后的远端上下文
     * @since 1.0.0
     */
    public static Context extract(Function<String, String> header) {
        return W3CTraceContextPropagator.getInstance().extract(Context.root(), header, HEADERS);
    }

    /**
     * 创建一次调用的节点。关闭作用域时先恢复线程现场，再结束本节点。
     *
     * @param tracer 追踪器，未启用追踪时允许为空
     * @param name 固定操作名，不包含参数或业务编号
     * @param kind 节点类型
     * @param parent 提交任务或接收请求时捕获的父上下文
     * @return 由调用线程在 finally 或 try-with-resources 中关闭的作用域
     * @since 1.0.0
     */
    public static Scope startSpan(Tracer tracer, String name, SpanKind kind, Context parent) {
        if (tracer == null) {
            return Scope.noop();
        }
        Span span = tracer.spanBuilder(name).setSpanKind(kind).setParent(parent).startSpan();
        Scope scope = makeCurrent(parent.with(span));
        return () -> {
            try {
                scope.close();
            } finally {
                span.end();
            }
        };
    }

    /**
     * 同步切换 OpenTelemetry 和日志 MDC，仅覆盖链路字段，支持嵌套调用与线程复用。
     *
     * @param context 需要绑定到当前线程的上下文
     * @return 关闭后恢复原上下文的作用域，不结束调用者拥有的节点
     * @since 1.0.0
     */
    public static Scope makeCurrent(Context context) {
        SpanContext span = Span.fromContext(context).getSpanContext();
        String previousTrace = MDC.get("traceId");
        String previousSpan = MDC.get("spanId");
        Scope scope = context.makeCurrent();
        setField("traceId", span.isValid() ? span.getTraceId() : null);
        setField("spanId", span.isValid() ? span.getSpanId() : null);
        return () -> {
            try {
                scope.close();
            } finally {
                setField("traceId", previousTrace);
                setField("spanId", previousSpan);
            }
        };
    }

    /**
     * 原字段不存在时移除键，保留线程中其他 MDC 字段。
     *
     * @param key 日志字段名
     * @param value 要绑定或恢复的值
     * @since 1.0.0
     */
    private static void setField(String key, String value) {
        if (value == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, value);
        }
    }

}
