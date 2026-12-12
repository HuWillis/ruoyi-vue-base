package com.ruoyi.system.permission.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护菜单记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface MenuMapper extends BaseMapperX<MenuDO> {

    /**
     * 按上级编号和名称查询记录。
     *
     * @param parentId 上级编号
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default MenuDO selectByParentIdAndName(Long parentId, String name) {
        return selectOne(MenuDO::getParentId, parentId, MenuDO::getName, name);
    }

    /**
     * 按上级编号统计记录数。
     *
     * @param parentId 上级编号
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default Long selectCountByParentId(Long parentId) {
        return selectCount(MenuDO::getParentId, parentId);
    }

    /**
     * 查询满足筛选条件的记录列表。
     *
     * @param reqVO 管理端菜单列表
     * @return 菜单列表
     * @since 1.0.0
     */
    default List<MenuDO> selectList(MenuListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<MenuDO>()
                .likeIfPresent(MenuDO::getName, reqVO.getName())
                .eqIfPresent(MenuDO::getStatus, reqVO.getStatus()));
    }

    /**
     * 按权限标识查询记录列表。
     *
     * @param permission 权限标识
     * @return 菜单列表
     * @since 1.0.0
     */
    default List<MenuDO> selectListByPermission(String permission) {
        return selectList(MenuDO::getPermission, permission);
    }

    /**
     * 按组件名称查询记录。
     *
     * @param componentName 组件名
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default MenuDO selectByComponentName(String componentName) {
        return selectOne(MenuDO::getComponentName, componentName);
    }

}
