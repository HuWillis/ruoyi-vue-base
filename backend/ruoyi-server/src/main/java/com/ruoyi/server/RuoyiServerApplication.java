package com.ruoyi.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用启动入口。按 ruoyi.info.component-scan-packages 指定的范围扫描系统、基础设施和工作流组件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SuppressWarnings("SpringComponentScan") // 组件扫描范围由运行时配置决定，IDE 无法静态解析占位符。
@SpringBootApplication(scanBasePackages = "${ruoyi.info.component-scan-packages}")
public class RuoyiServerApplication {

    /**
     * 启动 Spring Boot 应用并传入命令行参数。
     *
     * @param args 启动应用时传入的命令行参数
     * @since 1.0.0
     */
    public static void main(String[] args) {
        SpringApplication.run(RuoyiServerApplication.class, args);
    }

}
