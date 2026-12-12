package com.ruoyi.framework.security.spi.permission;

import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;

/**
 * 权限跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface PermissionCommonApi {

    /**
     * 判断是否有权限，任一一个即可。
     *
     * @param userId 用户编号
     * @param permissions 权限
     * @return 是否
     * @since 1.0.0
     */
    boolean hasAnyPermissions(Long userId, String... permissions);

    /**
     * 判断是否有角色，任一一个即可。
     *
     * @param userId 用户编号
     * @param roles 角色数组
     * @return 是否
     * @since 1.0.0
     */
    boolean hasAnyRoles(Long userId, String... roles);

    /**
     * 获取登陆用户的部门数据权限。
     *
     * @param userId 用户编号
     * @return 部门数据权限
     * @since 1.0.0
     */
    DeptDataPermissionRespDTO getDeptDataPermission(Long userId);

}
