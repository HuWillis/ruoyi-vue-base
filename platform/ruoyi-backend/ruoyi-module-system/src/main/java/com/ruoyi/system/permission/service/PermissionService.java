package com.ruoyi.system.permission.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.system.permission.model.entity.RoleDO;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static java.util.Collections.singleton;

/**
 * 在当前租户内维护用户、角色和菜单的授权关系。功能权限按角色并集判断，数据范围单独计算。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface PermissionService {

    /**
     * 检查用户是否拥有至少一个权限标识。启用的超级管理员直接通过，普通角色还需命中当前有效菜单。
     *
     * @param userId 当前租户的用户编号
     * @param permissions 待检查的权限标识，null 或空数组表示未要求功能权限
     * @return 未指定权限或命中任一权限时返回 true。指定权限但缺失多租户上下文时返回 false
     * @since 1.0.0
     */
    boolean hasAnyPermissions(Long userId, String... permissions);

    /**
     * 按启用角色的编码判断身份，超级管理员也需要匹配指定编码。
     *
     * @param userId 当前租户的用户编号
     * @param roles 候选角色编码，null 或空数组表示未限制角色
     * @return 未限制角色或至少命中一个编码时返回 true。指定角色但缺失多租户上下文时返回 false
     * @since 1.0.0
     */
    boolean hasAnyRoles(Long userId, String... roles);

    // ========== 角色-菜单的相关方法  ==========

    /**
     * 按完整选择替换角色的菜单授权。单租户模式保留管理界面隐藏的租户管理授权。
     *
     * @param roleId 当前租户的角色编号
     * @param menuIds 希望保留的可编辑菜单编号，null 或空集合清空可编辑部分
     * @throws ServiceException 角色不存在，或提交的菜单超出当前可分配范围
     * @since 1.0.0
     */
    void assignRoleMenu(Long roleId, Set<Long> menuIds);

    /**
     * 切换套餐后同步当前租户的角色。租户管理员获得全部套餐菜单，普通角色只保留仍在套餐内的原授权。
     * 各角色原有的租户导航授权分别保留。
     *
     * @param menuIds 新套餐的标准菜单编号，空集合表示移除标准菜单授权
     * @throws ServiceException 传入了当前租户不可用的标准菜单或自建导航
     * @since 1.0.0
     */
    void syncTenantRoleMenus(Set<Long> menuIds);

    /**
     * 角色删除后清理成员关系和菜单授权，同时失效相关缓存。
     *
     * @param roleId 已删除的角色编号
     * @since 1.0.0
     */
    void processRoleDeleted(Long roleId);

    /**
     * 清理菜单关联的角色授权并失效该菜单的角色缓存。
     *
     * @param menuId 已删除的菜单编号
     * @since 1.0.0
     */
    void processMenuDeleted(Long menuId);

    /**
     * 在菜单删除事务中批量撤销当前租户的关联授权，只失效本批菜单的角色缓存。
     *
     * @param menuIds 已删除的菜单编号，空集合不做处理
     * @since 1.0.0
     */
    void processMenusDeleted(Set<Long> menuIds);

    /**
     * 读取角色的菜单授权，用于角色编辑时回显。
     *
     * @param roleId 当前租户的角色编号
     * @return 已授权的菜单编号，无授权时为空集合。超级管理员返回当前模式开放的标准菜单
     * @since 1.0.0
     */
    default Set<Long> getRoleMenuListByRoleId(Long roleId) {
        return getRoleMenuListByRoleId(singleton(roleId));
    }

    /**
     * 合并多个角色的菜单授权，调用方在构造导航时还需过滤套餐和停用分支。
     *
     * @param roleIds 当前租户的角色编号，空集合不查询菜单
     * @return 菜单编号并集，含超级管理员时返回当前模式开放的标准菜单
     * @since 1.0.0
     */
    Set<Long> getRoleMenuListByRoleId(Collection<Long> roleIds);

    /**
     * 按菜单编号读取角色授权缓存。命中仅表示存在关联，不能替代菜单启停检查。
     *
     * @param menuId 菜单编号
     * @return 关联的角色编号，未分配时为空集合
     * @since 1.0.0
     */
    Set<Long> getMenuRoleIdListByMenuIdFromCache(Long menuId);

    // ========== 用户-角色的相关方法  ==========

    /**
     * 用完整选择替换用户的角色。等待同一用户的上次保存提交后再计算差集，未变的关联保留原编号。
     *
     * @param userId 当前操作者可管理的用户编号
     * @param roleIds 希望保留的启用角色编号，null 或空集合表示解除所有角色
     * @throws ServiceException 用户不可见或已停用，或任一角色不存在或已停用。失败时保留原授权
     * @since 1.0.0
     */
    void assignUserRole(Long userId, Set<Long> roleIds);

    /**
     * 删除用户后移除其全部角色关系并失效用户角色缓存。
     *
     * @param userId 已删除的用户编号
     * @since 1.0.0
     */
    void processUserDeleted(Long userId);

    /**
     * 按角色反查成员，用于按角色筛选用户。
     *
     * @param roleIds 当前租户的角色编号
     * @return 拥有任一指定角色的用户编号，找不到成员时返回空集合
     * @since 1.0.0
     */
    Set<Long> getUserRoleIdListByRoleId(Collection<Long> roleIds);

    /**
     * 读取用户的原始角色关系，供保存时计算增删差集。
     *
     * @param userId 用户编号
     * @return 已关联的角色编号，包含停用角色。未分配时返回空集合
     * @since 1.0.0
     */
    Set<Long> getUserRoleIdListByUserId(Long userId);

    /**
     * 读取用户角色关系缓存，角色状态需另行检查。
     *
     * @param userId 用户编号
     * @return 已关联的角色编号，未分配时返回空集合
     * @since 1.0.0
     */
    Set<Long> getUserRoleIdListByUserIdFromCache(Long userId);

    /**
     * 从用户角色和角色详情缓存中提取有效角色，不改动缓存返回的集合。
     *
     * @param userId 用户编号
     * @return 当前仍启用的角色，用户无角色或角色全部停用时为空列表
     * @since 1.0.0
     */
    List<RoleDO> getEnableUserRoleListByUserIdFromCache(Long userId);

    // ========== 用户-部门的相关方法  ==========

    /**
     * 保存角色的数据范围，提交的部门必须在当前操作者的可见范围内且已启用。
     *
     * @param roleId 当前租户的角色编号
     * @param dataScope 数据范围编码，见 {@link com.ruoyi.system.permission.model.enums.DataScopeEnum}
     * @param dataScopeDeptIds 自定义部门编号，未指定时可为空
     * @throws ServiceException 角色或所选部门不可用
     * @since 1.0.0
     */
    void assignRoleDataScope(Long roleId, Integer dataScope, Set<Long> dataScopeDeptIds);

    /**
     * 合并启用角色的数据范围。自定义范围包含本人所在部门，未分配部门时仍保留显式指定的部门。
     *
     * @param userId 需要计算可见范围的用户编号
     * @return 全部数据标志、本人标志和可见部门集合。没有启用角色时仅允许查看本人数据
     * @since 1.0.0
     */
    DeptDataPermissionRespDTO getDeptDataPermission(Long userId);

}
