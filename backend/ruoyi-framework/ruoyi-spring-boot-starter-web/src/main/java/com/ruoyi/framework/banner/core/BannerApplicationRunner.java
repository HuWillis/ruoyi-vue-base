package com.ruoyi.framework.banner.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

/**
 * RuoYi Vue Base 启动提示。
 * @author 芋道源码
 */
@Slf4j
public class BannerApplicationRunner implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) {
        log.info("RuoYi Vue Base 已启动：系统管理、基础设施、Flowable 工作流");
    }
}
