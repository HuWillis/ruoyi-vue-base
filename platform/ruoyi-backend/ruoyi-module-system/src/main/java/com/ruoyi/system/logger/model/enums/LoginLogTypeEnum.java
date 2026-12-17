package com.ruoyi.system.logger.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_login_type", name = "登陆日志的类型",
        code = "type")
public enum LoginLogTypeEnum {

    /**
     * 使用账号登录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "账号登录", color = "primary", sort = 100)
    LOGIN_USERNAME(100),
    /**
     * 使用社交登录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "社交登录", color = "info", sort = 101)
    LOGIN_SOCIAL(101),
    /**
     * 使用手机登录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "短信登录", color = "default", sort = 103)
    LOGIN_MOBILE(103),
    /**
     * 使用短信登录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "短信登录", sort = 104, selectable = false)
    LOGIN_SMS(104),
    /**
     * 使用扫码登录。
     *
     * @since 1.0.0
     */
    @DictItem(label = "扫码登录", color = "primary", sort = 105)
    LOGIN_QRCODE(105),

    /**
     * 自己主动登出。
     *
     * @since 1.0.0
     */
    @DictItem(label = "主动登出", color = "primary", sort = 200)
    LOGOUT_SELF(200),
    /**
     * 强制退出。
     *
     * @since 1.0.0
     */
    @DictItem(label = "强制登出", color = "danger", sort = 202)
    LOGOUT_DELETE(202),
    ;

    /**
     * 日志类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
