package com.ruoyi.system.permission.model.enums;

import com.ruoyi.common.util.object.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色标识枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum RoleCodeEnum {

    /**
     * 超级管理员。
     *
     * @since 1.0.0
     */
    SUPER_ADMIN("super_admin", "超级管理员"),
    /**
     * 租户管理员。
     *
     * @since 1.0.0
     */
    TENANT_ADMIN("tenant_admin", "租户管理员"),
    ;

    /**
     * 角色编码。
     *
     * @since 1.0.0
     */
    private final String code;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 判断是否为是否为超级管理员。
     *
     * @param code 编码
     * @return 符合“为超级管理员”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isSuperAdmin(String code) {
        return ObjectUtils.equalsAny(code, SUPER_ADMIN.getCode());
    }

}
