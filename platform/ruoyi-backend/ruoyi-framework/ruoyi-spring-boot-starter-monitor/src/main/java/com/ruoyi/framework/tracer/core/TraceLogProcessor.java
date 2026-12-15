package com.ruoyi.framework.tracer.core;

import com.ruoyi.common.util.monitor.TracerUtils;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.trace.ReadWriteSpan;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SpanProcessor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * 本地链路输出器。开启 DEBUG 后可按父节点还原调用关系，不序列化业务属性或异常内容。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public final class TraceLogProcessor implements SpanProcessor {

    /**
     * 节点开始时没有完整耗时，仅读取结束事件。
     *
     * @return 固定不订阅开始事件
     * @since 1.0.0
     */
    @Override
    public boolean isStartRequired() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void onStart(Context parentContext, ReadWriteSpan span) {
        // 未订阅开始事件。
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean isEndRequired() {
        return true;
    }

    /**
     * 节点结束时调用线程可能已经回到父作用域，日志字段必须取自已结束节点。
     *
     * @param span 刚结束的节点
     * @since 1.0.0
     */
    @Override
    public void onEnd(ReadableSpan span) {
        if (!log.isDebugEnabled()) {
            return;
        }
        try (Scope ignored = TracerUtils.makeCurrent(Context.current().with(Span.wrap(span.getSpanContext())))) {
            log.debug("链路节点 operation={} kind={} parentSpanId={} durationUs={}", span.getName(), span.getKind(),
                    span.getParentSpanContext().isValid() ? span.getParentSpanContext().getSpanId() : "-",
                    TimeUnit.NANOSECONDS.toMicros(span.getLatencyNanos()));
        }
    }
}
