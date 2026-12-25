package com.ruoyi.system.dept.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dept.model.vo.DeptListReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护部门记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface DeptMapper extends BaseMapperX<DeptDO> {

    /**
     * 查询满足筛选条件的记录列表。
     *
     * @param reqVO 管理端部门列表
     * @return 部门表列表
     * @since 1.0.0
     */
    default List<DeptDO> selectList(DeptListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<DeptDO>()
                .likeIfPresent(DeptDO::getName, reqVO.getName())
                .eqIfPresent(DeptDO::getStatus, reqVO.getStatus()));
    }

    /**
     * 按上级编号和名称查询记录。
     *
     * @param parentId 上级编号
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default DeptDO selectByParentIdAndName(Long parentId, String name) {
        return selectOne(DeptDO::getParentId, parentId, DeptDO::getName, name);
    }

    /**
     * 按上级编号统计记录数。
     *
     * @param parentId 上级编号
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default Long selectCountByParentId(Long parentId) {
        return selectCount(DeptDO::getParentId, parentId);
    }

    /**
     * 按上级编号查询记录列表。
     *
     * @param parentIds 父级编号集合
     * @return 部门表列表
     * @since 1.0.0
     */
    default List<DeptDO> selectListByParentId(Collection<Long> parentIds) {
        return selectList(DeptDO::getParentId, parentIds);
    }

    /**
     * 仅读取校验部门层级所需的两个编号，避免在写事务中逐级查询部门详情。
     *
     * @return 当前租户范围内未删除的部门与上级编号，没有记录时返回空列表
     * @since 1.0.0
     */
    default List<DeptDO> selectHierarchy() {
        return selectList(new LambdaQueryWrapperX<DeptDO>().select(DeptDO::getDeptId, DeptDO::getParentId));
    }

    /**
     * 按负责人用户编号查询记录列表。
     *
     * @param id 部门编号
     * @return 部门表列表
     * @since 1.0.0
     */
    default List<DeptDO> selectListByLeaderUserId(Long id) {
        return selectList(DeptDO::getLeaderUserId, id);
    }

    /**
     * 批量删除前检查任一节点是否仍有下级。
     *
     * @param ids 待删除编号
     * @return 存在下级时返回 true
     * @since 1.0.0
     */
    default boolean existsByParentIds(Collection<Long> ids) {
        return !ids.isEmpty() && exists(new LambdaQueryWrapperX<DeptDO>().in(DeptDO::getParentId, ids));
    }

}
