package com.ruoyi.framework.banner.config;

import com.ruoyi.framework.banner.core.BannerApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Banner 的自动配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
public class RuoyiBannerAutoConfiguration {

    /**
     * 在应用就绪后输出启动提示。
     *
     * @return 交由 Spring 管理的 BannerApplicationRunner 实例
     * @since 1.0.0
     */
    @Bean
    public BannerApplicationRunner bannerApplicationRunner() {
        return new BannerApplicationRunner();
    }

}
