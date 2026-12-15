package com.ruoyi.system.permission.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.permission.model.vo.role.RolePageReqVO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护角色记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface RoleMapper extends BaseMapperX<RoleDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端角色分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<RoleDO> selectPage(RolePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RoleDO>()
                .likeIfPresent(RoleDO::getName, reqVO.getName())
                .likeIfPresent(RoleDO::getCode, reqVO.getCode())
                .eqIfPresent(RoleDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BaseDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(RoleDO::getSort));
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default RoleDO selectByName(String name) {
        return selectOne(RoleDO::getName, name);
    }

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default RoleDO selectByCode(String code) {
        return selectOne(RoleDO::getCode, code);
    }

    /**
     * 按状态查询记录列表。
     *
     * @param statuses 参与处理的元素集合
     * @return 角色列表
     * @since 1.0.0
     */
    default List<RoleDO> selectListByStatus(@Nullable Collection<Integer> statuses) {
        return selectList(RoleDO::getStatus, statuses);
    }

}
