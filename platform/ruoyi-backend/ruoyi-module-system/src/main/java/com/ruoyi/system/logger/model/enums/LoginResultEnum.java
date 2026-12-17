package com.ruoyi.system.logger.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_login_result", name = "登陆结果",
        code = "result",
        history = @DictItem(color = "danger", code = "100", label = "未知异常", sort = 100))
public enum LoginResultEnum {

    /**
     * 成功。
     *
     * @since 1.0.0
     */
    @DictItem(label = "成功", color = "success", sort = 0)
    SUCCESS(0),
    /**
     * 账号或密码不正确。
     *
     * @since 1.0.0
     */
    @DictItem(label = "账号或密码不正确", color = "primary", sort = 10)
    BAD_CREDENTIALS(10),
    /**
     * 用户被禁用。
     *
     * @since 1.0.0
     */
    @DictItem(label = "用户被禁用", color = "warning", sort = 20)
    USER_DISABLED(20),
    /**
     * 图片验证码不存在。
     *
     * @since 1.0.0
     */
    @DictItem(label = "验证码不存在", color = "info", sort = 30)
    CAPTCHA_NOT_FOUND(30),
    /**
     * 图片验证码不正确。
     *
     * @since 1.0.0
     */
    @DictItem(label = "验证码不正确", color = "info", sort = 31)
    CAPTCHA_CODE_ERROR(31),

    ;

    /**
     * 结果。
     *
     * @since 1.0.0
     */
    private final Integer result;

}
