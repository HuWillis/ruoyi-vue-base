package com.ruoyi.system.social.config;

import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaProperties;
import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 绑定微信客户端配置，客户端按管理后台配置创建，无凭据时不启动 SDK 客户端。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({WxMpProperties.class, WxMaProperties.class})
public class SocialClientConfiguration {
}
