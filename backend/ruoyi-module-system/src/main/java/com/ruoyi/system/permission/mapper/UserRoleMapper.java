package com.ruoyi.system.permission.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.system.permission.model.entity.UserRoleDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护用户角色记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface UserRoleMapper extends BaseMapperX<UserRoleDO> {

    /**
     * 按用户编号查询记录列表。
     *
     * @param userId 用户编号
     * @return 用户和角色关联列表
     * @since 1.0.0
     */
    default List<UserRoleDO> selectListByUserId(Long userId) {
        return selectList(UserRoleDO::getUserId, userId);
    }

    /**
     * 按用户编号和角色编号集合删除记录列表。
     *
     * @param userId 用户编号
     * @param roleIds 角色编号集合
     * @since 1.0.0
     */
    default void deleteListByUserIdAndRoleIdIds(Long userId, Collection<Long> roleIds) {
        delete(new LambdaQueryWrapper<UserRoleDO>()
                .eq(UserRoleDO::getUserId, userId)
                .in(UserRoleDO::getRoleId, roleIds));
    }

    /**
     * 按用户编号删除记录列表。
     *
     * @param userId 用户编号
     * @since 1.0.0
     */
    default void deleteListByUserId(Long userId) {
        delete(new LambdaQueryWrapper<UserRoleDO>().eq(UserRoleDO::getUserId, userId));
    }

    /**
     * 按角色编号删除记录列表。
     *
     * @param roleId 角色编号
     * @since 1.0.0
     */
    default void deleteListByRoleId(Long roleId) {
        delete(new LambdaQueryWrapper<UserRoleDO>().eq(UserRoleDO::getRoleId, roleId));
    }

    /**
     * 按角色编号集合查询记录列表。
     *
     * @param roleIds 角色编号集合
     * @return 用户和角色关联列表
     * @since 1.0.0
     */
    default List<UserRoleDO> selectListByRoleIds(Collection<Long> roleIds) {
        return selectList(UserRoleDO::getRoleId, roleIds);
    }

}
