package com.ruoyi.system.permission.service;

import com.ruoyi.system.permission.api.PermissionApi;

import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.service.PermissionService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Set;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;

/**
 * 权限跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class PermissionApiImpl implements PermissionApi {

    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<Long> getUserRoleIdListByRoleIds(Collection<Long> roleIds) {
        return permissionService.getUserRoleIdListByRoleId(roleIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<String> getEnabledUserRoleCodeList(Long userId) {
        return convertSet(permissionService.getEnableUserRoleListByUserIdFromCache(userId), RoleDO::getCode);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean hasAnyPermissions(Long userId, String... permissions) {
        return permissionService.hasAnyPermissions(userId, permissions);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean hasAnyRoles(Long userId, String... roles) {
        return permissionService.hasAnyRoles(userId, roles);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DeptDataPermissionRespDTO getDeptDataPermission(Long userId) {
        return permissionService.getDeptDataPermission(userId);
    }

}
