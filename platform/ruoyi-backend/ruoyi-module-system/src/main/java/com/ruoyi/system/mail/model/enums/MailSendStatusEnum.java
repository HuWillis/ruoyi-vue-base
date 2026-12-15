package com.ruoyi.system.mail.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 邮件的发送状态枚举。
 * <p>
 * 上游版本记录为 2022/4/10 13:39。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum MailSendStatusEnum {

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
