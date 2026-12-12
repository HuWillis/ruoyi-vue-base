package com.ruoyi.workflow.expression.service;

import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionPageReqVO;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionSaveReqVO;
import jakarta.validation.*;
import com.ruoyi.workflow.expression.model.entity.BpmProcessExpressionDO;
import com.ruoyi.common.model.PageResult;

/**
 * BPM 流程表达式服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmProcessExpressionService {

    /**
     * 创建流程表达式。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createProcessExpression(@Valid BpmProcessExpressionSaveReqVO createReqVO);

    /**
     * 更新流程表达式。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateProcessExpression(@Valid BpmProcessExpressionSaveReqVO updateReqVO);

    /**
     * 删除流程表达式。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteProcessExpression(Long id);

    /**
     * 获取流程表达式。
     *
     * @param id 编号
     * @return 流程表达式
     * @since 1.0.0
     */
    BpmProcessExpressionDO getProcessExpression(Long id);

    /**
     * 获取流程表达式分页。
     *
     * @param pageReqVO 分页查询
     * @return 流程表达式分页
     * @since 1.0.0
     */
    PageResult<BpmProcessExpressionDO> getProcessExpressionPage(BpmProcessExpressionPageReqVO pageReqVO);

}