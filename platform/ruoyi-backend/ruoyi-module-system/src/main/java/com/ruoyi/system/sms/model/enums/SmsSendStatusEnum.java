package com.ruoyi.system.sms.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信的发送状态枚举。
 * <p>
 * 创建时间为 2021/2/1 13:39。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SmsSendStatusEnum {

    /**
     * 初始状态。
     *
     * @since 1.0.0
     */
    INIT(0),
    /**
     * 发送成功。
     *
     * @since 1.0.0
     */
    SUCCESS(10),
    /**
     * 发送失败。
     *
     * @since 1.0.0
     */
    FAILURE(20),
    /**
     * 忽略，即不发送。
     *
     * @since 1.0.0
     */
    IGNORE(30),
    ;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
