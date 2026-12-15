package com.ruoyi.infra.logger;

import com.ruoyi.common.util.monitor.TracerUtils;
import com.ruoyi.framework.quartz.config.RuoyiAsyncAutoConfiguration;
import com.ruoyi.framework.tracer.config.RuoyiTracerAutoConfiguration;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.TracerProvider;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.web.client.RestClientAutoConfiguration;
import org.springframework.boot.autoconfigure.web.client.RestTemplateAutoConfiguration;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 用本机随机端口模拟订单、库存和商品三个 HTTP 入口，不连接业务数据库。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
class TracePropagationTest {

    /**
     * 同一单线程执行器先后处理有效上游、无效上游和独立请求，验证响应、MDC 和各跳上下文。
     *
     * @throws Exception 本机请求或任务执行失败
     * @since 1.0.0
     */
    @Test
    void shouldPropagateAcrossAsyncAndTwoHttpCallsWithoutLeaking() throws Exception {
        try (AnnotationConfigServletWebServerApplicationContext context =
                     new AnnotationConfigServletWebServerApplicationContext(TestServer.class)) {
            assertNotSame(TracerProvider.noop().get("test"), context.getBean(Tracer.class));
            String url = "http://127.0.0.1:" + context.getWebServer().getPort() + "/order";
            String upstream = "4bf92f3577b34da6a3ce929d0e0e4736";
            String first = query(url, "00-" + upstream + "-00f067aa0ba902b7-01");
            assertEquals(upstream, first);
            String second = query(url, "invalid");
            assertNotEquals(first, second);
            String third = query(url, null);
            assertNotEquals(first, third);
            assertNotEquals(second, third);
            ThreadPoolTaskExecutor pool = context.getBean("taskExecutor", ThreadPoolTaskExecutor.class);
            String independent = pool.submit(TracerUtils::getTraceId).get(5, TimeUnit.SECONDS);
            assertTrue(independent.matches("[0-9a-f]{32}"));
            assertNotEquals(third, independent);
        }
    }

    /**
     * 四个执行节点分别返回当前 OpenTelemetry 标识和日志字段，任何一跳断开都应失败。
     *
     * @param url 订单入口
     * @param parent 可选 W3C 请求头
     * @return 服务端实际返回的链路编号
     * @since 1.0.0
     */
    private String query(String url, String parent) {
        HttpHeaders headers = new HttpHeaders();
        if (parent != null) {
            headers.set("traceparent", parent);
        }
        ResponseEntity<String> response = new RestTemplate().exchange(url, HttpMethod.GET,
                new HttpEntity<>(headers), String.class);
        String trace = response.getHeaders().getFirst("trace-id");
        assertNotNull(trace);
        assertTrue(trace.matches("[0-9a-f]{32}"), "响应应提供有效的 trace-id");
        assertNotNull(response.getBody());
        String[] hops = response.getBody().split(";");
        assertEquals(4, hops.length);
        Set<String> spans = new HashSet<>();
        for (String hop : hops) {
            String[] fields = hop.split(",", -1);
            assertEquals(trace, fields[0]);
            assertEquals(trace, fields[1]);
            assertEquals(fields[2], fields[3]);
            assertTrue(fields[2].matches("[0-9a-f]{16}"));
            assertTrue(spans.add(fields[2]), "每个节点应有独立 span，实际采样 " + response.getBody());
        }
        return trace;
    }

    /**
     * 在执行线程中取样，避免从请求参数或响应头复制追踪信息。
     *
     * @param stage 测试节点名
     * @return 当前上下文和 MDC 的实测编号
     * @since 1.0.0
     */
    private static String sample(String stage) {
        String trace = TracerUtils.getTraceId();
        String span = Span.current().getSpanContext().getSpanId();
        log.info("trace-test stage={} traceId={} spanId={}", stage, trace, span);
        return trace + "," + MDC.get("traceId") + "," + span + "," + MDC.get("spanId");
    }

    /**
     * 仅导入被测自动配置和 HTTP 客户端，执行器固定为一条工作线程。
     *
     * @since 1.0.0
     */
    @TestConfiguration(proxyBeanMethods = false)
    @Import({RuoyiTracerAutoConfiguration.class, RuoyiAsyncAutoConfiguration.class,
            RestTemplateAutoConfiguration.class, RestClientAutoConfiguration.class,
            HttpMessageConvertersAutoConfiguration.class, AsyncLookup.class})
    static class TestServer {

        /**
         * 仅监听本机回环地址。
         *
         * @return 使用随机端口的 Tomcat
         * @throws IOException 地址解析失败
         * @since 1.0.0
         */
        @Bean
        TomcatServletWebServerFactory server() throws IOException {
            TomcatServletWebServerFactory server = new TomcatServletWebServerFactory(0);
            server.setAddress(InetAddress.getByName("127.0.0.1"));
            return server;
        }

        /**
         * 复用同一个工作线程以暴露上下文泄漏。
         *
         * @return 指定单线程的应用执行器构造器
         * @since 1.0.0
         */
        @Bean
        ThreadPoolTaskExecutorBuilder threadPoolTaskExecutorBuilder() {
            return new ThreadPoolTaskExecutorBuilder().corePoolSize(1).maxPoolSize(1);
        }

        /**
         * 模拟工作流线程池与调度器共存的运行环境，防止 Spring 回退到未装饰的临时线程。
         *
         * @return 工作流独立执行器
         * @since 1.0.0
         */
        @Bean
        ThreadPoolTaskExecutor applicationTaskExecutor() {
            return new ThreadPoolTaskExecutor();
        }

        /**
         * 模拟应用中定时调度和异步任务同时启用的情形。
         *
         * @return 与工作流执行器同时存在的定时任务调度器
         * @since 1.0.0
         */
        @Bean
        ThreadPoolTaskScheduler taskScheduler() {
            return new ThreadPoolTaskScheduler();
        }

        /**
         * 使用真正的 Servlet 过滤器和 Spring HTTP 客户端经过两次网络调用。
         *
         * @param lookup 异步查询代理
         * @param builder 自动配置的客户端构造器
         * @return 仅在测试容器中注册的请求入口
         * @since 1.0.0
         */
        @Bean
        HttpServlet endpoint(AsyncLookup lookup, RestClient.Builder builder) {
            RestClient client = builder.build();
            return new HttpServlet() {
                @Override
                protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
                    String base = "http://127.0.0.1:" + request.getLocalPort();
                    String path = request.getRequestURI();
                    String value = sample(path);
                    if ("/order".equals(path)) {
                        value += ";" + lookup.queryInventory(base).join();
                    } else if ("/inventory".equals(path)) {
                        value += ";" + client.get().uri(base + "/product").retrieve().body(String.class);
                    }
                    response.setContentType("text/plain");
                    response.getWriter().write(value);
                }
            };
        }
    }

    /**
     * 通过 Spring 异步代理从工作线程发起下游 HTTP 请求。
     *
     * @since 1.0.0
     */
    static class AsyncLookup {

        /**
         * 由 Spring Boot 构建并注入追踪拦截器的客户端。
         *
         * @since 1.0.0
         */
        private final RestTemplate rest;

        /**
         * 从项目提供的构造器创建出站客户端。
         *
         * @param builder 自动配置的客户端构造器
         * @since 1.0.0
         */
        AsyncLookup(RestTemplateBuilder builder) {
            this.rest = builder.build();
        }

        /**
         * 从异步线程读取上下文，再查询库存。
         *
         * @param base 测试服务本机地址
         * @return 工作线程和下游节点采样结果
         * @since 1.0.0
         */
        @Async
        public CompletableFuture<String> queryInventory(String base) {
            return CompletableFuture.completedFuture(sample("async") + ";"
                    + rest.getForObject(base + "/inventory", String.class));
        }
    }
}
