package com.ruoyi.framework.operatelog.config;

import com.ruoyi.framework.operatelog.core.service.LogRecordServiceImpl;
import com.mzt.logapi.service.ILogRecordService;
import com.mzt.logapi.starter.annotation.EnableLogRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * 操作日志配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@EnableLogRecord(tenant = "") // 貌似用不上 tenant 这玩意给个空好啦
@AutoConfiguration
@Slf4j
public class RuoyiOperateLogConfiguration {

    /**
     * 接收操作日志组件产生的业务记录。
     *
     * @return 交由 Spring 管理的 ILogRecordService 实例
     * @since 1.0.0
     */
    @Bean
    @Primary
    public ILogRecordService iLogRecordServiceImpl() {
        return new LogRecordServiceImpl();
    }

}
