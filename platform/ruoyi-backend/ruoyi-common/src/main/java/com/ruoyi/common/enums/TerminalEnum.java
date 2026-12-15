package com.ruoyi.common.enums;

import com.ruoyi.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * 终端的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Getter
public enum TerminalEnum implements ArrayValuable<Integer> {

    /**
     * 目的：在无法解析到 terminal 时，使用它。
     *
     * @since 1.0.0
     */
    UNKNOWN(0, "未知"),
    /**
     * 微信小程序。
     *
     * @since 1.0.0
     */
    WECHAT_MINI_PROGRAM(10, "微信小程序"),
    /**
     * 微信公众号。
     *
     * @since 1.0.0
     */
    WECHAT_WAP(11, "微信公众号"),
    /**
     * H5 网页。
     *
     * @since 1.0.0
     */
    H5(20, "H5 网页"),
    /**
     * 手机 App。
     *
     * @since 1.0.0
     */
    APP(31, "手机 App"),
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(TerminalEnum::getTerminal).toArray(Integer[]::new);

    /**
     * 终端。
     *
     * @since 1.0.0
     */
    private final Integer terminal;
    /**
     * 终端名。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }
}
