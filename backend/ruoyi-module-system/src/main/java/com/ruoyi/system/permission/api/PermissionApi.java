package com.ruoyi.system.permission.api;

import com.ruoyi.framework.security.spi.permission.PermissionCommonApi;

import java.util.Collection;
import java.util.Set;

/**
 * 权限跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface PermissionApi extends PermissionCommonApi {

    /**
     * 获取拥有多个角色的用户编号集合。
     *
     * @param roleIds 角色编号集合
     * @return 用户编号集合
     * @since 1.0.0
     */
    Set<Long> getUserRoleIdListByRoleIds(Collection<Long> roleIds);

    /**
     * 获取用户拥有的、开启状态的角色标识集合。
     *
     * @param userId 用户编号
     * @return 角色标识集合
     * @since 1.0.0
     */
    Set<String> getEnabledUserRoleCodeList(Long userId);

}
