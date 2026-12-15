package com.ruoyi.system.sms.gateway.client.dto;

import lombok.Data;

/**
 * 短信发送 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsSendRespDTO {

    /**
     * 是否成功。
     *
     * @since 1.0.0
     */
    private Boolean success;

    /**
     * API 请求编号。
     *
     * @since 1.0.0
     */
    private String apiRequestId;

    // ==================== 成功时字段 ====================

    /**
     * 短信 API 发送返回的序号。
     *
     * @since 1.0.0
     */
    private String serialNo;

    // ==================== 失败时字段 ====================

    /**
     * API 返回错误码。
     * <p>
     * 由于第三方的错误码可能是字符串，所以使用 String 类型
     *
     * @since 1.0.0
     */
    private String apiCode;
    /**
     * API 返回提示。
     *
     * @since 1.0.0
     */
    private String apiMsg;

}
