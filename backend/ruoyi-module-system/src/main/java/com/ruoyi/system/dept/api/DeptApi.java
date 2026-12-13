package com.ruoyi.system.dept.api;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 部门跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DeptApi {

    /**
     * 获取部门信息。
     *
     * @param id 部门编号
     * @return 部门信息
     * @since 1.0.0
     */
    DeptRespDTO getDept(Long id);

    /**
     * 获取部门信息数组。
     *
     * @param ids 部门编号数组
     * @return 部门信息数组
     * @since 1.0.0
     */
    List<DeptRespDTO> getDeptList(Collection<Long> ids);

    /**
     * 校验部门们是否有效。如下情况，视为无效：
     * <p>
     * 1. 部门编号不存在
     * 2. 部门被禁用
     *
     * @param ids 角色编号数组
     * @since 1.0.0
     */
    void validateDeptList(Collection<Long> ids);

    /**
     * 获取指定编号的部门 Map。
     *
     * @param ids 部门编号数组
     * @return 部门 Map
     * @since 1.0.0
     */
    default Map<Long, DeptRespDTO> getDeptMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<DeptRespDTO> list = getDeptList(ids);
        return CollectionUtils.convertMap(list, DeptRespDTO::getId);
    }

    /**
     * 获取指定部门的所有子部门。
     *
     * @param id 部门编号
     * @return 子部门列表
     * @since 1.0.0
     */
    default List<DeptRespDTO> getChildDeptList(Long id) {
        return getChildDeptList(Collections.singleton(id));
    }

    /**
     * 获取指定部门的所有子部门。
     *
     * @param ids 部门编号数组
     * @return 子部门列表
     * @since 1.0.0
     */
    List<DeptRespDTO> getChildDeptList(Collection<Long> ids);

    /**
     * 获取指定部门的所有父部门。
     * <p>
     * 按直属父部门到根部门的顺序返回，不包含指定部门自身。
     *
     * @param id 部门编号
     * @return 父部门列表
     * @since 1.0.0
     */
    List<DeptRespDTO> getParentDeptList(Long id);

}
