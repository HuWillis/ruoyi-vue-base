package com.ruoyi.framework.web.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 配置管理端和应用端的接口路径前缀与控制器匹配规则，绑定配置前缀 {@code ruoyi.web}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ruoyi.web")
@Validated
@Data
public class WebProperties {

    /**
     * 接口。
     *
     * @since 1.0.0
     */
    @NotNull(message = "APP API 不能为空")
    @Valid
    private Api appApi = new Api("/app-api", "**.controller.app.**");
    /**
     * 接口。
     *
     * @since 1.0.0
     */
    @NotNull(message = "Admin API 不能为空")
    @Valid
    private Api adminApi = new Api("/admin-api", "**.controller.admin.**");

    /**
     * 管理端页面配置。
     *
     * @since 1.0.0
     */
    @NotNull(message = "Admin UI 不能为空")
    @Valid
    private Ui adminUi;

    /**
     * 接口。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Api {

        /**
         * API 前缀，实现所有 Controller 提供的 RESTFul API 的统一前缀。
         *
         * 意义：通过该前缀，避免 Swagger、Actuator 意外通过 Nginx 暴露出来给外部，带来安全性问题
         *      这样，Nginx 只需要配置转发到 /api/* 的所有接口即可。
         *
         * @see RuoyiWebAutoConfiguration#configurePathMatch(PathMatchConfigurer)
         * @since 1.0.0
         */
        @NotEmpty(message = "API 前缀不能为空")
        private String prefix;

        /**
         * Controller 所在包的 Ant 路径规则。
         *
         * 主要目的是，给该 Controller 设置指定的 {@link #prefix}
         *
         * @since 1.0.0
         */
        @NotEmpty(message = "Controller 所在包不能为空")
        private String controller;

    }

    /**
     * Ui。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    public static class Ui {

        /**
         * 访问地址。
         *
         * @since 1.0.0
         */
        private String url;

    }

}
