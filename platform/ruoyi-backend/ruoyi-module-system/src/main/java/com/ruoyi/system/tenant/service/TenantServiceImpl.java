package com.ruoyi.system.tenant.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.vo.role.RoleSaveReqVO;
import com.ruoyi.system.tenant.model.vo.TenantPageReqVO;
import com.ruoyi.system.tenant.model.vo.TenantSaveReqVO;
import com.ruoyi.system.tenant.convert.TenantConvert;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.mapper.TenantMapper;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.permission.model.enums.RoleTypeEnum;
import com.ruoyi.system.permission.service.MenuService;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.tenant.service.handler.TenantInfoHandler;
import com.ruoyi.system.tenant.service.handler.TenantMenuHandler;
import com.ruoyi.system.user.service.AdminUserService;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singleton;

/**
 * 租户服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class TenantServiceImpl implements TenantService {

    /**
     * 租户隔离和忽略路径配置。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 ruoyi.tenant.enable 配置项，可以关闭多租户的功能，所以这里只能不强制注入
    private TenantProperties tenantProperties;

    /**
     * 租户数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantMapper tenantMapper;

    /**
     * 租户套餐服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantPackageService tenantPackageService;
    /**
     * 后台用户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private AdminUserService userService;
    /**
     * 角色服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleService roleService;
    /**
     * 菜单服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuService menuService;
    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;

    /**
     * 租户开户所需的初始字典和通知模板。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantDefaultsInitializer defaultsInitializer;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Long> getTenantIdList() {
        return tenantMapper.selectListByStatus(CommonStatusEnum.ENABLE.getStatus()).stream()
                .filter(tenant -> tenant.getTenantId() > 0 && !DateUtils.isExpired(tenant.getExpireTime()))
                .map(TenantDO::getTenantId)
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validTenant(Long id) {
        TenantDO tenant = id == null || id <= 0 ? null : getTenant(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (tenant.getStatus().equals(CommonStatusEnum.DISABLE.getStatus())) {
            throw exception(TENANT_DISABLE, tenant.getName());
        }
        if (DateUtils.isExpired(tenant.getExpireTime())) {
            throw exception(TENANT_EXPIRE, tenant.getName());
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * 参见 <a href="https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/1154">zhijiantianya/ruoyi-vue-pro #1154</a> 说明。
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    @DataPermission(enable = false)
    public Long createTenant(TenantSaveReqVO createReqVO) {
        // 校验租户名称是否重复
        validTenantNameDuplicate(createReqVO.getName(), null);
        // 校验租户域名是否重复
        validTenantWebsiteDuplicate(createReqVO.getWebsites(), null);
        // 校验套餐被禁用
        TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(createReqVO.getPackageId());

        // 创建租户
        TenantDO tenant = BeanUtils.toBean(createReqVO, TenantDO.class);
        tenantMapper.insert(tenant.setTenantId(null));
        // 创建租户的管理员
        TenantUtils.execute(tenant.getTenantId(), () -> {
            defaultsInitializer.initialize();
            // 创建角色
            Long roleId = createRole(tenantPackage);
            // 创建用户，并分配角色
            Long userId = createUser(roleId, createReqVO);
            // 修改租户的管理员
            tenantMapper.updateById(new TenantDO().setTenantId(tenant.getTenantId()).setContactUserId(userId));
        });
        return tenant.getTenantId();
    }

    /**
     * 创建用户信息。
     *
     * @param roleId 角色编号
     * @param createReqVO 管理端租户创建/修改
     * @return 新建的用户编号
     * @since 1.0.0
     */
    private Long createUser(Long roleId, TenantSaveReqVO createReqVO) {
        // 创建用户
        Long userId = userService.createUser(TenantConvert.INSTANCE.convert02(createReqVO));
        // 分配角色
        permissionService.assignUserRole(userId, singleton(roleId));
        return userId;
    }

    /**
     * 创建角色。
     *
     * @param tenantPackage 租户套餐持久化对象
     * @return 新建的角色编号
     * @since 1.0.0
     */
    private Long createRole(TenantPackageDO tenantPackage) {
        // 创建角色
        RoleSaveReqVO reqVO = new RoleSaveReqVO();
        reqVO.setName(RoleCodeEnum.TENANT_ADMIN.getName()).setCode(RoleCodeEnum.TENANT_ADMIN.getCode())
                .setSort(0).setRemark("系统自动生成");
        Long roleId = roleService.createRole(reqVO, RoleTypeEnum.SYSTEM.getType());
        // 分配权限
        permissionService.assignRoleMenu(roleId, tenantPackage.getMenuIds());
        return roleId;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    public void updateTenant(TenantSaveReqVO updateReqVO) {
        TenantDO tenant = validateUpdateTenant(updateReqVO.getId());
        // 校验租户名称是否重复
        validTenantNameDuplicate(updateReqVO.getName(), updateReqVO.getId());
        // 校验租户域名是否重复
        validTenantWebsiteDuplicate(updateReqVO.getWebsites(), updateReqVO.getId());
        // 校验套餐被禁用
        TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(updateReqVO.getPackageId());

        // 更新租户
        TenantDO updateObj = BeanUtils.toBean(updateReqVO, TenantDO.class);
        tenantMapper.updateById(updateObj);
        // 如果套餐发生变化，则修改其角色的权限
        if (ObjectUtil.notEqual(tenant.getPackageId(), updateReqVO.getPackageId())) {
            updateTenantRoleMenu(tenant.getTenantId(), tenantPackage.getMenuIds());
        }
    }

    /**
     * 检查租户名称是否重复。
     *
     * @param name 名称
     * @param id 编号
     * @since 1.0.0
     */
    private void validTenantNameDuplicate(String name, Long id) {
        TenantDO tenant = tenantMapper.selectByName(name);
        if (tenant == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同名字的租户
        if (id == null) {
            throw exception(TENANT_NAME_DUPLICATE, name);
        }
        if (!tenant.getTenantId().equals(id)) {
            throw exception(TENANT_NAME_DUPLICATE, name);
        }
    }

    /**
     * 检查租户域名是否重复。
     *
     * @param websites 绑定域名数组
     * @param excludeId 校验时排除的当前记录编号
     * @since 1.0.0
     */
    private void validTenantWebsiteDuplicate(List<String> websites, Long excludeId) {
        if (CollUtil.isEmpty(websites)) {
            return;
        }
        websites.forEach(website -> {
            List<TenantDO> tenants = tenantMapper.selectListByWebsite(website);
            if (excludeId != null) {
                tenants.removeIf(tenant -> tenant.getTenantId().equals(excludeId));
            }
            if (CollUtil.isNotEmpty(tenants)) {
                throw exception(TENANT_WEBSITE_DUPLICATE, website);
            }
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional
    public void updateTenantRoleMenu(Long tenantId, Set<Long> menuIds) {
        TenantUtils.execute(tenantId, () -> {
            // 获得所有角色
            List<RoleDO> roles = roleService.getRoleList();
            roles.forEach(role -> Assert.isTrue(tenantId.equals(role.getTenantId()), "角色({}/{}) 租户不匹配",
                    role.getRoleId(), role.getTenantId(), tenantId)); // 兜底校验
            // 套餐只调整标准菜单，所有角色均保留自己原有且仍有效的自建导航授权。
            Set<Long> allowed = new HashSet<>(menuIds);
            allowed.addAll(CollectionUtils.convertSet(menuService.getMenuListByTenant(new MenuListReqVO()),
                    MenuDO::getMenuId, MenuDO::isTenantNavigation));
            for (RoleDO role : roles) {
                Set<Long> grants = new HashSet<>(permissionService.getRoleMenuListByRoleId(role.getRoleId()));
                grants.retainAll(allowed);
                if (Objects.equals(role.getCode(), RoleCodeEnum.TENANT_ADMIN.getCode())) {
                    grants.addAll(menuIds);
                }
                permissionService.assignRoleMenu(role.getRoleId(), grants);
                log.info("[updateTenantRoleMenu][角色({}/{}) 的权限修改为({})]", role.getRoleId(), tenantId, grants);
            }
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteTenant(Long id) {
        validateUpdateTenant(id);
        tenantMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteTenantList(List<Long> ids) {
        ids.forEach(this::validateUpdateTenant);

        // 2. 批量删除
        tenantMapper.deleteByIds(ids);
    }

    /**
     * 校验更新租户。
     *
     * @param id 编号
     * @return 租户持久化对象
     * @since 1.0.0
     */
    private TenantDO validateUpdateTenant(Long id) {
        TenantDO tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        // 内置租户，不允许删除
        if (isSystemTenant(tenant)) {
            throw exception(TENANT_CAN_NOT_UPDATE_SYSTEM);
        }
        return tenant;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public TenantDO getTenant(Long id) {
        return tenantMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<TenantDO> getTenantPage(TenantPageReqVO pageReqVO) {
        return tenantMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public TenantDO getTenantByName(String name) {
        return tenantMapper.selectByName(name);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public TenantDO getTenantByWebsite(String website) {
        List<TenantDO> tenants = tenantMapper.selectListByWebsite(website);
        return CollUtil.getFirst(tenants);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long getTenantCountByPackageId(Long packageId) {
        return tenantMapper.selectCountByPackageId(packageId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<TenantDO> getTenantListByPackageId(Long packageId) {
        return tenantMapper.selectListByPackageId(packageId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<TenantDO> getTenantListByStatus(Integer status) {
        return tenantMapper.selectListByStatus(status);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleTenantInfo(TenantInfoHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 创建、注册和导入在各自写事务内共用此入口，按租户串行检查账号额度。
        TenantDO tenant = tenantMapper.selectOneForUpdate(TenantDO::getTenantId, TenantContextHolder.getRequiredTenantId());
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        handler.handle(tenant);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void handleTenantMenu(TenantMenuHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 获得租户，然后获得菜单
        TenantDO tenant = getTenant(TenantContextHolder.getRequiredTenantId());
        Set<Long> menuIds;
        if (isSystemTenant(tenant)) { // 系统租户，菜单是全量的
            menuIds = CollectionUtils.convertSet(menuService.getMenuList(), MenuDO::getMenuId);
        } else {
            menuIds = tenantPackageService.getTenantPackage(tenant.getPackageId()).getMenuIds();
        }
        // 执行处理器
        handler.handle(menuIds);
    }

    /**
     * 判断是否为系统租户。
     *
     * @param tenant 租户持久化对象
     * @return 符合“系统租户”条件时为 true，否则为 false
     * @since 1.0.0
     */
    private static boolean isSystemTenant(TenantDO tenant) {
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

    /**
     * 判断是否为租户停用。
     *
     * @return 符合“租户停用”条件时为 true，否则为 false
     * @since 1.0.0
     */
    private boolean isTenantDisable() {
        return tenantProperties == null || Boolean.FALSE.equals(tenantProperties.getEnable());
    }

}
