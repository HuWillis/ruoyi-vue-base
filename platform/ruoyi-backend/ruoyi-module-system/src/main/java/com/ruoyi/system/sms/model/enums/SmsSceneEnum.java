package com.ruoyi.system.sms.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 用户短信验证码发送场景的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SmsSceneEnum implements ArrayValuable<Integer> {

    /**
     * 会员用户 - 手机号登录。
     *
     * @since 1.0.0
     */
    MEMBER_LOGIN(1, "user-sms-login", "会员用户 - 手机号登陆"),
    /**
     * 会员用户 - 修改手机。
     *
     * @since 1.0.0
     */
    MEMBER_UPDATE_MOBILE(2, "user-update-mobile", "会员用户 - 修改手机"),
    /**
     * 会员用户 - 修改密码。
     *
     * @since 1.0.0
     */
    MEMBER_UPDATE_PASSWORD(3, "user-update-password", "会员用户 - 修改密码"),
    /**
     * 会员用户 - 忘记密码。
     *
     * @since 1.0.0
     */
    MEMBER_RESET_PASSWORD(4, "user-reset-password", "会员用户 - 忘记密码"),
    /**
     * 会员用户 - 手机号注册。
     *
     * @since 1.0.0
     */
    MEMBER_REGISTER(5, "user-sms-register", "会员用户 - 手机号注册"),

    /**
     * 后台用户 - 手机号登录。
     *
     * @since 1.0.0
     */
    ADMIN_MEMBER_LOGIN(21, "admin-sms-login", "后台用户 - 手机号登录"),
    /**
     * 后台用户 - 手机号注册。
     *
     * @since 1.0.0
     */
    ADMIN_MEMBER_REGISTER(22, "admin-sms-register", "后台用户 - 手机号注册"),
    /**
     * 后台用户 - 忘记密码。
     *
     * @since 1.0.0
     */
    ADMIN_MEMBER_RESET_PASSWORD(23, "admin-reset-password", "后台用户 - 忘记密码");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(SmsSceneEnum::getScene).toArray(Integer[]::new);

    /**
     * 验证场景的编号。
     *
     * @since 1.0.0
     */
    private final Integer scene;
    /**
     * 模版编码。
     *
     * @since 1.0.0
     */
    private final String templateCode;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private final String description;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    /**
     * 获取 CodeByScene 的值。
     *
     * @param scene 发送场景
     * @return CodeByScene 的值
     * @since 1.0.0
     */
    public static SmsSceneEnum getCodeByScene(Integer scene) {
        return ArrayUtil.firstMatch(sceneEnum -> sceneEnum.getScene().equals(scene),
                values());
    }

}
