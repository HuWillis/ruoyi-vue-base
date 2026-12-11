package com.ruoyi.workflow.expression.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionPageReqVO;
import com.ruoyi.workflow.expression.model.entity.BpmProcessExpressionDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * BPM 流程表达式 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface BpmProcessExpressionMapper extends BaseMapperX<BpmProcessExpressionDO> {

    default PageResult<BpmProcessExpressionDO> selectPage(BpmProcessExpressionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmProcessExpressionDO>()
                .likeIfPresent(BpmProcessExpressionDO::getName, reqVO.getName())
                .eqIfPresent(BpmProcessExpressionDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BpmProcessExpressionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BpmProcessExpressionDO::getId));
    }

}