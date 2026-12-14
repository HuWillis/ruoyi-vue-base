package com.ruoyi.workflow.expression.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionPageReqVO;
import com.ruoyi.workflow.expression.model.entity.BpmProcessExpressionDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * BPM 流程表达式数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmProcessExpressionMapper extends BaseMapperX<BpmProcessExpressionDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端BPM 流程表达式分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmProcessExpressionDO> selectPage(BpmProcessExpressionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmProcessExpressionDO>()
                .likeIfPresent(BpmProcessExpressionDO::getName, reqVO.getName())
                .eqIfPresent(BpmProcessExpressionDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BpmProcessExpressionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BpmProcessExpressionDO::getProcessExpressionId));
    }

}