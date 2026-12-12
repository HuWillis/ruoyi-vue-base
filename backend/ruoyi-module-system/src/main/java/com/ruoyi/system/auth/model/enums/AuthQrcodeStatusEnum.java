package com.ruoyi.system.auth.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 扫码登录状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum AuthQrcodeStatusEnum {

    /**
     * 等待手机确认。
     *
     * @since 1.0.0
     */
    WAITING(0),
    /**
     * 手机已确认，等待电脑领取。
     *
     * @since 1.0.0
     */
    CONFIRMED(1);

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
