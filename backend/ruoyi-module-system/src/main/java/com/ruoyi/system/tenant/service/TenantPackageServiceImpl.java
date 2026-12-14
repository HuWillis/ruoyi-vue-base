package com.ruoyi.system.tenant.service;

import com.ruoyi.system.permission.mapper.MenuMapper;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MENU_NOT_EXISTS;
import java.util.Set;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.mapper.TenantPackageMapper;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 租户套餐服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class TenantPackageServiceImpl implements TenantPackageService {

    /**
     * 租户套餐数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantPackageMapper tenantPackageMapper;

    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 避免循环依赖的报错
    private TenantService tenantService;

    /**
     * 平台套餐可选择的标准菜单。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuMapper menuMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createTenantPackage(TenantPackageSaveReqVO createReqVO) {
        validatePlatformMenus(createReqVO.getMenuIds());
        // 校验套餐名是否重复
        validateTenantPackageNameUnique(null, createReqVO.getName());
        TenantPackageDO tenantPackage = BeanUtils.toBean(createReqVO, TenantPackageDO.class);
        tenantPackageMapper.insert(tenantPackage.setTenantPackageId(null));
        return tenantPackage.getTenantPackageId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    public void updateTenantPackage(TenantPackageSaveReqVO updateReqVO) {
        TenantPackageDO tenantPackage = validateTenantPackageExists(updateReqVO.getId());
        // 校验套餐名是否重复
        validateTenantPackageNameUnique(updateReqVO.getId(), updateReqVO.getName());
        validatePlatformMenus(updateReqVO.getMenuIds());
        TenantPackageDO updateObj = BeanUtils.toBean(updateReqVO, TenantPackageDO.class);
        tenantPackageMapper.updateById(updateObj);
        // 如果菜单发生变化，则修改每个租户的菜单
        if (!CollUtil.isEqualList(tenantPackage.getMenuIds(), updateReqVO.getMenuIds())) {
            List<TenantDO> tenants = tenantService.getTenantListByPackageId(tenantPackage.getTenantPackageId());
            tenants.forEach(tenant -> tenantService.updateTenantRoleMenu(tenant.getTenantId(), updateReqVO.getMenuIds()));
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteTenantPackage(Long id) {
        validateTenantPackageExists(id);
        // 校验正在使用
        validateTenantUsed(id);
        tenantPackageMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteTenantPackageList(List<Long> ids) {
        // 1. 校验是否有租户正在使用该套餐
        for (Long id : ids) {
            if (tenantService.getTenantCountByPackageId(id) > 0) {
                throw exception(TENANT_PACKAGE_USED);
            }
        }

        // 2. 批量删除
        tenantPackageMapper.deleteByIds(ids);
    }

    /**
     * 校验租户套餐是否存在。
     *
     * @param id 编号
     * @return 租户套餐持久化对象
     * @since 1.0.0
     */
    private TenantPackageDO validateTenantPackageExists(Long id) {
        TenantPackageDO tenantPackage = tenantPackageMapper.selectById(id);
        if (tenantPackage == null) {
            throw exception(TENANT_PACKAGE_NOT_EXISTS);
        }
        return tenantPackage;
    }

    /**
     * 校验租户是否仍被使用。
     *
     * @param id 编号
     * @since 1.0.0
     */
    private void validateTenantUsed(Long id) {
        if (tenantService.getTenantCountByPackageId(id) > 0) {
            throw exception(TENANT_PACKAGE_USED);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public TenantPackageDO getTenantPackage(Long id) {
        return tenantPackageMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<TenantPackageDO> getTenantPackagePage(TenantPackagePageReqVO pageReqVO) {
        return tenantPackageMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public TenantPackageDO validTenantPackage(Long id) {
        TenantPackageDO tenantPackage = tenantPackageMapper.selectById(id);
        if (tenantPackage == null) {
            throw exception(TENANT_PACKAGE_NOT_EXISTS);
        }
        if (tenantPackage.getStatus().equals(CommonStatusEnum.DISABLE.getStatus())) {
            throw exception(TENANT_PACKAGE_DISABLE, tenantPackage.getName());
        }
        return tenantPackage;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<TenantPackageDO> getTenantPackageListByStatus(Integer status) {
        return tenantPackageMapper.selectListByStatus(status);
    }


    /**
     * 校验租户套餐名称是否唯一。
     *
     * @param id 编号
     * @param name 名称
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateTenantPackageNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        TenantPackageDO tenantPackage = tenantPackageMapper.selectByName(name);
        if (tenantPackage == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(TENANT_PACKAGE_NAME_DUPLICATE);
        }
        if (!tenantPackage.getTenantPackageId().equals(id)) {
            throw exception(TENANT_PACKAGE_NAME_DUPLICATE);
        }
    }

    /**
     * 套餐仅允许包含真实存在的平台菜单，禁止把某一租户的自建导航传播到其他租户。
     *
     * @param menuIds 租户套餐的标准菜单编号
     * @since 1.0.0
     */
    private void validatePlatformMenus(Set<Long> menuIds) {
        if (CollUtil.isNotEmpty(menuIds) && menuMapper.selectByIds(menuIds).size() != menuIds.size()) {
            throw exception(MENU_NOT_EXISTS);
        }
    }

}
