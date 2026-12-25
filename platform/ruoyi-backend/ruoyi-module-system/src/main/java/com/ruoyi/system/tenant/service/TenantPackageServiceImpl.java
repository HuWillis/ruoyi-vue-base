package com.ruoyi.system.tenant.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.permission.mapper.MenuMapper;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.mapper.TenantPackageMapper;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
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
        // 等待上次保存提交，再比较菜单集合，避免恢复原套餐时漏掉授权同步。
        TenantPackageDO tenantPackage = lockPackage(updateReqVO.getId());
        validateTenantPackageNameUnique(updateReqVO.getId(), updateReqVO.getName());
        validatePlatformMenus(updateReqVO.getMenuIds());
        TenantPackageDO updateObj = BeanUtils.toBean(updateReqVO, TenantPackageDO.class);
        tenantPackageMapper.updateById(updateObj);
        if (!Objects.equals(tenantPackage.getMenuIds(), updateReqVO.getMenuIds())) {
            for (Long tenantId : tenantService.lockTenantIdsByPackageId(tenantPackage.getTenantPackageId())) {
                tenantService.updateTenantRoleMenu(tenantId, updateReqVO.getMenuIds());
            }
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional
    public void deleteTenantPackage(Long id) {
        lockPackage(id);
        if (tenantService.getTenantCountByPackageId(id) > 0) {
            throw exception(TENANT_PACKAGE_USED);
        }
        tenantPackageMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @DSTransactional
    public void deleteTenantPackageList(List<Long> ids) {
        List<TenantPackageDO> packages = tenantPackageMapper.selectListForUpdate(TenantPackageDO::getTenantPackageId, ids);
        if (packages.isEmpty()) {
            return;
        }
        // 只删除实际锁住且检查过的套餐，避免请求中的缺失编号在等待期间被新建。
        Set<Long> lockedIds = convertSet(packages, TenantPackageDO::getTenantPackageId);
        if (tenantService.hasTenantWithAnyPackage(lockedIds)) {
            throw exception(TENANT_PACKAGE_USED);
        }
        tenantPackageMapper.deleteByIds(lockedIds);
    }

    /**
     * 锁定套餐，使套餐修改、删除和租户绑定读取相同的当前版本。
     *
     * @param id 套餐编号
     * @return 当前事务锁定的套餐
     * @since 1.0.0
     */
    private TenantPackageDO lockPackage(Long id) {
        TenantPackageDO tenantPackage = tenantPackageMapper.selectOneForUpdate(TenantPackageDO::getTenantPackageId, id);
        if (tenantPackage == null) {
            throw exception(TENANT_PACKAGE_NOT_EXISTS);
        }
        return tenantPackage;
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
    @DSTransactional
    public TenantPackageDO validTenantPackage(Long id) {
        TenantPackageDO tenantPackage = lockPackage(id);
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
     * @param id 编辑中的套餐编号，新增时为 null
     * @param name 待保存的套餐名称
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateTenantPackageNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        TenantPackageDO tenantPackage = tenantPackageMapper.selectByName(name);
        if (tenantPackage != null && !Objects.equals(tenantPackage.getTenantPackageId(), id)) {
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
