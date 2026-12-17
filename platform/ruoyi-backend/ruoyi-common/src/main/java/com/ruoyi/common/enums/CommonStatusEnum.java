package com.ruoyi.common.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.ObjUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通用状态枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "common_status", name = "系统状态",
        code = "status", label = "name")
public enum CommonStatusEnum implements ArrayValuable<Integer> {

    /**
     * 开启。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 1)
    ENABLE(0, "开启"),
    /**
     * 关闭。
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 2)
    DISABLE(1, "关闭");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(CommonStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态值。
     *
     * @since 1.0.0
     */
    private final Integer status;
    /**
     * 状态名。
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

    /**
     * 判断状态值是否为启用。
     *
     * @param status 状态
     * @return 状态值为启用时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isEnable(Integer status) {
        return ObjUtil.equal(ENABLE.status, status);
    }

    /**
     * 判断状态值是否为停用。
     *
     * @param status 状态
     * @return 状态值为停用时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isDisable(Integer status) {
        return ObjUtil.equal(DISABLE.status, status);
    }

}
