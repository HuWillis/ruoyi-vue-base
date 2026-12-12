package com.ruoyi.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文档地址。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum DocumentEnum {

    /**
     * Redis 安装文档。
     *
     * @since 1.0.0
     */
    REDIS_INSTALL("https://gitee.com/zhijiantianya/ruoyi-vue-pro/issues/I4VCSJ", "Redis 安装文档"),
    /**
     * SaaS 多租户文档。
     *
     * @since 1.0.0
     */
    TENANT("https://doc.iocoder.cn", "SaaS 多租户文档");

    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    private final String url;
    /**
     * 备注说明。
     *
     * @since 1.0.0
     */
    private final String memo;

}
