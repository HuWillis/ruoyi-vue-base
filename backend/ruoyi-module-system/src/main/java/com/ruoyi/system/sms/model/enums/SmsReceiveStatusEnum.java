package com.ruoyi.system.sms.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信的接收状态枚举。
 *
 * @date 2021/2/1 13:39
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SmsReceiveStatusEnum {

    /**
     * 初始状态。
     *
     * @since 1.0.0
     */
    INIT(0),
    /**
     * 接收成功。
     *
     * @since 1.0.0
     */
    SUCCESS(10),
    /**
     * 接收失败。
     *
     * @since 1.0.0
     */
    FAILURE(20),
    ;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
