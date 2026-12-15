package com.ruoyi.framework.quartz.config;

import com.alibaba.ttl.TtlRunnable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

import java.util.Objects;

/**
 * 异步任务 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EnableAsync(proxyTargetClass = true) // proxyTargetClass=true：与 @EnableTransactionManagement(proxyTargetClass = true) 保持一致，否则会有 https://github.com/YunaiV/ruoyi-vue-pro/pull/1223 问题
public class RuoyiAsyncAutoConfiguration {

    /**
     * 为线程池任务装配上下文传递支持。
     *
     * @return 交由 Spring 管理的 BeanPostProcessor 实例
     * @since 1.0.0
     */
    @Bean
    public BeanPostProcessor threadPoolTaskExecutorBeanPostProcessor() {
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
                    executor.setTaskDecorator(task -> Objects.requireNonNull(TtlRunnable.get(task)));
                    return executor;
                }
                // 处理 SimpleAsyncTaskExecutor
                // 参考 https://t.zsxq.com/CBoks 增加
                if (bean instanceof SimpleAsyncTaskExecutor) {
                    SimpleAsyncTaskExecutor executor = (SimpleAsyncTaskExecutor) bean;
                    executor.setTaskDecorator(task -> Objects.requireNonNull(TtlRunnable.get(task)));
                    return executor;
                }
                return bean;
            }

        };
    }

}
