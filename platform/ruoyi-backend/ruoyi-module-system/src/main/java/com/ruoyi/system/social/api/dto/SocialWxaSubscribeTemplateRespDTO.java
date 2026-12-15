package com.ruoyi.system.social.api.dto;

import lombok.Data;


/**
 * 小程序订阅消息模版 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SocialWxaSubscribeTemplateRespDTO {

    /**
     * 模版编号。
     *
     * @since 1.0.0
     */
    private String id;

    /**
     * 模版标题。
     *
     * @since 1.0.0
     */
    private String title;

    /**
     * 模版内容。
     *
     * @since 1.0.0
     */
    private String content;

    /**
     * 模板内容示例。
     *
     * @since 1.0.0
     */
    private String example;

    /**
     * 模版类型。
     * <p>
     * 2：为一次性订阅
     * 3：为长期订阅
     *
     * @since 1.0.0
     */
    private Integer type;

}
