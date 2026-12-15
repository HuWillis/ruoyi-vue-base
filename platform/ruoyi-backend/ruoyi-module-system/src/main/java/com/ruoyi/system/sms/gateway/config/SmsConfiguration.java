package com.ruoyi.system.sms.gateway.config;

import com.ruoyi.system.sms.gateway.client.SmsClientFactory;
import com.ruoyi.system.sms.gateway.client.impl.SmsClientFactoryImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 短信配置类，包括短信客户端、短信验证码两部分。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SmsCodeProperties.class)
public class SmsConfiguration {

    /**
     * 注册短信客户端的工厂接口。
     *
     * @return 交由 Spring 管理的 SmsClientFactory 实例
     * @since 1.0.0
     */
    @Bean
    public SmsClientFactory smsClientFactory() {
        return new SmsClientFactoryImpl();
    }

}
