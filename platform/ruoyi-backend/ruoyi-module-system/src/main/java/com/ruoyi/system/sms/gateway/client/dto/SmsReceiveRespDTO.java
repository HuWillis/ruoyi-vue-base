package com.ruoyi.system.sms.gateway.client.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息接收 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsReceiveRespDTO {

    /**
     * 是否接收成功。
     *
     * @since 1.0.0
     */
    private Boolean success;
    /**
     * API 接收结果的编码。
     *
     * @since 1.0.0
     */
    private String errorCode;
    /**
     * API 接收结果的说明。
     *
     * @since 1.0.0
     */
    private String errorMsg;

    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    private String mobile;
    /**
     * 用户接收时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime receiveTime;

    /**
     * 短信 API 发送返回的序号。
     *
     * @since 1.0.0
     */
    private String serialNo;
    /**
     * 短信日志编号。
     * <p>
     * 对应 SysSmsLogDO 的编号
     *
     * @since 1.0.0
     */
    private Long logId;

}
