package com.ruoyi.workflow.expression.service;

import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionPageReqVO;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import com.ruoyi.workflow.expression.model.entity.BpmProcessExpressionDO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;

import com.ruoyi.workflow.expression.mapper.BpmProcessExpressionMapper;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;

/**
 * BPM 流程表达式服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class BpmProcessExpressionServiceImpl implements BpmProcessExpressionService {

    /**
     * BPM 流程表达式数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessExpressionMapper processExpressionMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createProcessExpression(BpmProcessExpressionSaveReqVO createReqVO) {
        BpmProcessExpressionDO processExpression = BeanUtils.toBean(createReqVO, BpmProcessExpressionDO.class);
        processExpressionMapper.insert(processExpression.setProcessExpressionId(null));
        return processExpression.getProcessExpressionId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateProcessExpression(BpmProcessExpressionSaveReqVO updateReqVO) {
        validateProcessExpressionExists(updateReqVO.getId());
        BpmProcessExpressionDO updateObj = BeanUtils.toBean(updateReqVO, BpmProcessExpressionDO.class);
        processExpressionMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteProcessExpression(Long id) {
        validateProcessExpressionExists(id);
        processExpressionMapper.deleteById(id);
    }

    /**
     * 校验流程表达式是否存在。
     *
     * @param id 编号
     * @since 1.0.0
     */
    private void validateProcessExpressionExists(Long id) {
        if (processExpressionMapper.selectById(id) == null) {
            throw exception(PROCESS_EXPRESSION_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmProcessExpressionDO getProcessExpression(Long id) {
        return processExpressionMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<BpmProcessExpressionDO> getProcessExpressionPage(BpmProcessExpressionPageReqVO pageReqVO) {
        return processExpressionMapper.selectPage(pageReqVO);
    }

}