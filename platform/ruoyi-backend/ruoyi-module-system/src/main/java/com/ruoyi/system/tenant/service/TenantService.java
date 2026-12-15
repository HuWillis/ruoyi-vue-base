package com.ruoyi.system.tenant.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.tenant.model.vo.TenantPageReqVO;
import com.ruoyi.system.tenant.model.vo.TenantSaveReqVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.service.handler.TenantInfoHandler;
import com.ruoyi.system.tenant.service.handler.TenantMenuHandler;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Set;

/**
 * 租户服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface TenantService {

    /**
     * 创建租户。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createTenant(@Valid TenantSaveReqVO createReqVO);

    /**
     * 更新租户。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateTenant(@Valid TenantSaveReqVO updateReqVO);

    /**
     * 更新租户的角色菜单。
     *
     * @param tenantId 租户编号
     * @param menuIds 菜单编号数组
     * @since 1.0.0
     */
    void updateTenantRoleMenu(Long tenantId, Set<Long> menuIds);

    /**
     * 删除租户。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteTenant(Long id);

    /**
     * 批量删除租户。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteTenantList(List<Long> ids);

    /**
     * 获取租户。
     *
     * @param id 编号
     * @return 租户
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
     * 获取使用指定套餐的租户数量。
     *
     * @param packageId 租户套餐编号
     * @return 租户数量
     * @since 1.0.0
     */
    Long getTenantCountByPackageId(Long packageId);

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
     * 进行租户的信息处理逻辑。
     * <p>
     * 其中，租户编号从 {@link TenantContextHolder} 上下文中获取
     *
     * @param handler 处理器
     * @since 1.0.0
     */
    void handleTenantInfo(TenantInfoHandler handler);

    /**
     * 进行租户的菜单处理逻辑。
     * <p>
     * 其中，租户编号从 {@link TenantContextHolder} 上下文中获取
     *
     * @param handler 处理器
     * @since 1.0.0
     */
    void handleTenantMenu(TenantMenuHandler handler);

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

}
