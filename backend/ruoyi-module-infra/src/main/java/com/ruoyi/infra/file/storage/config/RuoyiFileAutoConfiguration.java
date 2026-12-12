package com.ruoyi.infra.file.storage.config;

import com.ruoyi.infra.file.storage.client.FileClientFactory;
import com.ruoyi.infra.file.storage.client.FileClientFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
public class RuoyiFileAutoConfiguration {

    /**
     * 根据存储配置创建和管理文件客户端。
     *
     * @return 交由 Spring 管理的 FileClientFactory 实例
     * @since 1.0.0
     */
    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
