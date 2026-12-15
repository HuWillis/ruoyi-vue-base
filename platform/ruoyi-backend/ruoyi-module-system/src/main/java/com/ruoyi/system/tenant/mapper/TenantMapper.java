package com.ruoyi.system.tenant.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.mybatis.core.util.MyBatisUtils;
import com.ruoyi.system.tenant.model.vo.TenantPageReqVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护租户记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface TenantMapper extends BaseMapperX<TenantDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端租户分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<TenantDO> selectPage(TenantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TenantDO::getTenantId));
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default TenantDO selectByName(String name) {
        return selectOne(TenantDO::getName, name);
    }

    /**
     * 按网站地址查询记录列表。
     *
     * @param website 网站地址
     * @return 租户列表
     * @since 1.0.0
     */
    default List<TenantDO> selectListByWebsite(String website) {
        return selectList(new LambdaQueryWrapperX<TenantDO>()
                .apply(MyBatisUtils.findInSet("websites"), website));
    }

    /**
     * 按套餐编号统计记录数。
     *
     * @param packageId 租户套餐编号
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default Long selectCountByPackageId(Long packageId) {
        return selectCount(TenantDO::getPackageId, packageId);
    }

    /**
     * 按套餐编号查询记录列表。
     *
     * @param packageId 租户套餐编号
     * @return 租户列表
     * @since 1.0.0
     */
    default List<TenantDO> selectListByPackageId(Long packageId) {
        return selectList(TenantDO::getPackageId, packageId);
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 租户列表
     * @since 1.0.0
     */
    default List<TenantDO> selectListByStatus(Integer status) {
        return selectList(TenantDO::getStatus, status);
    }

}
