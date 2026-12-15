package com.ruoyi.system.logger.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登录日志的类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum LoginLogTypeEnum {

    /**
     * 使用账号登录。
     *
     * @since 1.0.0
     */
    LOGIN_USERNAME(100),
    /**
     * 使用社交登录。
     *
     * @since 1.0.0
     */
    LOGIN_SOCIAL(101),
    /**
     * 使用手机登录。
     *
     * @since 1.0.0
     */
    LOGIN_MOBILE(103),
    /**
     * 使用短信登录。
     *
     * @since 1.0.0
     */
    LOGIN_SMS(104),
    /**
     * 使用扫码登录。
     *
     * @since 1.0.0
     */
    LOGIN_QRCODE(105),

    /**
     * 自己主动登出。
     *
     * @since 1.0.0
     */
    LOGOUT_SELF(200),
    /**
     * 强制退出。
     *
     * @since 1.0.0
     */
    LOGOUT_DELETE(202),
    ;

    /**
     * 日志类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
