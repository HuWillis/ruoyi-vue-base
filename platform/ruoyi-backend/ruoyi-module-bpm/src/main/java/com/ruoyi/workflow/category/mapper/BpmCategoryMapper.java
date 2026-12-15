package com.ruoyi.workflow.category.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.workflow.category.model.vo.BpmCategoryPageReqVO;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * BPM 流程分类数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmCategoryMapper extends BaseMapperX<BpmCategoryDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端BPM 流程分类分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmCategoryDO> selectPage(BpmCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmCategoryDO>()
                .likeIfPresent(BpmCategoryDO::getName, reqVO.getName())
                .likeIfPresent(BpmCategoryDO::getCode, reqVO.getCode())
                .eqIfPresent(BpmCategoryDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BpmCategoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(BpmCategoryDO::getSort));
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default BpmCategoryDO selectByName(String name) {
        return selectOne(BpmCategoryDO::getName, name);
    }

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default BpmCategoryDO selectByCode(String code) {
        return selectOne(BpmCategoryDO::getCode, code);
    }

    /**
     * 按编码查询记录列表。
     *
     * @param codes 编码
     * @return BPM 流程分类列表
     * @since 1.0.0
     */
    default List<BpmCategoryDO> selectListByCode(Collection<String> codes) {
        return selectList(BpmCategoryDO::getCode, codes);
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return BPM 流程分类列表
     * @since 1.0.0
     */
    default List<BpmCategoryDO> selectListByStatus(Integer status) {
        return selectList(BpmCategoryDO::getStatus, status);
    }

}