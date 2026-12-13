package com.ruoyi.system.permission.service;

import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.vo.menu.MenuSaveVO;
import com.ruoyi.system.permission.model.entity.MenuDO;

import java.util.Collection;
import java.util.List;

/**
 * 菜单服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface MenuService {

    /**
     * 创建菜单。
     *
     * @param createReqVO 菜单信息
     * @return 创建出来的菜单编号
     * @since 1.0.0
     */
    Long createMenu(MenuSaveVO createReqVO);

    /**
     * 更新菜单。
     *
     * @param updateReqVO 菜单信息
     * @since 1.0.0
     */
    void updateMenu(MenuSaveVO updateReqVO);

    /**
     * 删除菜单。
     *
     * @param id 菜单编号
     * @since 1.0.0
     */
    void deleteMenu(Long id);

    /**
     * 批量删除菜单。
     *
     * @param ids 菜单编号数组
     * @since 1.0.0
     */
    void deleteMenuList(List<Long> ids);

    /**
     * 获取所有菜单列表。
     *
     * @return 菜单列表
     * @since 1.0.0
     */
    List<MenuDO> getMenuList();

    /**
     * 基于租户，筛选菜单列表。
     * <p>
     * 超级管理员或当前租户为系统租户时，不按租户套餐过滤
     *
     * @param reqVO 筛选条件请求 VO
     * @return 菜单列表
     * @since 1.0.0
     */
    List<MenuDO> getMenuListByTenant(MenuListReqVO reqVO);

    /**
     * 过滤掉关闭的菜单及其子菜单。
     *
     * @param list 菜单列表
     * @return 过滤后的菜单列表
     * @since 1.0.0
     */
    List<MenuDO> filterDisableMenus(List<MenuDO> list);

    /**
     * 筛选菜单列表。
     *
     * @param reqVO 筛选条件请求 VO
     * @return 菜单列表
     * @since 1.0.0
     */
    List<MenuDO> getMenuList(MenuListReqVO reqVO);

    /**
     * 获取权限对应的菜单编号数组。
     *
     * @param permission 权限标识
     * @return 数组
     * @since 1.0.0
     */
    List<Long> getMenuIdListByPermissionFromCache(String permission);

    /**
     * 获取菜单。
     *
     * @param id 菜单编号
     * @return 菜单
     * @since 1.0.0
     */
    MenuDO getMenu(Long id);

    /**
     * 获取菜单数组。
     *
     * @param ids 菜单编号数组
     * @return 菜单数组
     * @since 1.0.0
     */
    List<MenuDO> getMenuList(Collection<Long> ids);

}
