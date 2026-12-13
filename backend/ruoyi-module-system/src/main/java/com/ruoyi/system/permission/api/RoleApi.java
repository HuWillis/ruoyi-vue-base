package com.ruoyi.system.permission.api;

import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.permission.api.dto.RoleRespDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 角色跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface RoleApi {

    /**
     * 校验角色们是否有效。如下情况，视为无效：
     * <p>
     * 1. 角色编号不存在
     * 2. 角色被禁用
     *
     * @param ids 角色编号数组
     * @since 1.0.0
     */
    void validRoleList(Collection<Long> ids);

    /**
     * 获取角色信息。
     *
     * @param id 角色编号
     * @return 角色信息
     * @since 1.0.0
     */
    RoleRespDTO getRole(Long id);

    /**
     * 获取角色信息数组。
     *
     * @param ids 角色编号数组
     * @return 角色信息数组
     * @since 1.0.0
     */
    List<RoleRespDTO> getRoleList(Collection<Long> ids);

    /**
     * 获取指定编号的角色 Map。
     *
     * @param ids 角色编号数组
     * @return 角色 Map
     * @since 1.0.0
     */
    default Map<Long, RoleRespDTO> getRoleMap(Collection<Long> ids) {
        List<RoleRespDTO> list = getRoleList(ids);
        return CollectionUtils.convertMap(list, RoleRespDTO::getId);
    }

}
