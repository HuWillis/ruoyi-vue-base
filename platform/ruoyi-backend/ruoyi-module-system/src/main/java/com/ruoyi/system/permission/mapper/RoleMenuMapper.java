package com.ruoyi.system.permission.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.system.permission.model.entity.RoleMenuDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护角色菜单记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface RoleMenuMapper extends BaseMapperX<RoleMenuDO> {

    /**
     * 按角色编号查询记录列表。
     *
     * @param roleId 角色编号
     * @return 角色和菜单关联列表
     * @since 1.0.0
     */
    default List<RoleMenuDO> selectListByRoleId(Long roleId) {
        return selectList(RoleMenuDO::getRoleId, roleId);
    }

    /**
     * 按角色编号查询记录列表。
     *
     * @param roleIds 角色编号集合
     * @return 角色和菜单关联列表
     * @since 1.0.0
     */
    default List<RoleMenuDO> selectListByRoleId(Collection<Long> roleIds) {
        return selectList(RoleMenuDO::getRoleId, roleIds);
    }

    /**
     * 按菜单编号查询记录列表。
     *
     * @param menuId 菜单编号
     * @return 角色和菜单关联列表
     * @since 1.0.0
     */
    default List<RoleMenuDO> selectListByMenuId(Long menuId) {
        return selectList(RoleMenuDO::getMenuId, menuId);
    }

    /**
     * 按角色编号和菜单编号集合删除记录列表。
     *
     * @param roleId 角色编号
     * @param menuIds 菜单编号集合
     * @since 1.0.0
     */
    default void deleteListByRoleIdAndMenuIds(Long roleId, Collection<Long> menuIds) {
        delete(new LambdaQueryWrapper<RoleMenuDO>()
                .eq(RoleMenuDO::getRoleId, roleId)
                .in(RoleMenuDO::getMenuId, menuIds));
    }

    /**
     * 按菜单编号删除记录列表。
     *
     * @param menuId 菜单编号
     * @since 1.0.0
     */
    default void deleteListByMenuId(Long menuId) {
        delete(new LambdaQueryWrapper<RoleMenuDO>().eq(RoleMenuDO::getMenuId, menuId));
    }

    /**
     * 按角色编号删除记录列表。
     *
     * @param roleId 角色编号
     * @since 1.0.0
     */
    default void deleteListByRoleId(Long roleId) {
        delete(new LambdaQueryWrapper<RoleMenuDO>().eq(RoleMenuDO::getRoleId, roleId));
    }

}
