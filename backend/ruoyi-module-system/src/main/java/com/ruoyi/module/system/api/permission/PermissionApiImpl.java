package com.ruoyi.module.system.api.permission;

import com.ruoyi.framework.common.biz.system.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.module.system.dal.dataobject.permission.RoleDO;
import com.ruoyi.module.system.service.permission.PermissionService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Set;

import static com.ruoyi.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 权限 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class PermissionApiImpl implements PermissionApi {

    @Resource
    private PermissionService permissionService;

    @Override
    public Set<Long> getUserRoleIdListByRoleIds(Collection<Long> roleIds) {
        return permissionService.getUserRoleIdListByRoleId(roleIds);
    }

    @Override
    public Set<String> getEnabledUserRoleCodeList(Long userId) {
        return convertSet(permissionService.getEnableUserRoleListByUserIdFromCache(userId), RoleDO::getCode);
    }

    @Override
    public boolean hasAnyPermissions(Long userId, String... permissions) {
        return permissionService.hasAnyPermissions(userId, permissions);
    }

    @Override
    public boolean hasAnyRoles(Long userId, String... roles) {
        return permissionService.hasAnyRoles(userId, roles);
    }

    @Override
    public DeptDataPermissionRespDTO getDeptDataPermission(Long userId) {
        return permissionService.getDeptDataPermission(userId);
    }

}
