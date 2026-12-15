package com.ruoyi.system.dept.service;

import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.dept.model.vo.DeptListReqVO;
import com.ruoyi.system.dept.model.vo.DeptSaveReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;

import java.util.*;

/**
 * 部门服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DeptService {

    /**
     * 创建部门。
     *
     * @param createReqVO 部门信息
     * @return 部门编号
     * @since 1.0.0
     */
    Long createDept(DeptSaveReqVO createReqVO);

    /**
     * 更新部门。
     *
     * @param updateReqVO 部门信息
     * @since 1.0.0
     */
    void updateDept(DeptSaveReqVO updateReqVO);

    /**
     * 删除部门。
     *
     * @param id 部门编号
     * @since 1.0.0
     */
    void deleteDept(Long id);

    /**
     * 批量删除部门。
     *
     * @param ids 部门编号数组
     * @param userId 操作的用户编号，用于校验数据权限
     * @since 1.0.0
     */
    void deleteDeptList(List<Long> ids, Long userId);

    /**
     * 获取部门信息。
     *
     * @param id 部门编号
     * @return 部门信息
     * @since 1.0.0
     */
    DeptDO getDept(Long id);

    /**
     * 获取部门信息数组。
     *
     * @param ids 部门编号数组
     * @return 部门信息数组
     * @since 1.0.0
     */
    List<DeptDO> getDeptList(Collection<Long> ids);

    /**
     * 筛选部门列表。
     *
     * @param reqVO 筛选条件请求 VO
     * @return 部门列表
     * @since 1.0.0
     */
    List<DeptDO> getDeptList(DeptListReqVO reqVO);

    /**
     * 获取指定编号的部门 Map。
     *
     * @param ids 部门编号数组
     * @return 部门 Map
     * @since 1.0.0
     */
    default Map<Long, DeptDO> getDeptMap(Collection<Long> ids) {
        List<DeptDO> list = getDeptList(ids);
        return CollectionUtils.convertMap(list, DeptDO::getDeptId);
    }

    /**
     * 获取指定部门的所有子部门。
     *
     * @param id 部门编号
     * @return 子部门列表
     * @since 1.0.0
     */
    default List<DeptDO> getChildDeptList(Long id) {
        return getChildDeptList(Collections.singleton(id));
    }

    /**
     * 获取指定部门的所有子部门。
     *
     * @param ids 部门编号数组
     * @return 子部门列表
     * @since 1.0.0
     */
    List<DeptDO> getChildDeptList(Collection<Long> ids);

    /**
     * 获取指定部门的所有父部门。
     * <p>
     * 按直属父部门到根部门的顺序返回，不包含指定部门自身。
     *
     * @param id 部门编号
     * @return 父部门列表
     * @since 1.0.0
     */
    List<DeptDO> getParentDeptList(Long id);

    /**
     * 获取指定领导者的部门列表。
     *
     * @param id 领导者编号
     * @return 部门列表
     * @since 1.0.0
     */
    List<DeptDO> getDeptListByLeaderUserId(Long id);

    /**
     * 获取所有子部门，从缓存中。
     *
     * @param id 父部门编号
     * @return 子部门列表
     * @since 1.0.0
     */
    Set<Long> getChildDeptIdListFromCache(Long id);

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

}
