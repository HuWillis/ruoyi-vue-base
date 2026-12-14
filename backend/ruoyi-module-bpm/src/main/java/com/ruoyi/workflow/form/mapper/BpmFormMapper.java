package com.ruoyi.workflow.form.mapper;


import com.ruoyi.workflow.form.model.vo.BpmFormPageReqVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.QueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 动态表单数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmFormMapper extends BaseMapperX<BpmFormDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端动态表单分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmFormDO> selectPage(BpmFormPageReqVO reqVO) {
        return selectPage(reqVO, new QueryWrapperX<BpmFormDO>()
                .likeIfPresent("name", reqVO.getName())
                .orderByDesc("form_id"));
    }

}
