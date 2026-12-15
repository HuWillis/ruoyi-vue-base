package com.ruoyi.system.tenant.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 租户套餐服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantPackageService {

    /**
     * 创建租户套餐。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createTenantPackage(@Valid TenantPackageSaveReqVO createReqVO);

    /**
     * 更新租户套餐。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateTenantPackage(@Valid TenantPackageSaveReqVO updateReqVO);

    /**
     * 删除租户套餐。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteTenantPackage(Long id);

    /**
     * 批量删除租户套餐。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteTenantPackageList(List<Long> ids);

    /**
     * 获取租户套餐。
     *
     * @param id 编号
     * @return 租户套餐
     * @since 1.0.0
     */
    TenantPackageDO getTenantPackage(Long id);

    /**
     * 获取租户套餐分页。
     *
     * @param pageReqVO 分页查询
     * @return 租户套餐分页
     * @since 1.0.0
     */
    PageResult<TenantPackageDO> getTenantPackagePage(TenantPackagePageReqVO pageReqVO);

    /**
     * 校验租户套餐。
     *
     * @param id 编号
     * @return 租户套餐
     * @since 1.0.0
     */
    TenantPackageDO validTenantPackage(Long id);

    /**
     * 获取指定状态的租户套餐列表。
     *
     * @param status 状态
     * @return 租户套餐
     * @since 1.0.0
     */
    List<TenantPackageDO> getTenantPackageListByStatus(Integer status);

}
