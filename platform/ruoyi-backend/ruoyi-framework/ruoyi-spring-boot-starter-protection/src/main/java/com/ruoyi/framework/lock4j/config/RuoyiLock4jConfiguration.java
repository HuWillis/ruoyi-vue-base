package com.ruoyi.framework.lock4j.config;

import com.ruoyi.framework.lock4j.core.DefaultLockFailureStrategy;
import com.baomidou.lock.spring.boot.autoconfigure.LockAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

/**
 * 配置分布式锁获取失败时的处理方式。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(before = LockAutoConfiguration.class)
@ConditionalOnClass(name = "com.baomidou.lock.annotation.Lock4j")
public class RuoyiLock4jConfiguration {

    /**
     * 定义获取分布式锁失败时的异常处理。
     *
     * @return 交由 Spring 管理的 DefaultLockFailureStrategy 实例
     * @since 1.0.0
     */
    @Bean
    public DefaultLockFailureStrategy lockFailureStrategy() {
        return new DefaultLockFailureStrategy();
    }

}
