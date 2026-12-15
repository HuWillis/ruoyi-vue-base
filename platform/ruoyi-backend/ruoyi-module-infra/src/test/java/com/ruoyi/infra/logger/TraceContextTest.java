package com.ruoyi.infra.logger;

import com.ruoyi.common.util.monitor.TracerUtils;
import com.ruoyi.framework.mq.redis.core.RedisMQTemplate;
import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessage;
import com.ruoyi.framework.mq.redis.core.pubsub.AbstractRedisChannelMessageListener;
import com.ruoyi.framework.tracer.config.RuoyiTracerAutoConfiguration;
import com.ruoyi.framework.tracer.core.TraceHttpInterceptor;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.connection.DefaultMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpRequest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证链路作用域的失败恢复、HTTP 响应释放和 Redis 消息序列化边界。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TraceContextTest {

    /**
     * 已取得响应但读取状态码失败时，拦截器负责释放响应并向调用方传递原始异常。
     *
     * @since 1.0.0
     */
    @Test
    void shouldCloseResponseWhenStatusReadFails() {
        new ApplicationContextRunner().withUserConfiguration(RuoyiTracerAutoConfiguration.class).run(context -> {
            TraceHttpInterceptor interceptor = new TraceHttpInterceptor(context.getBean(Tracer.class));
            ClientHttpResponse response = mock(ClientHttpResponse.class);
            IOException failure = new IOException("读取响应状态失败");
            when(response.getStatusCode()).thenThrow(failure);

            IOException thrown = assertThrows(IOException.class, () -> interceptor.intercept(
                    new MockClientHttpRequest(), new byte[0], (request, body) -> response));

            assertSame(failure, thrown);
            verify(response).close();
            assertNull(MDC.get("traceId"));
            assertTrue(TracerUtils.getTraceId().isEmpty());
        });
    }

    /**
     * 内层任务抛错后恢复外层节点，离开最外层后清除链路字段，保留已有日志上下文。
     *
     * @since 1.0.0
     */
    @Test
    void shouldRestoreOuterScopeAfterFailure() {
        new ApplicationContextRunner().withUserConfiguration(RuoyiTracerAutoConfiguration.class).run(context -> {
            Tracer tracer = context.getBean(Tracer.class);
            try (MDC.MDCCloseable marker = MDC.putCloseable("marker", "keep")) {
                try (Scope outer = TracerUtils.startSpan(tracer, "outer", SpanKind.SERVER, Context.root())) {
                    String trace = TracerUtils.getTraceId();
                    String span = MDC.get("spanId");
                    assertThrows(IllegalStateException.class, () -> {
                        try (Scope inner = TracerUtils.startSpan(tracer, "inner", SpanKind.INTERNAL, Context.current())) {
                            assertEquals(trace, MDC.get("traceId"));
                            assertNotEquals(span, MDC.get("spanId"));
                            throw new IllegalStateException("任务执行失败");
                        }
                    });
                    assertEquals(trace, MDC.get("traceId"));
                    assertEquals(span, MDC.get("spanId"));
                    assertEquals(span, Span.current().getSpanContext().getSpanId());
                }
                assertEquals("keep", MDC.get("marker"));
                assertNull(MDC.get("spanId"));
                assertNull(MDC.get("traceId"));
                assertTrue(TracerUtils.getTraceId().isEmpty());
            }
        });
    }

    /**
     * 仅隔离 Redis 网络，真实序列化发送的消息，消费失败也必须恢复线程现场并传播异常。
     *
     * @since 1.0.0
     */
    @Test
    void shouldContinueRedisTraceAndIsolateLegacyMessage() {
        new ApplicationContextRunner().withUserConfiguration(RuoyiTracerAutoConfiguration.class).run(context -> {
            Tracer tracer = context.getBean(Tracer.class);
            StringRedisTemplate transport = mock(StringRedisTemplate.class);
            RedisMQTemplate template = new RedisMQTemplate(transport);
            template.setTracer(tracer);
            TestMessage message = new TestMessage();
            String parent;
            try (Scope ignored = TracerUtils.startSpan(tracer, "publish", SpanKind.SERVER, Context.root())) {
                parent = TracerUtils.getTraceId();
                template.send(message);
            }
            ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
            verify(transport).convertAndSend(eq(message.getChannel()), payload.capture());
            AtomicReference<String> received = new AtomicReference<>();
            AbstractRedisChannelMessageListener<TestMessage> listener =
                    new AbstractRedisChannelMessageListener<TestMessage>() {
                        @Override
                        public void onMessage(TestMessage incoming) {
                            received.set(TracerUtils.getTraceId());
                            assertEquals(received.get(), MDC.get("traceId"));
                            throw new IllegalArgumentException("拒绝该消息");
                        }
                    };
            listener.setRedisMQTemplate(template);
            byte[] channel = message.getChannel().getBytes(StandardCharsets.UTF_8);
            assertThrows(IllegalArgumentException.class, () -> listener.onMessage(
                    new DefaultMessage(channel, payload.getValue().getBytes(StandardCharsets.UTF_8)), null));
            assertEquals(parent, received.get());
            assertNull(MDC.get("traceId"));
            assertThrows(IllegalArgumentException.class, () -> listener.onMessage(
                    new DefaultMessage(channel, "{}".getBytes(StandardCharsets.UTF_8)), null));
            assertTrue(received.get().matches("[0-9a-f]{32}"));
            assertNotEquals(parent, received.get());
            assertTrue(TracerUtils.getTraceId().isEmpty());
        });
    }

    /**
     * 关闭追踪时不安装入口过滤器或出站拦截器。
     *
     * @since 1.0.0
     */
    @Test
    void shouldRespectDisabledTracing() {
        new ApplicationContextRunner().withUserConfiguration(RuoyiTracerAutoConfiguration.class)
                .withPropertyValues("ruoyi.tracer.enable=false").run(context -> {
                    assertFalse(context.containsBean("traceFilter"));
                    assertFalse(context.containsBean("traceRestTemplateCustomizer"));
                    assertFalse(context.containsBean("traceRestClientCustomizer"));
                });
    }

    /**
     * 仅携带公共消息头，测试历史报文和新报文的兼容性。
     *
     * @since 1.0.0
     */
    public static class TestMessage extends AbstractRedisChannelMessage {
    }
}
