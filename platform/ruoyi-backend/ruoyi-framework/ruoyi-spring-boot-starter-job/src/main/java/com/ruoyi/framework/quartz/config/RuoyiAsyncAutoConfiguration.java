package com.ruoyi.framework.quartz.config;

import com.alibaba.ttl.TtlRunnable;
import com.ruoyi.common.util.monitor.TracerUtils;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Objects;

/**
 * 异步任务 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = TaskExecutionAutoConfiguration.class)
@EnableAsync(proxyTargetClass = true) // proxyTargetClass=true：与 @EnableTransactionManagement(proxyTargetClass = true) 保持一致，否则会有 https://github.com/YunaiV/ruoyi-vue-pro/pull/1223 问题
public class RuoyiAsyncAutoConfiguration {

    /**
     * 工作流执行器与调度器同时存在时，Spring 按 taskExecutor 名称选择默认异步线程池。
     * 让访问日志、通知等任务使用受管线程，避免回退到未绑定上下文的临时执行器。
     *
     * @param builder 读取 spring.task.execution 配置的线程池构造器
     * @return 应用默认异步执行器
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnMissingBean(name = "taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor(ThreadPoolTaskExecutorBuilder builder) {
        return builder.build();
    }

    /**
     * 提交时捕获父链路，执行时单独创建异步节点。保留原有 TTL 的用户、租户传递和恢复逻辑。
     *
     * @param tracers 延迟获取可选追踪器，避免提前初始化应用 Bean
     *
     * @return 交由 Spring 管理的 BeanPostProcessor 实例
     * @since 1.0.0
     */
    @Bean
    public static BeanPostProcessor threadPoolTaskExecutorBeanPostProcessor(ObjectProvider<Tracer> tracers) {
        TaskDecorator decorator = task -> {
            Context parent = Context.current();
            Runnable wrapped = Objects.requireNonNull(TtlRunnable.get(task));
            Tracer tracer = tracers.getIfAvailable();
            return () -> {
                try (Scope ignored = TracerUtils.startSpan(tracer, "async.task", SpanKind.INTERNAL, parent)) {
                    wrapped.run();
                }
            };
        };
        return new BeanPostProcessor() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public Object postProcessBeforeInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
                // 处理 ThreadPoolTaskExecutor
                if (bean instanceof ThreadPoolTaskExecutor) {
                    ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) bean;
                    executor.setTaskDecorator(decorator);
                    return executor;
                }
                // 处理 SimpleAsyncTaskExecutor
                // 参考 https://t.zsxq.com/CBoks 增加
                if (bean instanceof SimpleAsyncTaskExecutor) {
                    SimpleAsyncTaskExecutor executor = (SimpleAsyncTaskExecutor) bean;
                    executor.setTaskDecorator(decorator);
                    return executor;
                }
                return bean;
            }

        };
    }

}
