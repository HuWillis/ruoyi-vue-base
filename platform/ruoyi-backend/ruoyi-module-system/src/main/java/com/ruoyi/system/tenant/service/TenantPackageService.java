package com.ruoyi.system.tenant.service;

import com.ruoyi.common.exception.ServiceException;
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
     * 校验平台标准菜单和套餐名称后新建套餐。
     *
     * @param createReqVO 套餐名称、状态和标准菜单集合
     * @return 系统生成的套餐编号
     * @throws ServiceException 名称重复或菜单不存在
     * @since 1.0.0
     */
    Long createTenantPackage(@Valid TenantPackageSaveReqVO createReqVO);

    /**
     * 锁定套餐后比较菜单集合。仅当菜单变化时，逐租户同步角色授权。
     *
     * @param updateReqVO 套餐编号和完整的新配置
     * @throws ServiceException 套餐不存在、名称重复、菜单无效或同步授权失败
     * @since 1.0.0
     */
    void updateTenantPackage(@Valid TenantPackageSaveReqVO updateReqVO);

    /**
     * 删除未绑定任何租户的套餐。
     *
     * @param id 套餐编号
     * @throws ServiceException 套餐不存在或仍被租户占用
     * @since 1.0.0
     */
    void deleteTenantPackage(Long id);

    /**
     * 批量删除未占用的套餐。先锁定已有套餐，再一次检查所有租户引用。
     *
     * @param ids 套餐编号，忽略重复和已不存在的编号，空集合不执行操作
     * @throws ServiceException 任一套餐仍被租户引用时整批不删除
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
     * 在租户创建或换套餐的事务中锁定目标套餐，避免授权初始化读到过期配置。
     *
     * @param id 目标套餐编号
     * @return 已锁定且启用的套餐
     * @throws ServiceException 套餐不存在或已停用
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
