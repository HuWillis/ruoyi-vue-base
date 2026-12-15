package com.ruoyi.system.permission.service;

import com.ruoyi.system.permission.api.RoleApi;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.permission.api.dto.RoleRespDTO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.service.RoleService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * 角色跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class RoleApiImpl implements RoleApi {

    /**
     * 角色服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleService roleService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validRoleList(Collection<Long> ids) {
        roleService.validateRoleList(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public RoleRespDTO getRole(Long id) {
        RoleDO role = roleService.getRole(id);
        return BeanUtils.toBean(role, RoleRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<RoleRespDTO> getRoleList(Collection<Long> ids) {
        List<RoleDO> list = roleService.getRoleList(ids);
        return BeanUtils.toBean(list, RoleRespDTO.class);
    }
}
