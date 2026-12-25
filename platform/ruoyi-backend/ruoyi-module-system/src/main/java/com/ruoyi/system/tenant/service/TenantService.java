package com.ruoyi.system.tenant.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.tenant.model.vo.TenantPageReqVO;
import com.ruoyi.system.tenant.model.vo.TenantSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.service.handler.TenantInfoHandler;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 租户服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantService {

    /**
     * 通过可用套餐创建租户，初始化字典、通知模板和管理员授权。
     *
     * @param createReqVO 租户和初始管理员信息，租户编号由服务端分配
     * @return 新租户编号
     * @throws ServiceException 套餐不可用、名称或域名被占用，或初始化管理员失败
     * @since 1.0.0
     */
    Long createTenant(@Valid TenantSaveReqVO createReqVO);

    /**
     * 更新普通租户，切换套餐时同步调整租户内的角色授权。
     *
     * @param updateReqVO 目标租户编号、新配置及目标套餐编号
     * @throws ServiceException 租户不存在、属于系统租户、套餐不可用、名称或域名被占用
     * @since 1.0.0
     */
    void updateTenant(@Valid TenantSaveReqVO updateReqVO);

    /**
     * 临时切换到指定租户同步角色授权，结束时恢复原租户上下文。
     *
     * @param tenantId 套餐变更影响的租户编号
     * @param menuIds 套餐允许的标准菜单编号，空集合表示回收全部标准菜单
     * @since 1.0.0
     */
    void updateTenantRoleMenu(Long tenantId, Set<Long> menuIds);

    /**
     * 逻辑删除指定的普通租户。
     *
     * @param id 要删除的租户编号
     * @throws ServiceException 租户不存在或为系统租户
     * @since 1.0.0
     */
    void deleteTenant(Long id);

    /**
     * 整批校验通过后逻辑删除租户。任何一条校验失败都保留整批记录。
     *
     * @param ids 租户编号，重复编号只处理一次，空列表不执行删除
     * @throws ServiceException 存在缺失编号或系统租户，按输入顺序报告首个错误
     * @since 1.0.0
     */
    void deleteTenantList(List<Long> ids);

    /**
     * 按平台租户编号查询，不按启停状态筛选。
     *
     * @param id 租户编号
     * @return 租户详情，不存在或已删除时返回 null
     * @since 1.0.0
     */
    TenantDO getTenant(Long id);

    /**
     * 获取租户分页。
     *
     * @param pageReqVO 分页查询
     * @return 租户分页
     * @since 1.0.0
     */
    PageResult<TenantDO> getTenantPage(TenantPageReqVO pageReqVO);

    /**
     * 获取名字对应的租户。
     *
     * @param name 租户名
     * @return 租户
     * @since 1.0.0
     */
    TenantDO getTenantByName(String name);

    /**
     * 获取域名对应的租户。
     *
     * @param website 域名
     * @return 租户
     * @since 1.0.0
     */
    TenantDO getTenantByWebsite(String website);

    /**
     * 统计绑定指定套餐且未删除的租户，包含已停用的租户。
     *
     * @param packageId 套餐编号
     * @return 占用套餐的租户数，无引用时为 0
     * @since 1.0.0
     */
    Long getTenantCountByPackageId(Long packageId);

    /**
     * 删除套餐前整批检查占用情况，停用的租户同样占用其套餐。
     *
     * @param packageIds 已锁定的套餐编号，空集合表示不检查任何套餐
     * @return 有任一未删除的租户仍绑定这些套餐时返回 true
     * @since 1.0.0
     */
    boolean hasTenantWithAnyPackage(Collection<Long> packageIds);

    /**
     * 获取使用指定套餐的租户数组。
     *
     * @param packageId 租户套餐编号
     * @return 租户数组
     * @since 1.0.0
     */
    List<TenantDO> getTenantListByPackageId(Long packageId);

    /**
     * 获取指定状态的租户列表。
     *
     * @param status 状态
     * @return 租户列表
     * @since 1.0.0
     */
    List<TenantDO> getTenantListByStatus(Integer status);

    /**
     * 多租户模式下先锁定当前租户，再执行账号额度等依赖即时数据的检查。关闭多租户时不执行回调。
     *
     * @param handler 当前写事务内的校验或处理逻辑
     * @throws ServiceException 当前租户不存在或业务校验未通过
     * @since 1.0.0
     */
    void handleTenantInfo(TenantInfoHandler handler);

    /**
     * 在写事务内锁定当前租户，再读取依赖整棵树或账号总量的约束。调用方提交或回滚时释放锁。
     *
     * @return 从当前租户上下文定位的租户，单租户模式下为系统租户
     * @throws NullPointerException 缺少租户上下文
     * @throws ServiceException 当前租户不存在
     * @since 1.0.0
     */
    TenantDO lockCurrentTenant();

    /**
     * 获取当前租户的套餐菜单范围。未启用多租户或处于系统租户时不限制标准菜单。
     *
     * @return 无套餐限制时返回空 Optional。普通租户返回只读快照，空集合表示未获授任何标准菜单
     * @throws NullPointerException 已开启多租户但缺少租户上下文
     * @throws ServiceException 当前租户不存在、绑定的套餐不存在或套餐缺少菜单配置
     * @since 1.0.0
     */
    Optional<Set<Long>> getCurrentPackageMenuIds();

    /**
     * 获取所有租户。
     *
     * @return 租户编号数组
     * @since 1.0.0
     */
    List<Long> getTenantIdList();

    /**
     * 校验租户是否合法。
     *
     * @param id 租户编号
     * @since 1.0.0
     */
    void validTenant(Long id);

    /**
     * 同步套餐前锁定仍在使用该套餐的租户。调用方已在同一事务内锁定套餐。
     *
     * @param packageId 套餐编号
     * @return 当前绑定的租户编号
     * @since 1.0.0
     */
    List<Long> lockTenantIdsByPackageId(Long packageId);

}
