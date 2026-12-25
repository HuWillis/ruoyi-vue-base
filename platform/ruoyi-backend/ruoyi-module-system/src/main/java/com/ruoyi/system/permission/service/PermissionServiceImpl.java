package com.ruoyi.system.permission.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.base.Suppliers;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.common.constants.RedisKeyConstants;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.permission.mapper.RoleMapper;
import com.ruoyi.system.permission.mapper.RoleMenuMapper;
import com.ruoyi.system.permission.mapper.UserRoleMapper;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.permission.model.entity.RoleMenuDO;
import com.ruoyi.system.permission.model.entity.UserRoleDO;
import com.ruoyi.system.permission.model.enums.DataScopeEnum;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.user.service.AdminUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.function.Supplier;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.ROLE_NOT_EXISTS;

/**
 * 按当前租户校验角色和菜单，按用户或角色串行保存授权，并合并各启用角色的数据范围。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Slf4j
public class PermissionServiceImpl implements PermissionService {

    /**
     * 默认启用多租户，鉴权需要租户上下文。关闭后仍校验菜单启停，并保留界面隐藏的授权。
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.tenant.enable:true}")
    private boolean tenantEnabled = true;

    /**
     * 角色菜单数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleMenuMapper roleMenuMapper;

    /** 使用与单条删除相同的租户隔离和事务感知缓存。 */
    @Resource
    private CacheManager cacheManager;

    /**
     * 锁定角色行，使首次分配菜单也能按角色串行保存。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleMapper roleMapper;

    /**
     * 用户角色数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 从角色详情缓存读取启用状态和数据范围。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleService roleService;
    /**
     * 提供当前租户获授的菜单及其上级启停状态。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuService menuService;
    /**
     * 计算本部门及下级的数据范围，校验自定义部门。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptService deptService;
    /**
     * 在授权前锁定目标用户，计算数据范围时读取所属部门。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserService userService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean hasAnyPermissions(Long userId, String... permissions) {
        if (ArrayUtil.isEmpty(permissions)) {
            return true;
        }

        // 多租户下不能在缺少租户身份时读取角色缓存，包括超级管理员的缓存。
        if (tenantEnabled && TenantContextHolder.getTenantId() == null) {
            return false;
        }
        List<RoleDO> roles = getEnableUserRoleListByUserIdFromCache(userId);
        if (CollUtil.isEmpty(roles)) {
            return false;
        }

        // 已加载的角色已经过启用状态过滤，无需再次逐个读取角色缓存。
        if (roles.stream().anyMatch(role -> RoleCodeEnum.isSuperAdmin(role.getCode()))) {
            return true;
        }
        Set<Long> roleIds = convertSet(roles, RoleDO::getRoleId);
        // 每次鉴权只在首次命中角色后加载一次有效菜单。不能跨请求缓存套餐及父级的启停状态。
        Supplier<Map<Long, MenuDO>> enabled = Suppliers.memoize(() -> CollectionUtils.convertMap(
                menuService.filterDisableMenus(menuService.getMenuListByTenant(new MenuListReqVO())), MenuDO::getMenuId));
        for (String permission : permissions) {
            if (hasPermission(roleIds, permission, enabled)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 角色授权与当前有效菜单必须指向同一个权限标识。
     *
     * @param roleIds 当前用户启用的角色
     * @param permission 单个权限标识
     * @param enabled 本次检查内共用的租户有效菜单
     * @return 角色是否拥有该权限
     * @since 1.0.0
     */
    private boolean hasPermission(Set<Long> roleIds, String permission, Supplier<Map<Long, MenuDO>> enabled) {
        List<Long> menuIds = menuService.getMenuIdListByPermissionFromCache(permission);
        for (Long menuId : CollUtil.emptyIfNull(menuIds)) {
            if (!CollUtil.containsAny(getSelf().getMenuRoleIdListByMenuIdFromCache(menuId), roleIds)) {
                continue;
            }
            MenuDO menu = enabled.get().get(menuId);
            if (menu != null && permission.equals(menu.getPermission())) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean hasAnyRoles(Long userId, String... roles) {
        if (ArrayUtil.isEmpty(roles)) {
            return true;
        }

        if (tenantEnabled && TenantContextHolder.getTenantId() == null) {
            return false;
        }
        Set<String> requested = new HashSet<>(Arrays.asList(roles));
        return getEnableUserRoleListByUserIdFromCache(userId).stream()
                .anyMatch(role -> requested.contains(role.getCode()));
    }

    // ========== 角色-菜单的相关方法  ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional
    @Caching(evict = {
            @CacheEvict(value = RedisKeyConstants.MENU_ROLE_ID_LIST, allEntries = true),
            @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST, allEntries = true)
    })
    public void assignRoleMenu(Long roleId, Set<Long> menuIds) {
        if (roleMapper.selectOneForUpdate(RoleDO::getRoleId, roleId) == null) {
            throw exception(ROLE_NOT_EXISTS);
        }
        Set<Long> requested = CollUtil.emptyIfNull(menuIds);
        // 第一次普通读在角色行锁之后。避免锁住空的关联范围，阻塞其他新角色的首次授权。
        List<RoleMenuDO> existing = roleMenuMapper.selectListByRoleId(roleId);
        if (!tenantEnabled || !requested.isEmpty()) {
            Set<Long> allowed = convertSet(menuService.getMenuListByTenant(new MenuListReqVO()), MenuDO::getMenuId);
            if (!allowed.containsAll(requested)) {
                throw exception(MENU_NOT_EXISTS);
            }
            // 单租户模式保留界面上不可编辑的租户管理授权。
            if (!tenantEnabled) {
                existing = CollectionUtils.filterList(existing, row -> allowed.contains(row.getMenuId()));
            }
        }
        replaceRoleMenus(existing, Collections.singletonMap(roleId, new HashSet<>(requested)));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional
    @Caching(evict = {
            @CacheEvict(value = RedisKeyConstants.MENU_ROLE_ID_LIST, allEntries = true),
            @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST, allEntries = true)
    })
    public void syncTenantRoleMenus(Set<Long> menuIds) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        List<RoleDO> roles = roleMapper.selectListForUpdate(new LambdaQueryWrapper<RoleDO>()
                .eq(RoleDO::getTenantId, tenantId).orderByAsc(RoleDO::getRoleId));
        if (roles.isEmpty()) {
            return;
        }
        List<MenuDO> menus = menuService.getMenuListByTenant(new MenuListReqVO());
        if (!convertSet(menus, MenuDO::getMenuId, menu -> !menu.isTenantNavigation()).containsAll(menuIds)) {
            throw exception(MENU_NOT_EXISTS);
        }
        Set<Long> allowed = convertSet(menus, MenuDO::getMenuId, MenuDO::isTenantNavigation);
        allowed.addAll(menuIds);

        // 租户管理员获得全部套餐菜单。普通角色只保留已授权且仍可用的菜单。
        Map<Long, Set<Long>> grants = new HashMap<>();
        for (RoleDO role : roles) {
            boolean admin = RoleCodeEnum.TENANT_ADMIN.getCode().equals(role.getCode());
            grants.put(role.getRoleId(), admin ? new HashSet<>(menuIds) : new HashSet<>());
        }
        List<RoleMenuDO> existing = roleMenuMapper.selectListForUpdate(RoleMenuDO::getRoleId, grants.keySet());
        for (RoleMenuDO row : existing) {
            if (allowed.contains(row.getMenuId())) {
                grants.get(row.getRoleId()).add(row.getMenuId());
            }
        }
        replaceRoleMenus(existing, grants);
    }

    /**
     * 扣除未变的授权后批量写入差集，保留原有授权的主键及审计时间。
     *
     * @param existing 锁定角色后读取的可编辑授权
     * @param pending 各角色需要保留的菜单，方法内会移除已有的编号
     * @since 1.0.0
     */
    private void replaceRoleMenus(List<RoleMenuDO> existing, Map<Long, Set<Long>> pending) {
        List<Long> removed = new ArrayList<>();
        for (RoleMenuDO row : existing) {
            if (!pending.get(row.getRoleId()).remove(row.getMenuId())) {
                removed.add(row.getRoleMenuId());
            }
        }
        List<RoleMenuDO> added = new ArrayList<>();
        pending.forEach((roleId, ids) -> ids.forEach(menuId -> added.add(
                new RoleMenuDO().setRoleId(roleId).setMenuId(menuId))));
        if (!removed.isEmpty()) {
            roleMenuMapper.deleteByIds(removed);
        }
        if (!added.isEmpty()) {
            roleMenuMapper.insertBatch(added);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    // 反向索引分别由菜单和用户编号定位，单凭角色编号无法逐项失效。
    @Caching(evict = {
            @CacheEvict(value = RedisKeyConstants.MENU_ROLE_ID_LIST, allEntries = true),
            @CacheEvict(value = RedisKeyConstants.USER_ROLE_ID_LIST, allEntries = true)
    })
    public void processRoleDeleted(Long roleId) {
        userRoleMapper.deleteListByRoleId(roleId);
        roleMenuMapper.deleteListByRoleId(roleId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @CacheEvict(value = RedisKeyConstants.MENU_ROLE_ID_LIST, key = "#menuId")
    public void processMenuDeleted(Long menuId) {
        roleMenuMapper.deleteListByMenuId(menuId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void processMenusDeleted(Set<Long> menuIds) {
        if (CollUtil.isEmpty(menuIds)) {
            return;
        }
        roleMenuMapper.deleteBatch(RoleMenuDO::getMenuId, menuIds);
        // Spring Cache 的单个注解无法逐键失效。事务感知缓存会将 evict 延迟到提交之后。
        Cache cache = Objects.requireNonNull(cacheManager.getCache(RedisKeyConstants.MENU_ROLE_ID_LIST));
        menuIds.forEach(cache::evict);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<Long> getRoleMenuListByRoleId(Collection<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptySet();
        }

        // 超级管理员可能没有显式的角色菜单关系。
        if (roleService.hasAnySuperAdmin(roleIds)) {
            return convertSet(menuService.getMenuList(), MenuDO::getMenuId);
        }
        return convertSet(roleMenuMapper.selectListByRoleId(roleIds), RoleMenuDO::getMenuId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Cacheable(value = RedisKeyConstants.MENU_ROLE_ID_LIST, key = "#menuId")
    public Set<Long> getMenuRoleIdListByMenuIdFromCache(Long menuId) {
        return convertSet(roleMenuMapper.selectListByMenuId(menuId), RoleMenuDO::getRoleId);
    }

    // ========== 用户-角色的相关方法  ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // 校验操作者的数据范围可能在锁住目标用户之前读取部门。等锁后必须能看到前一次提交的角色关系。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @CacheEvict(value = RedisKeyConstants.USER_ROLE_ID_LIST, key = "#userId")
    public void assignUserRole(Long userId, Set<Long> roleIds) {
        userService.lockEnabledUser(userId);
        roleService.validateRoleList(roleIds);
        // 只锁用户行，未分配过角色的不同用户可以并行完成首次授权。
        Set<Long> existing = getUserRoleIdListByUserId(userId);
        Set<Long> requested = CollUtil.emptyIfNull(roleIds);
        Set<Long> added = new HashSet<>(requested);
        added.removeAll(existing);
        Set<Long> removed = new HashSet<>(existing);
        removed.removeAll(requested);
        if (!added.isEmpty()) {
            userRoleMapper.insertBatch(CollectionUtils.convertList(added,
                    roleId -> new UserRoleDO().setUserId(userId).setRoleId(roleId)));
        }
        if (!removed.isEmpty()) {
            userRoleMapper.deleteListByUserIdAndRoleIdIds(userId, removed);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @CacheEvict(value = RedisKeyConstants.USER_ROLE_ID_LIST, key = "#userId")
    public void processUserDeleted(Long userId) {
        userRoleMapper.deleteListByUserId(userId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<Long> getUserRoleIdListByUserId(Long userId) {
        return convertSet(userRoleMapper.selectListByUserId(userId), UserRoleDO::getRoleId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Cacheable(value = RedisKeyConstants.USER_ROLE_ID_LIST, key = "#userId")
    public Set<Long> getUserRoleIdListByUserIdFromCache(Long userId) {
        return getUserRoleIdListByUserId(userId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Set<Long> getUserRoleIdListByRoleId(Collection<Long> roleIds) {
        return convertSet(userRoleMapper.selectListByRoleIds(roleIds), UserRoleDO::getUserId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<RoleDO> getEnableUserRoleListByUserIdFromCache(Long userId) {
        Set<Long> roleIds = getSelf().getUserRoleIdListByUserIdFromCache(userId);
        return CollectionUtils.filterList(roleService.getRoleListFromCache(roleIds),
                role -> CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus()));
    }

    // ========== 用户-部门的相关方法  ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void assignRoleDataScope(Long roleId, Integer dataScope, Set<Long> dataScopeDeptIds) {
        if (roleService.getRole(roleId) == null) {
            throw exception(ROLE_NOT_EXISTS);
        }
        if (CollUtil.isNotEmpty(dataScopeDeptIds)) {
            deptService.validateDeptList(dataScopeDeptIds);
        }
        roleService.updateRoleDataScope(roleId, dataScope, dataScopeDeptIds);
    }

    /**
     * {@inheritDoc}
     * <p>
     * 关闭数据权限，不然就会出现递归获取数据权限的问题。
     *
     * @since 1.0.0
     */
    @Override
    // 查询用户所属部门本身会触发数据权限计算。仅在计算范围时关闭该过滤，租户隔离仍然生效。
    @DataPermission(enable = false)
    public DeptDataPermissionRespDTO getDeptDataPermission(Long userId) {
        List<RoleDO> roles = getEnableUserRoleListByUserIdFromCache(userId);
        DeptDataPermissionRespDTO result = new DeptDataPermissionRespDTO();
        if (CollUtil.isEmpty(roles)) {
            return result.setSelf(true);
        }

        // 先合并角色范围，再查询所属部门。多个角色共享同一棵部门树，最多读取一次。
        boolean includeOwnDept = false;
        boolean includeChildren = false;
        for (RoleDO role : roles) {
            Integer scope = role.getDataScope();
            if (scope == null) {
                continue;
            }
            if (DataScopeEnum.ALL.getScope().equals(scope)) {
                result.setAll(true);
            } else if (DataScopeEnum.SELF.getScope().equals(scope)) {
                result.setSelf(true);
            } else if (DataScopeEnum.DEPT_CUSTOM.getScope().equals(scope)) {
                // 自定义范围同时包含本人所属部门，保留既有的用户查询语义。
                CollUtil.addAll(result.getDeptIds(), role.getDataScopeDeptIds());
                includeOwnDept = true;
            } else if (DataScopeEnum.DEPT_ONLY.getScope().equals(scope)) {
                includeOwnDept = true;
            } else if (DataScopeEnum.DEPT_AND_CHILD.getScope().equals(scope)) {
                includeChildren = true;
            } else {
                log.error("角色数据范围无法识别，roleId={}，dataScope={}", role.getRoleId(), scope);
            }
        }
        if (includeOwnDept || includeChildren) {
            Long deptId = userService.getUser(userId).getDeptId();
            // 未分配部门时保留自定义范围，不能用空编号读取下级部门缓存。
            if (deptId != null) {
                result.getDeptIds().add(deptId);
                if (includeChildren) {
                    result.getDeptIds().addAll(deptService.getChildDeptIdListFromCache(deptId));
                }
            }
        }
        return result;
    }

    /**
     * 同类内部读取授权也要经过 Spring 缓存拦截器。
     *
     * @return 当前权限服务的 Spring 代理
     * @since 1.0.0
     */
    private PermissionServiceImpl getSelf() {
        return SpringUtil.getBean(getClass());
    }

}
