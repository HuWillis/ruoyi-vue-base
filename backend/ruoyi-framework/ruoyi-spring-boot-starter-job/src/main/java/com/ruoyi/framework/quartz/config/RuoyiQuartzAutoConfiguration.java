package com.ruoyi.framework.quartz.config;

import com.ruoyi.framework.quartz.core.scheduler.SchedulerManager;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Scheduler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Optional;

/**
 * 定时任务 Configuration。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
@EnableScheduling // 开启 Spring 自带的定时任务
@Slf4j
public class RuoyiQuartzAutoConfiguration {

    /**
     * 向应用提供Quartz任务的注册和调度操作。
     *
     * @param scheduler 调度器
     * @return 交由 Spring 管理的 SchedulerManager 实例
     * @since 1.0.0
     */
    @Bean
    public SchedulerManager schedulerManager(Optional<Scheduler> scheduler) {
        if (!scheduler.isPresent()) {
            log.info("[定时任务 - 已禁用][参考 https://doc.iocoder.cn/job/ 开启]");
            return new SchedulerManager(null);
        }
        return new SchedulerManager(scheduler.get());
    }

}
