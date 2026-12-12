package com.ruoyi.framework.xss.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

/**
 * Xss 配置属性，绑定配置前缀 {@code ruoyi.xss}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ruoyi.xss")
@Validated
@Data
public class XssProperties {

    /**
     * 是否开启，默认为 true。
     *
     * @since 1.0.0
     */
    private boolean enable = true;
    /**
     * 需要排除的 URL，默认为空。
     *
     * @since 1.0.0
     */
    private List<String> excludeUrls = Collections.emptyList();

}
