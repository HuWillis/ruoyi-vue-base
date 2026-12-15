package com.ruoyi.system.permission.service;

import org.springframework.beans.factory.annotation.Value;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.vo.menu.MenuSaveVO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.common.constants.RedisKeyConstants;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import com.ruoyi.system.tenant.service.TenantService;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.CollectionUtils.convertMap;
import static com.ruoyi.system.permission.model.entity.MenuDO.ID_ROOT;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 菜单服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Slf4j
public class MenuServiceImpl implements MenuService {

    /**
     * 菜单数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuMapper menuMapper;
    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;
    /**
     * 是否开放租户选择、租户管理和套餐管理。
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.tenant.enable:true}")
    private boolean tenantEnabled = true;

    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private TenantService tenantService;

    /**
     * 租户自定义导航与偏好。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantNavigationService navigation;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST, key = "#createReqVO.permission",
            condition = "#createReqVO.permission != null")
    public Long createMenu(MenuSaveVO createReqVO) {
        if (usesTenantNavigation()) {
            return navigation.save(createReqVO, getMenuListByTenant(new MenuListReqVO()), true);
        }
        createReqVO.setId(null);
        // 校验父菜单存在
        validateParentMenu(createReqVO.getParentId(), null);
        // 校验菜单（自己）
        validateMenuName(createReqVO.getParentId(), createReqVO.getName(), null);
        validateMenuComponentName(createReqVO.getComponentName(), null);

        MenuDO menu = BeanUtils.toBean(createReqVO, MenuDO.class);
        initMenuProperty(menu);
        menuMapper.insert(menu);
        return menu.getMenuId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为 permission 如果变更，涉及到新老两个 permission。直接清理，简单有效
    public void updateMenu(MenuSaveVO updateReqVO) {
        if (usesTenantNavigation()) {
            navigation.save(updateReqVO, getMenuListByTenant(new MenuListReqVO()), false);
            return;
        }
        // 校验更新的菜单是否存在
        if (menuMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(MENU_NOT_EXISTS);
        }
        // 校验父菜单存在
        validateParentMenu(updateReqVO.getParentId(), updateReqVO.getId());
        // 校验菜单（自己）
        validateMenuName(updateReqVO.getParentId(), updateReqVO.getName(), updateReqVO.getId());
        validateMenuComponentName(updateReqVO.getComponentName(), updateReqVO.getId());

        // 更新到数据库
        MenuDO updateObj = BeanUtils.toBean(updateReqVO, MenuDO.class);
        initMenuProperty(updateObj);
        menuMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为此时不知道 id 对应的 permission 是多少。直接清理，简单有效
    public void deleteMenu(Long id) {
        if (usesTenantNavigation()) {
            navigation.remove(id);
            permissionService.processMenuDeleted(id);
            return;
        }
        // 校验是否还有子菜单
        if (menuMapper.selectCountByParentId(id) > 0) {
            throw exception(MENU_EXISTS_CHILDREN);
        }
        // 校验删除的菜单是否存在
        if (menuMapper.selectById(id) == null) {
            throw exception(MENU_NOT_EXISTS);
        }
        // 标记删除
        menuMapper.deleteById(id);
        // 删除授予给角色的权限
        permissionService.processMenuDeleted(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为 Spring Cache 不支持按照 ids 批量删除
    public void deleteMenuList(List<Long> ids) {
        if (usesTenantNavigation()) {
            for (Long id : ids) {
                navigation.remove(id);
                permissionService.processMenuDeleted(id);
            }
            return;
        }
        // 校验是否还有子菜单
        ids.forEach(id -> {
            if (menuMapper.selectCountByParentId(id) > 0) {
                throw exception(MENU_EXISTS_CHILDREN);
            }
        });

        // 标记删除
        menuMapper.deleteByIds(ids);
        // 删除授予给角色的权限
        ids.forEach(id -> permissionService.processMenuDeleted(id));
    }

    /**
     * 单租户不展示租户和套餐管理入口。只过滤响应，不删除标准菜单或角色授权。
     *
     * @param menus 原始菜单
     * @return 当前运行模式开放的菜单
     * @since 1.0.0
     */
    private List<MenuDO> availableMenus(List<MenuDO> menus) {
        if (tenantEnabled) {
            return menus;
        }
        return menus.stream().filter(menu -> !("tenant".equals(menu.getPath()) && StrUtil.isBlank(menu.getComponent()))
                && !"system/tenant/index".equals(menu.getComponent())
                && !"system/tenantPackage/index".equals(menu.getComponent())
                && !StrUtil.startWithAny(menu.getPermission(), "system:tenant:", "system:tenant-package:"))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<MenuDO> getMenuList() {
        return availableMenus(menuMapper.selectList());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<MenuDO> getMenuListByTenant(MenuListReqVO reqVO) {
        List<MenuDO> standard = getMenuList();
        tenantService.handleTenantMenu(ids -> standard.removeIf(menu -> !ids.contains(menu.getMenuId())));
        List<MenuDO> menus = usesTenantNavigation() ? navigation.merge(standard) : standard;
        menus.removeIf(menu -> (reqVO.getStatus() != null && !reqVO.getStatus().equals(menu.getStatus()))
                || (StrUtil.isNotBlank(reqVO.getName()) && !StrUtil.containsIgnoreCase(menu.getName(), reqVO.getName())));
        return menus;
    }

    /**
     * 普通租户和被访问租户只允许操作自身导航。系统租户在自己的上下文维护标准菜单。
     *
     * @return 是否使用租户导航
     * @since 1.0.0
     */
    private boolean usesTenantNavigation() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (!tenantEnabled || tenantId == null) {
            return false;
        }
        TenantDO tenant = tenantService.getTenant(tenantId);
        return tenant == null || !TenantDO.PACKAGE_ID_SYSTEM.equals(tenant.getPackageId());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<MenuDO> filterDisableMenus(List<MenuDO> menuList) {
        if (CollUtil.isEmpty(menuList)){
            return Collections.emptyList();
        }
        Map<Long, MenuDO> menuMap = convertMap(menuList, MenuDO::getMenuId);

        // 遍历 menu 菜单，查找不是禁用的菜单，添加到 enabledMenus 结果
        List<MenuDO> enabledMenus = new ArrayList<>();
        Set<Long> disabledMenuCache = new HashSet<>(); // 存下递归搜索过被禁用的菜单，防止重复的搜索
        for (MenuDO menu : menuList) {
            if (isMenuDisabled(menu, menuMap, disabledMenuCache)) {
                continue;
            }
            enabledMenus.add(menu);
        }
        return enabledMenus;
    }

    /**
     * 判断是否为菜单停用。
     *
     * @param node 菜单持久化对象
     * @param menuMap 菜单映射表
     * @param disabledMenuCache 停用菜单缓存
     * @return 符合“菜单停用”条件时为 true，否则为 false
     * @since 1.0.0
     */
    private boolean isMenuDisabled(MenuDO node, Map<Long, MenuDO> menuMap, Set<Long> disabledMenuCache) {
        // 如果已经判定是禁用的节点，直接结束
        if (disabledMenuCache.contains(node.getMenuId())) {
            return true;
        }

        // 1. 先判断自身是否禁用
        if (CommonStatusEnum.isDisable(node.getStatus())) {
            disabledMenuCache.add(node.getMenuId());
            return true;
        }

        // 2. 遍历到 parentId 为根节点，则无需判断
        Long parentId = node.getParentId();
        if (ObjUtil.equal(parentId, ID_ROOT)) {
            return false;
        }

        // 3. 继续遍历 parent 节点
        MenuDO parent = menuMap.get(parentId);
        if (parent == null || isMenuDisabled(parent, menuMap, disabledMenuCache)) {
            disabledMenuCache.add(node.getMenuId());
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<MenuDO> getMenuList(MenuListReqVO reqVO) {
        return availableMenus(menuMapper.selectList(reqVO));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Cacheable(value = RedisKeyConstants.PERMISSION_MENU_ID_LIST, key = "#permission")
    public List<Long> getMenuIdListByPermissionFromCache(String permission) {
        List<MenuDO> menus = menuMapper.selectListByPermission(permission);
        return convertList(menus, MenuDO::getMenuId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public MenuDO getMenu(Long id) {
        if (usesTenantNavigation()) {
            return getMenuListByTenant(new MenuListReqVO()).stream().filter(menu -> menu.getMenuId().equals(id))
                    .findFirst().orElse(null);
        }
        return menuMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<MenuDO> getMenuList(Collection<Long> ids) {
        // 当 ids 为空时，返回一个空的实例对象
        if (CollUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        if (usesTenantNavigation()) {
            Set<Long> selected = new HashSet<>(ids);
            return getMenuListByTenant(new MenuListReqVO()).stream().filter(menu -> selected.contains(menu.getMenuId()))
                    .collect(java.util.stream.Collectors.toList());
        }
        // 分批查询，避免 Oracle 等数据库 IN 超过 1000 个时报错（ORA-01795），例如说超级管理员拥有全部菜单。相关案例：https://t.zsxq.com/tbf3q
        // 先去重，避免同一编号落在不同批次后被重复返回
        List<MenuDO> menus = new ArrayList<>(ids.size());
        CollUtil.split(new LinkedHashSet<>(ids), 1000).forEach(batchIds -> menus.addAll(menuMapper.selectByIds(batchIds)));
        return availableMenus(menus);
    }

    /**
     * 校验父菜单是否合法。
     *
     * <p>
     * 1. 不能设置自己为父菜单
     * 2. 父菜单不存在
     * 3. 父菜单必须是 {@link MenuTypeEnum#MENU} 菜单类型
     *
     * @param parentId 父菜单编号
     * @param childId 当前菜单编号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateParentMenu(Long parentId, Long childId) {
        if (parentId == null || ID_ROOT.equals(parentId)) {
            return;
        }
        // 不能设置自己为父菜单
        if (parentId.equals(childId)) {
            throw exception(MENU_PARENT_ERROR);
        }
        MenuDO menu = menuMapper.selectById(parentId);
        // 父菜单不存在
        if (menu == null) {
            throw exception(MENU_PARENT_NOT_EXISTS);
        }
        // 父菜单必须是目录或者菜单类型
        if (!MenuTypeEnum.DIR.getType().equals(menu.getType())
                && !MenuTypeEnum.MENU.getType().equals(menu.getType())) {
            throw exception(MENU_PARENT_NOT_DIR_OR_MENU);
        }
    }

    /**
     * 校验菜单是否合法。
     *
     * <p>
     * 1. 校验相同父菜单编号下，是否存在相同的菜单名
     *
     * @param parentId 父菜单编号
     * @param name 菜单名字
     * @param id 菜单编号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateMenuName(Long parentId, String name, Long id) {
        MenuDO menu = menuMapper.selectByParentIdAndName(parentId, name);
        if (menu == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜单
        if (id == null) {
            throw exception(MENU_NAME_DUPLICATE);
        }
        if (!menu.getMenuId().equals(id)) {
            throw exception(MENU_NAME_DUPLICATE);
        }
    }

    /**
     * 校验菜单组件名是否合法。
     *
     * @param componentName 组件名
     * @param id 菜单编号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateMenuComponentName(String componentName, Long id) {
        if (StrUtil.isBlank(componentName)) {
            return;
        }
        MenuDO menu = menuMapper.selectByComponentName(componentName);
        if (menu == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜单
        if (id == null) {
            throw exception(MENU_COMPONENT_NAME_DUPLICATE);
        }
        if (!menu.getMenuId().equals(id)) {
            throw exception(MENU_COMPONENT_NAME_DUPLICATE);
        }
    }

    /**
     * 初始化菜单的通用属性。
     *
     * <p>
     * 例如，只有目录或者菜单类型的菜单，才设置 icon
     *
     * @param menu 菜单
     * @since 1.0.0
     */
    private void initMenuProperty(MenuDO menu) {
        // 菜单为按钮类型时，无需 component、icon、path 属性，进行置空
        if (MenuTypeEnum.BUTTON.getType().equals(menu.getType())) {
            menu.setComponent("");
            menu.setComponentName("");
            menu.setIcon("");
            menu.setPath("");
        }
    }

}
