package com.ruoyi.system.tenant.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护租户套餐记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface TenantPackageMapper extends BaseMapperX<TenantPackageDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端租户套餐分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<TenantPackageDO> selectPage(TenantPackagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TenantPackageDO>()
                .likeIfPresent(TenantPackageDO::getName, reqVO.getName())
                .eqIfPresent(TenantPackageDO::getStatus, reqVO.getStatus())
                .likeIfPresent(TenantPackageDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(TenantPackageDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TenantPackageDO::getTenantPackageId));
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 租户套餐列表
     * @since 1.0.0
     */
    default List<TenantPackageDO> selectListByStatus(Integer status) {
        return selectList(TenantPackageDO::getStatus, status);
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default TenantPackageDO selectByName(String name) {
        return selectOne(TenantPackageDO::getName, name);
    }
}
