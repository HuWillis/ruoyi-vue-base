package com.ruoyi.system.logger.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登录结果的枚举类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum LoginResultEnum {

    /**
     * 成功。
     *
     * @since 1.0.0
     */
    SUCCESS(0),
    /**
     * 账号或密码不正确。
     *
     * @since 1.0.0
     */
    BAD_CREDENTIALS(10),
    /**
     * 用户被禁用。
     *
     * @since 1.0.0
     */
    USER_DISABLED(20),
    /**
     * 图片验证码不存在。
     *
     * @since 1.0.0
     */
    CAPTCHA_NOT_FOUND(30),
    /**
     * 图片验证码不正确。
     *
     * @since 1.0.0
     */
    CAPTCHA_CODE_ERROR(31),

    ;

    /**
     * 结果。
     *
     * @since 1.0.0
     */
    private final Integer result;

}
