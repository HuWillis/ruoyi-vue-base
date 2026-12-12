package com.ruoyi.system.dept.service;

import com.ruoyi.system.dept.api.DeptApi;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.service.DeptService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * 部门跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class DeptApiImpl implements DeptApi {

    /**
     * 部门服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptService deptService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DeptRespDTO getDept(Long id) {
        DeptDO dept = deptService.getDept(id);
        return BeanUtils.toBean(dept, DeptRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptRespDTO> getDeptList(Collection<Long> ids) {
        List<DeptDO> depts = deptService.getDeptList(ids);
        return BeanUtils.toBean(depts, DeptRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateDeptList(Collection<Long> ids) {
        deptService.validateDeptList(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptRespDTO> getChildDeptList(Collection<Long> ids) {
        List<DeptDO> childDepts = deptService.getChildDeptList(ids);
        return BeanUtils.toBean(childDepts, DeptRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptRespDTO> getParentDeptList(Long id) {
        List<DeptDO> parentDepts = deptService.getParentDeptList(id);
        return BeanUtils.toBean(parentDepts, DeptRespDTO.class);
    }

}
