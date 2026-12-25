package com.ruoyi.system.permission.service;

import com.ruoyi.common.exception.ServiceException;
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
     * 系统租户维护标准菜单，普通租户只能在套餐允许的范围内新增导航。
     *
     * @param createReqVO 新菜单的父级、类型和展示配置
     * @return 新建的菜单或租户导航编号
     * @throws ServiceException 上级无效、同级重名或菜单配置不符合当前租户的限制
     * @since 1.0.0
     */
    Long createMenu(MenuSaveVO createReqVO);

    /**
     * 在当前租户的写事务中校验上级再保存。普通租户修改标准菜单时只能覆盖展示属性。
     *
     * @param updateReqVO 菜单编号和修改后的配置
     * @throws ServiceException 菜单不存在、上级无效、出现环路、将有下级的菜单改为按钮或修改超出可维护范围
     * @since 1.0.0
     */
    void updateMenu(MenuSaveVO updateReqVO);

    /**
     * 移除菜单并撤销相关角色授权。
     *
     * @param id 当前可维护的菜单编号
     * @throws ServiceException 菜单不存在、仍有下级或不属于本租户可删除的导航
     * @since 1.0.0
     */
    void deleteMenu(Long id);

    /**
     * 在同一事务内删除菜单和关联的角色授权，某项校验失败时整批回滚。
     *
     * @param ids 当前可维护的菜单编号
     * @throws ServiceException 存在仍有下级的菜单或不可删除的租户导航
     * @since 1.0.0
     */
    void deleteMenuList(List<Long> ids);

    /**
     * 读取当前运行模式开放的标准菜单，供平台管理及套餐筛选使用。
     *
     * @return 包含停用项的标准菜单列表，不含租户自建导航
     * @since 1.0.0
     */
    List<MenuDO> getMenuList();

    /**
     * 先应用套餐，再合并租户展示配置和自建导航，最后按名称及状态筛选。
     *
     * @param reqVO 查询条件，不需过滤时传空请求对象
     * @return 当前租户的菜单列表，尚未按角色授权和上级启停状态过滤
     * @since 1.0.0
     */
    List<MenuDO> getMenuListByTenant(MenuListReqVO reqVO);

    /**
     * 从根节点向下保留连续启用的分支。停用、断链和环路均不会出现在结果中。
     *
     * @param list 当前可访问范围内的菜单，需同时包含上级
     * @return 顺序与输入一致的有效菜单，空输入返回空列表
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
     * 按权限标识读取候选菜单，不能单凭缓存命中授予操作权限。
     *
     * @param permission 按钮或菜单绑定的权限标识
     * @return 匹配的菜单编号，可能包含套餐外或已停用的菜单，未命中时为空列表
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
