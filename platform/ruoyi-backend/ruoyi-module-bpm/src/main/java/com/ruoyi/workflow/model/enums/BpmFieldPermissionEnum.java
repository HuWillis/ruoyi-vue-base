package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BPM 表单权限的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmFieldPermissionEnum {

    /**
     * 只读。
     *
     * @since 1.0.0
     */
    READ(1, "只读"),
    /**
     * 可编辑。
     *
     * @since 1.0.0
     */
    WRITE(2, "可编辑"),
    /**
     * 隐藏。
     *
     * @since 1.0.0
     */
    NONE(3, "隐藏");

    /**
     * 权限。
     *
     * @since 1.0.0
     */
    private final Integer permission;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param permission 权限标识
     * @return BPM 表单权限的枚举
     * @since 1.0.0
     */
    public static BpmFieldPermissionEnum valueOf(Integer permission) {
        return ArrayUtil.firstMatch(item -> item.getPermission().equals(permission), values());
    }

}
